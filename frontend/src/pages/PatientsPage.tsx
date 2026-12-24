import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { CountUpNumber } from '../components/Motion'
import { apiRequest } from '../services/api'
import type { AuthSession, Patient } from '../types/hospital'

interface PatientsPageProps {
  session: AuthSession
  onPatientCreated: (patient: Patient) => void
}

export function PatientsPage({ session, onPatientCreated }: PatientsPageProps) {
  const [patients, setPatients] = useState<Patient[]>([])
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [today] = useState(() => new Date().toISOString().slice(0, 10))

  const loadPatients = useCallback(async () => {
    try {
      setPatients(await apiRequest<Patient[]>('/api/patients', { token: session.accessToken }))
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Patient directory could not be loaded.')
    }
  }, [session.accessToken])

  useEffect(() => {
    let active = true
    apiRequest<Patient[]>('/api/patients', { token: session.accessToken })
      .then((items) => {
        if (active) setPatients(items)
      })
      .catch((cause: unknown) => {
        if (active) setError(cause instanceof Error ? cause.message : 'Patient directory could not be loaded.')
      })
    return () => { active = false }
  }, [session.accessToken])

  async function createPatient(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const formElement = event.currentTarget
    const form = new FormData(formElement)
    setBusy(true)
    setError('')
    setSuccess('')
    try {
      const patient = await apiRequest<Patient>('/api/patients', {
        method: 'POST',
        token: session.accessToken,
        body: {
          name: form.get('name'),
          dateOfBirth: form.get('dateOfBirth'),
          gender: form.get('gender'),
          phoneNumber: form.get('phoneNumber'),
          email: form.get('email'),
        },
      })
      setSuccess(`${patient.name} was added to the patient directory.`)
      formElement.reset()
      await loadPatients()
      onPatientCreated(patient)
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Patient could not be created.')
    } finally {
      setBusy(false)
    }
  }

  const canCreate = session.role === 'ADMIN' || session.role === 'RECEPTIONIST'

  return (
    <div className="page-stack">
      <section className="page-heading">
        <div><span className="eyebrow">PATIENT SERVICES</span><h1>Patients</h1><p className="muted">Manage patient profiles and contact details.</p></div>
        <div className="heading-count"><strong><CountUpNumber value={patients.length} /></strong><span>patients</span></div>
      </section>

      <div className="content-columns">
        {canCreate && (
          <section className="panel form-panel">
            <div className="panel-heading"><div><span className="eyebrow">NEW PROFILE</span><h2>Add patient</h2></div></div>
            <form className="form-stack" onSubmit={createPatient}>
              <label className="field"><span>Full name</span><input name="name" maxLength={150} required /></label>
              <div className="form-row">
                <label className="field"><span>Date of birth</span><input name="dateOfBirth" type="date" max={today} required /></label>
                <label className="field"><span>Gender</span>
                  <select name="gender" defaultValue="" required>
                    <option value="" disabled>Select</option><option>Female</option><option>Male</option><option>Other</option><option>Prefer not to say</option>
                  </select>
                </label>
              </div>
              <label className="field"><span>Email</span><input name="email" type="email" maxLength={254} required /></label>
              <label className="field"><span>Phone number</span><input name="phoneNumber" maxLength={30} required /></label>
              {error && <div className="inline-alert" role="alert">{error}</div>}
              {success && <div className="inline-success" role="status">{success}</div>}
              <button className="button button-primary" type="submit" disabled={busy}>{busy ? 'Adding patient…' : 'Add patient'}</button>
            </form>
          </section>
        )}

        <section className={`panel directory-panel ${canCreate ? '' : 'directory-panel-wide'}`}>
          <div className="panel-heading"><div><span className="eyebrow">DIRECTORY</span><h2>Patient list</h2></div><span className="table-meta">{patients.length} total</span></div>
          {patients.length === 0 ? (
            <div className="empty-state"><div className="empty-symbol">♙</div><strong>No patients to show</strong><span>Patient profiles will appear here when registered.</span></div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead><tr><th>Patient</th><th>Contact</th><th>Date of birth</th></tr></thead>
                <tbody>{patients.map((patient) => (
                  <tr key={patient.id}>
                    <td><div className="table-person"><span className="person-avatar">{patient.name.slice(0, 1).toUpperCase()}</span><span><strong>{patient.name}</strong><small>{patient.gender}</small></span></div></td>
                    <td><strong>{patient.email}</strong><small className="table-secondary">{patient.phoneNumber}</small></td>
                    <td>{new Intl.DateTimeFormat(undefined, { dateStyle: 'medium' }).format(new Date(`${patient.dateOfBirth}T00:00:00`))}</td>
                  </tr>
                ))}</tbody>
              </table>
            </div>
          )}
        </section>
      </div>
    </div>
  )
}
