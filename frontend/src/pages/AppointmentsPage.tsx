import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { CountUpNumber, SkeletonList } from '../components/Motion'
import { apiRequest } from '../services/api'
import type { Appointment, AppointmentHistory, AuthSession, Availability, Doctor, Patient } from '../types/hospital'
import { StatusPill } from './DashboardPage'

interface AppointmentsPageProps {
  session: AuthSession
  patient: Patient | null
  doctor: Doctor | null
}

function localDateString() {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
}

function formValue(form: FormData, key: string) {
  return String(form.get(key) ?? '').trim()
}

function displayDate(value: string) {
  return new Intl.DateTimeFormat(undefined, { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(value))
}

export function AppointmentsPage({ session, patient, doctor }: AppointmentsPageProps) {
  const [appointments, setAppointments] = useState<Appointment[]>([])
  const [doctors, setDoctors] = useState<Doctor[]>([])
  const [patients, setPatients] = useState<Patient[]>([])
  const [slots, setSlots] = useState<Availability[]>([])
  const [slotsKey, setSlotsKey] = useState('')
  const [slotsLoading, setSlotsLoading] = useState(false)
  const [history, setHistory] = useState<Record<string, AppointmentHistory[]>>({})
  const [historyOpen, setHistoryOpen] = useState<string | null>(null)
  const [selectedDoctorId, setSelectedDoctorId] = useState(doctor?.id ?? '')
  const [selectedPatientId, setSelectedPatientId] = useState(patient?.id ?? '')
  const [filterType, setFilterType] = useState<'patient' | 'doctor'>('patient')
  const [selectedDate, setSelectedDate] = useState(localDateString())
  const [selectedSlotId, setSelectedSlotId] = useState('')
  const [loading, setLoading] = useState(session.role === 'PATIENT' || session.role === 'DOCTOR')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const isPatient = session.role === 'PATIENT'
  const canManageStatus = session.role === 'ADMIN' || session.role === 'RECEPTIONIST' || session.role === 'DOCTOR'

  const loadAppointments = useCallback(async (path: string) => {
    setLoading(true)
    setError('')
    try {
      setAppointments(await apiRequest<Appointment[]>(path, { token: session.accessToken }))
    } catch (cause) {
      setError(`Could not load appointments: ${cause instanceof Error ? cause.message : 'unknown error'}`)
    } finally {
      setLoading(false)
    }
  }, [session.accessToken])

  useEffect(() => {
    let active = true
    async function loadDirectories() {
      try {
        const doctorList = await apiRequest<Doctor[]>('/api/doctors', { token: session.accessToken })
        if (!active) return
        setDoctors(doctorList)
        if (doctor && session.role === 'DOCTOR') setSelectedDoctorId(doctor.id)
        else if (!selectedDoctorId && doctorList[0]) setSelectedDoctorId(doctorList[0].id)
        if (session.role === 'ADMIN' || session.role === 'RECEPTIONIST') {
          const patientList = await apiRequest<Patient[]>('/api/patients', { token: session.accessToken })
          if (!active) return
          setPatients(patientList)
          if (!selectedPatientId && patientList[0]) setSelectedPatientId(patientList[0].id)
        }
      } catch (cause) {
        if (active) setError(`Could not load appointment setup data: ${cause instanceof Error ? cause.message : 'unknown error'}`)
      }
    }
    void loadDirectories()
    return () => { active = false }
  }, [doctor, selectedDoctorId, selectedPatientId, session.accessToken, session.role])

  useEffect(() => {
    if (!isPatient || !patient || !selectedDoctorId || !selectedDate) {
      return
    }
    let active = true
    const requestKey = `${selectedDoctorId}|${selectedDate}`
    setSlotsLoading(true)
    setSlotsKey('')
    setSelectedSlotId('')
    apiRequest<Availability[]>(
      `/api/availability?doctorId=${selectedDoctorId}&date=${selectedDate}`,
      { token: session.accessToken },
    ).then((items) => {
      if (!active) return
      setSlots(items.filter((item) => !item.reserved))
      setSlotsKey(requestKey)
    }).catch((cause: unknown) => {
      if (active) setError(`Could not load available times: ${cause instanceof Error ? cause.message : 'unknown error'}`)
    }).finally(() => {
      if (active) setSlotsLoading(false)
    })
    return () => { active = false }
  }, [isPatient, patient, selectedDate, selectedDoctorId, session.accessToken])

  useEffect(() => {
    const path = isPatient && patient
      ? `/api/appointments?patientId=${patient.id}`
      : session.role === 'DOCTOR' && doctor
        ? `/api/appointments?doctorId=${doctor.id}`
        : null
    if (!path) return
    let active = true
    apiRequest<Appointment[]>(path, { token: session.accessToken })
      .then((items) => {
        if (active) setAppointments(items)
      })
      .catch((cause: unknown) => {
        if (active) setError(`Could not load your appointments: ${cause instanceof Error ? cause.message : 'unknown error'}`)
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => { active = false }
  }, [doctor, isPatient, patient, session.accessToken, session.role])

  async function applyFilter(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    await refreshAppointments()
  }

  async function refreshAppointments() {
    if (isPatient && patient) {
      await loadAppointments(`/api/appointments?patientId=${patient.id}`)
      return
    }
    if (session.role === 'DOCTOR' && doctor) {
      await loadAppointments(`/api/appointments?doctorId=${doctor.id}`)
      return
    }
    if (filterType === 'patient' && selectedPatientId) {
      await loadAppointments(`/api/appointments?patientId=${selectedPatientId}`)
    } else if (filterType === 'doctor' && selectedDoctorId) {
      await loadAppointments(`/api/appointments?doctorId=${selectedDoctorId}`)
    } else {
      setError('Choose a patient or doctor to view appointments.')
    }
  }

  async function bookAppointment(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const formElement = event.currentTarget
    const form = new FormData(formElement)
    const slot = slots.find((item) => item.id === selectedSlotId)
    if (!patient || !slot) {
      setError('Choose an available appointment time.')
      return
    }
    setBusy(true)
    setError('')
    setSuccess('')
    try {
      await apiRequest<Appointment>('/api/appointments', {
        method: 'POST',
        token: session.accessToken,
        body: {
          patientId: patient.id,
          doctorId: selectedDoctorId,
          appointmentDateTime: slot.startsAt,
          appointmentReason: formValue(form, 'appointmentReason'),
        },
      })
      setSuccess('Your appointment is booked. You can find it in your schedule below.')
      formElement.reset()
      setSelectedSlotId('')
      await loadAppointments(`/api/appointments?patientId=${patient.id}`)
      try {
        const nextSlots = await apiRequest<Availability[]>(
          `/api/availability?doctorId=${selectedDoctorId}&date=${selectedDate}`,
          { token: session.accessToken },
        )
        setSlots(nextSlots.filter((item) => !item.reserved))
        setSlotsKey(`${selectedDoctorId}|${selectedDate}`)
      } catch (cause) {
        setError(`Appointment booked, but available times could not refresh: ${cause instanceof Error ? cause.message : 'unknown error'}`)
      }
    } catch (cause) {
      setError(`Could not book appointment: ${cause instanceof Error ? cause.message : 'unknown error'}`)
    } finally {
      setBusy(false)
    }
  }

  async function updateStatus(appointment: Appointment, status: 'COMPLETED' | 'CANCELLED') {
    setBusy(true)
    setError('')
    setSuccess('')
    try {
      await apiRequest<Appointment>(`/api/appointments/${appointment.id}/status`, {
        method: 'PATCH',
        token: session.accessToken,
        body: { status, remarks: status === 'COMPLETED' ? 'Visit completed' : 'Appointment cancelled' },
      })
      setSuccess(`Appointment marked ${status.toLowerCase()}.`)
      await refreshAppointments()
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Appointment status could not be updated.')
    } finally {
      setBusy(false)
    }
  }

  async function toggleHistory(id: string) {
    if (historyOpen === id) {
      setHistoryOpen(null)
      return
    }
    setHistoryOpen(id)
    if (history[id]) return
    try {
      const items = await apiRequest<AppointmentHistory[]>(`/api/appointments/${id}/history`, {
        token: session.accessToken,
      })
      setHistory((current) => ({ ...current, [id]: items }))
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Appointment history could not be loaded.')
    }
  }

  const doctorNames = new Map(doctors.map((item) => [item.id, item.name]))
  const patientNames = new Map(patients.map((item) => [item.id, item.name]))
  const activeSlots = slotsKey === `${selectedDoctorId}|${selectedDate}` ? slots : []
  const selectedSlot = activeSlots.find((item) => item.id === selectedSlotId)

  return (
    <div className="page-stack">
      <section className="page-heading">
        <div><span className="eyebrow">VISIT COORDINATION</span><h1>Appointments</h1><p className="muted">Book and manage hospital visits.</p></div>
        <div className="heading-count"><strong><CountUpNumber value={appointments.length} /></strong><span>shown</span></div>
      </section>
      {error && <div className="inline-alert" role="alert">{error}</div>}
      {success && <div className="inline-success" role="status">{success}</div>}

      <div className="content-columns appointment-layout">
        {isPatient && (
          <section className="panel form-panel booking-panel">
            <div className="panel-heading"><div><span className="eyebrow">NEW VISIT</span><h2>Book an appointment</h2></div><span className="panel-step">01 / 03</span></div>
            <form className="form-stack" onSubmit={bookAppointment}>
              <label className="field"><span>Choose a doctor</span>
                <select value={selectedDoctorId} onChange={(event) => setSelectedDoctorId(event.target.value)} required>
                  <option value="">Select specialist</option>
                  {doctors.map((item) => <option key={item.id} value={item.id}>{item.name} · {item.specialization}</option>)}
                </select>
              </label>
              <label className="field"><span>Choose a date</span><input type="date" min={localDateString()} value={selectedDate} onChange={(event) => setSelectedDate(event.target.value)} required /></label>
              <div className="field">
                <span>Available time</span>
                {slotsLoading ? (
                  <div className="skeleton-slot-grid" aria-busy="true" aria-label="Loading available times">
                    {Array.from({ length: 6 }).map((_, index) => (
                      <span className="skeleton skeleton-slot" key={index} />
                    ))}
                  </div>
                ) : activeSlots.length === 0 ? (
                  <div className="field-hint">No open slots for this doctor and date. Ask the care team to add availability or try another day.</div>
                ) : (
                  <div className="time-slot-grid">
                    {activeSlots.map((slot) => (
                      <button
                        aria-pressed={selectedSlotId === slot.id}
                        className={`time-slot ${selectedSlotId === slot.id ? 'time-slot-selected' : ''}`}
                        key={slot.id}
                        onClick={() => setSelectedSlotId(slot.id)}
                        type="button"
                      >
                        {new Intl.DateTimeFormat(undefined, { timeStyle: 'short' }).format(new Date(slot.startsAt))}
                      </button>
                    ))}
                  </div>
                )}
              </div>
              <label className="field"><span>Reason for visit</span><textarea name="appointmentReason" rows={3} maxLength={1000} placeholder="Briefly describe what you need help with" required /></label>
              <button className="button button-primary" disabled={busy || !selectedSlot} type="submit">
                {busy ? 'Booking…' : 'Confirm appointment'}
              </button>
              <p className="form-footnote">Your selected time is reserved when the booking is confirmed.</p>
            </form>
          </section>
        )}

        <section className={`panel ${isPatient ? '' : 'directory-panel-wide'}`}>
          <div className="panel-heading"><div><span className="eyebrow">SCHEDULE</span><h2>{isPatient ? 'Your visits' : 'Appointment list'}</h2></div></div>
          {!isPatient && session.role !== 'DOCTOR' && (
            <form className="appointment-filter" onSubmit={applyFilter}>
              <label className="field"><span>Filter by</span>
                <select value={filterType} onChange={(event) => setFilterType(event.target.value as 'patient' | 'doctor')}>
                  <option value="patient">Patient</option><option value="doctor">Doctor</option>
                </select>
              </label>
              {filterType === 'patient' ? (
                <label className="field"><span>Patient</span>
                  <select value={selectedPatientId} onChange={(event) => setSelectedPatientId(event.target.value)}>
                    <option value="">Select patient</option>
                    {patients.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
                  </select>
                </label>
              ) : (
                <label className="field"><span>Doctor</span>
                  <select value={selectedDoctorId} onChange={(event) => setSelectedDoctorId(event.target.value)}>
                    <option value="">Select doctor</option>
                    {doctors.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
                  </select>
                </label>
              )}
              <button className="button button-secondary" type="submit">Apply filter</button>
            </form>
          )}
          {loading ? <SkeletonList rows={4} /> : appointments.length === 0 ? (
            <div className="empty-state"><div className="empty-symbol">◷</div><strong>No appointments to show</strong><span>Try another filter or book a visit.</span></div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead><tr><th>Visit</th><th>{isPatient ? 'Doctor' : 'Patient'}</th><th>Date & time</th><th>Status</th><th>Actions</th></tr></thead>
                <tbody>{appointments.map((appointment) => (
                  <tr key={appointment.id}>
                    <td><strong>{appointment.appointmentReason}</strong><small className="table-secondary">ID {appointment.id.slice(0, 8)}</small></td>
                    <td>{isPatient ? doctorNames.get(appointment.doctorId) ?? 'Care team' : patientNames.get(appointment.patientId) ?? 'Patient'}</td>
                    <td>{displayDate(appointment.appointmentDateTime)}</td>
                    <td><StatusPill status={appointment.status} /></td>
                    <td>
                      <div className="row-actions">
                        <button className="small-action" onClick={() => void toggleHistory(appointment.id)} type="button">
                          {historyOpen === appointment.id ? 'Hide history' : 'History'}
                        </button>
                        {canManageStatus && appointment.status === 'BOOKED' && (
                          <>
                            <button className="small-action action-positive" disabled={busy} onClick={() => void updateStatus(appointment, 'COMPLETED')} type="button">Complete</button>
                            <button className="small-action action-danger" disabled={busy} onClick={() => void updateStatus(appointment, 'CANCELLED')} type="button">Cancel</button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}</tbody>
              </table>
              {historyOpen && (
                <div className="history-panel">
                  <strong>Appointment history</strong>
                  {(history[historyOpen] ?? []).map((entry) => (
                    <div className="history-entry" key={entry.id}>
                      <StatusPill status={entry.status} /><span>{entry.remarks || 'Status updated'}</span>
                      <time>{displayDate(entry.createdAt)}</time>
                    </div>
                  ))}
                  {!history[historyOpen] && <span className="muted">Loading history…</span>}
                </div>
              )}
            </div>
          )}
        </section>
      </div>
    </div>
  )
}
