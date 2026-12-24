import { useEffect, useState, type FormEvent } from 'react'
import { CountUpNumber } from '../components/Motion'
import { PasswordInput } from '../components/PasswordInput'
import { apiRequest } from '../services/api'
import type { AuthSession, Availability, Department, Doctor } from '../types/hospital'

interface DoctorsPageProps {
  session: AuthSession
  doctorProfile: Doctor | null
}

function formValue(form: FormData, key: string) {
  return String(form.get(key) ?? '').trim()
}

function localDateString() {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
}

export function DoctorsPage({ session, doctorProfile }: DoctorsPageProps) {
  const [doctors, setDoctors] = useState<Doctor[]>([])
  const [departments, setDepartments] = useState<Department[]>([])
  const [availability, setAvailability] = useState<Availability[]>([])
  const [availabilityKey, setAvailabilityKey] = useState('')
  const [selectedDoctorId, setSelectedDoctorId] = useState(doctorProfile?.id ?? '')
  const [selectedDate, setSelectedDate] = useState(localDateString())
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const canManage = session.role === 'ADMIN' || session.role === 'RECEPTIONIST'
  const canCreateDoctor = session.role === 'ADMIN'

  async function loadDirectory() {
    const [doctorList, departmentList] = await Promise.all([
      apiRequest<Doctor[]>('/api/doctors', { token: session.accessToken }),
      apiRequest<Department[]>('/api/departments', { token: session.accessToken }),
    ])
    setDoctors(doctorList)
    setDepartments(departmentList)
    if (session.role === 'DOCTOR' && doctorProfile) setSelectedDoctorId(doctorProfile.id)
    else if (!selectedDoctorId && doctorList[0]) setSelectedDoctorId(doctorList[0].id)
  }

  useEffect(() => {
    let active = true
    Promise.all([
      apiRequest<Doctor[]>('/api/doctors', { token: session.accessToken }),
      apiRequest<Department[]>('/api/departments', { token: session.accessToken }),
    ]).then(([doctorList, departmentList]) => {
      if (!active) return
      setDoctors(doctorList)
      setDepartments(departmentList)
      if (session.role === 'DOCTOR' && doctorProfile) setSelectedDoctorId(doctorProfile.id)
      else if (!selectedDoctorId && doctorList[0]) setSelectedDoctorId(doctorList[0].id)
    }).catch((cause: unknown) => {
      if (active) setError(`Could not load doctors and departments: ${cause instanceof Error ? cause.message : 'unknown error'}`)
    })
    return () => { active = false }
  }, [doctorProfile, selectedDoctorId, session.accessToken, session.role])

  useEffect(() => {
    if (!selectedDoctorId || !selectedDate) {
      return
    }
    let active = true
    const requestKey = `${selectedDoctorId}|${selectedDate}`
    apiRequest<Availability[]>(
      `/api/availability?doctorId=${selectedDoctorId}&date=${selectedDate}`,
      { token: session.accessToken },
    ).then((slots) => {
      if (active) {
        setAvailability(slots)
        setAvailabilityKey(requestKey)
      }
    }).catch((cause: unknown) => {
      if (active) setError(`Could not load availability: ${cause instanceof Error ? cause.message : 'unknown error'}`)
    })
    return () => { active = false }
  }, [selectedDate, selectedDoctorId, session.accessToken])

  async function createDepartment(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const formElement = event.currentTarget
    const form = new FormData(formElement)
    setBusy(true)
    setError('')
    setSuccess('')
    try {
      await apiRequest<Department>('/api/departments', {
        method: 'POST',
        token: session.accessToken,
        body: { name: formValue(form, 'departmentName') },
      })
      formElement.reset()
      await loadDirectory()
      setSuccess('Department added.')
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Department could not be added.')
    } finally {
      setBusy(false)
    }
  }

  async function createDoctor(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setBusy(true)
    setError('')
    setSuccess('')
    try {
      const email = formValue(form, 'email')
      await apiRequest('/api/auth/users', {
        method: 'POST',
        token: session.accessToken,
        body: { email, password: formValue(form, 'password'), role: 'DOCTOR' },
      })
      const doctor = await apiRequest<Doctor>('/api/doctors', {
        method: 'POST',
        token: session.accessToken,
        body: {
          name: formValue(form, 'name'),
          specialization: formValue(form, 'specialization'),
          phoneNumber: formValue(form, 'phoneNumber'),
          email,
          departmentId: formValue(form, 'departmentId'),
        },
      })
      await loadDirectory()
      setSelectedDoctorId(doctor.id)
      setSuccess(`Dr. ${doctor.name} and their sign-in account were created.`)
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Doctor could not be created.')
    } finally {
      setBusy(false)
    }
  }

  async function createAvailability(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const formElement = event.currentTarget
    const form = new FormData(formElement)
    setBusy(true)
    setError('')
    setSuccess('')
    try {
      const selected = session.role === 'DOCTOR' ? doctorProfile?.id : selectedDoctorId
      if (!selected) throw new Error('Select a doctor before adding availability.')
      const startsAt = formValue(form, 'startsAt')
      const endsAt = formValue(form, 'endsAt')
      const savedSlot = await apiRequest<Availability>('/api/availability', {
        method: 'POST',
        token: session.accessToken,
        body: {
          doctorId: selected,
          startsAt,
          endsAt,
        },
      })
      const slotDate = startsAt.slice(0, 10)
      setSelectedDate(slotDate)
      formElement.reset()
      setSuccess('Availability slot added.')
      try {
        await refreshAvailability(selected, slotDate)
      } catch (cause) {
        setError(`Availability was added, but its list could not refresh: ${cause instanceof Error ? cause.message : 'unknown error'}`)
        setAvailability([savedSlot])
        setAvailabilityKey(`${selected}|${slotDate}`)
      }
    } catch (cause) {
      setError(`Could not save availability: ${cause instanceof Error ? cause.message : 'unknown error'}`)
    } finally {
      setBusy(false)
    }
  }

  async function refreshAvailability(doctorId = selectedDoctorId, date = selectedDate) {
    if (!doctorId) return
    const slots = await apiRequest<Availability[]>(
      `/api/availability?doctorId=${doctorId}&date=${date}`,
      { token: session.accessToken },
    )
    setAvailability(slots)
    setAvailabilityKey(`${doctorId}|${date}`)
  }

  return (
    <div className="page-stack">
      <section className="page-heading">
        <div><span className="eyebrow">CARE TEAM</span><h1>Doctors & departments</h1><p className="muted">Browse specialists and manage appointment availability.</p></div>
        <div className="heading-count"><strong><CountUpNumber value={doctors.length} /></strong><span>doctors</span></div>
      </section>
      {error && <div className="inline-alert" role="alert">{error}</div>}
      {success && <div className="inline-success" role="status">{success}</div>}

      <section className="panel">
        <div className="panel-heading"><div><span className="eyebrow">SPECIALISTS</span><h2>Meet your care team</h2></div></div>
        {doctors.length === 0 ? (
          <div className="empty-state"><div className="empty-symbol">✚</div><strong>No doctors have been added</strong><span>Ask an administrator to set up the care team.</span></div>
        ) : (
          <div className="doctor-grid">
            {doctors.map((doctor) => (
              <article className="doctor-card" key={doctor.id}>
                <div className="doctor-avatar">{doctor.name.split(' ').filter(Boolean).slice(-1)[0]?.slice(0, 1).toUpperCase() ?? 'D'}</div>
                <span className="doctor-department">{doctor.departmentName}</span>
                <h3>{doctor.name}</h3>
                <p>{doctor.specialization}</p>
                <div className="doctor-contact">{doctor.email}<br />{doctor.phoneNumber}</div>
                <button className="text-button doctor-schedule-button" onClick={() => setSelectedDoctorId(doctor.id)} type="button">
                  View availability <span aria-hidden="true">→</span>
                </button>
              </article>
            ))}
          </div>
        )}
      </section>

      <div className="content-columns">
        {canCreateDoctor && (
          <section className="panel form-panel">
            <div className="panel-heading"><div><span className="eyebrow">ADMINISTRATION</span><h2>Add a doctor</h2></div></div>
            <form className="form-stack" onSubmit={createDoctor}>
              <label className="field"><span>Doctor name</span><input name="name" maxLength={150} required /></label>
              <label className="field"><span>Specialization</span><input name="specialization" maxLength={120} required /></label>
              <label className="field"><span>Department</span>
                <select name="departmentId" defaultValue="" required>
                  <option value="" disabled>Select department</option>
                  {departments.map((department) => <option key={department.id} value={department.id}>{department.name}</option>)}
                </select>
              </label>
              <label className="field"><span>Work email</span><input name="email" type="email" maxLength={254} required /></label>
              <label className="field"><span>Phone number</span><input name="phoneNumber" maxLength={30} required /></label>
              <label className="field"><span>Temporary password</span><PasswordInput name="password" minLength={8} maxLength={72} required /></label>
              <button className="button button-primary" disabled={busy || departments.length === 0} type="submit">
                {busy ? 'Creating account…' : 'Create doctor profile'}
              </button>
            </form>
          </section>
        )}

        <section className={`panel ${canCreateDoctor ? '' : 'directory-panel-wide'}`}>
          <div className="panel-heading"><div><span className="eyebrow">APPOINTMENT TIMES</span><h2>Availability</h2></div></div>
          <div className="form-row availability-filters">
            {session.role !== 'DOCTOR' && (
              <label className="field"><span>Doctor</span>
                <select value={selectedDoctorId} onChange={(event) => setSelectedDoctorId(event.target.value)}>
                  <option value="">Select doctor</option>
                  {doctors.map((doctor) => <option key={doctor.id} value={doctor.id}>{doctor.name}</option>)}
                </select>
              </label>
            )}
            <label className="field"><span>Date</span><input type="date" value={selectedDate} onChange={(event) => setSelectedDate(event.target.value)} /></label>
          </div>
          {availabilityKey !== `${selectedDoctorId}|${selectedDate}` || availability.length === 0 ? (
            <div className="empty-state compact-empty"><strong>No slots on this date</strong><span>Select another day or add an availability slot.</span></div>
          ) : (
            <div className="slot-list">
              {availability.map((slot) => (
                <div className="slot-row" key={slot.id}>
                  <span className="slot-time">{new Intl.DateTimeFormat(undefined, { timeStyle: 'short' }).format(new Date(slot.startsAt))}</span>
                  <span className="slot-end">to {new Intl.DateTimeFormat(undefined, { timeStyle: 'short' }).format(new Date(slot.endsAt))}</span>
                  <span className={`status-pill ${slot.reserved ? 'status-cancelled' : 'status-completed'}`}>{slot.reserved ? 'reserved' : 'available'}</span>
                </div>
              ))}
            </div>
          )}
          {(canManage || session.role === 'DOCTOR') && (
            <form className="availability-form" onSubmit={createAvailability}>
              <div className="section-divider"><span>Add a time slot</span></div>
              <div className="form-row">
                <label className="field"><span>Starts</span><input name="startsAt" type="datetime-local" required /></label>
                <label className="field"><span>Ends</span><input name="endsAt" type="datetime-local" required /></label>
              </div>
              <button className="button button-secondary" disabled={busy || (!selectedDoctorId && session.role !== 'DOCTOR')} type="submit">
                Add availability
              </button>
            </form>
          )}
        </section>
      </div>

      {canManage && (
        <section className="panel department-panel">
          <div className="panel-heading"><div><span className="eyebrow">ORGANIZATION</span><h2>Departments</h2></div></div>
          <div className="department-row">
            <div className="department-chips">
              {departments.length === 0 ? <span className="muted">No departments added yet.</span> : departments.map((department) => (
                <span className="department-chip" key={department.id}>{department.name}</span>
              ))}
            </div>
            {session.role === 'ADMIN' && (
              <form className="inline-form" onSubmit={createDepartment}>
                <input name="departmentName" placeholder="New department name" maxLength={100} required />
                <button className="button button-secondary" disabled={busy} type="submit">Add department</button>
              </form>
            )}
          </div>
        </section>
      )}
    </div>
  )
}
