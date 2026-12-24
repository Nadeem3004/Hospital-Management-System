import { useState, type FormEvent } from 'react'
import type { AuthSession, Patient } from '../types/hospital'
import { apiRequest } from '../services/api'

interface PatientProfileSetupProps {
  session: AuthSession
  onCreated: (patient: Patient) => void
  onSignOut: () => void
}

export function PatientProfileSetup({ session, onCreated, onSignOut }: PatientProfileSetupProps) {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [today] = useState(() => new Date().toISOString().slice(0, 10))

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setBusy(true)
    setError('')
    try {
      const patient = await apiRequest<Patient>('/api/patients', {
        method: 'POST',
        token: session.accessToken,
        body: {
          name: form.get('name'),
          dateOfBirth: form.get('dateOfBirth'),
          gender: form.get('gender'),
          phoneNumber: form.get('phoneNumber'),
          email: session.email,
        },
      })
      onCreated(patient)
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Patient profile could not be saved.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="profile-setup-page">
      <div className="profile-setup-card">
        <div className="brand-lockup">
          <span className="brand-mark">+</span>
          <span>HealthCare+</span>
        </div>
        <span className="eyebrow">ONE QUICK STEP</span>
        <h1>Complete your patient profile</h1>
        <p className="muted">We’ll use these details to coordinate your appointments and records.</p>
        <form className="form-grid" onSubmit={submit}>
          <label className="field field-full">
            <span>Full name</span>
            <input name="name" autoComplete="name" maxLength={150} required />
          </label>
          <label className="field">
            <span>Date of birth</span>
            <input name="dateOfBirth" type="date" max={today} required />
          </label>
          <label className="field">
            <span>Gender</span>
            <select name="gender" defaultValue="" required>
              <option value="" disabled>Select one</option>
              <option>Female</option>
              <option>Male</option>
              <option>Other</option>
              <option>Prefer not to say</option>
            </select>
          </label>
          <label className="field field-full">
            <span>Phone number</span>
            <input name="phoneNumber" autoComplete="tel" maxLength={30} required />
          </label>
          <div className="profile-email field-full">
            <span>Account email</span><strong>{session.email}</strong>
          </div>
          {error && <div className="inline-alert field-full" role="alert">{error}</div>}
          <div className="profile-actions field-full">
            <button className="button button-quiet" onClick={onSignOut} type="button">Sign out</button>
            <button className="button button-primary" disabled={busy} type="submit">
              {busy ? 'Saving profile…' : 'Continue to dashboard'}
            </button>
          </div>
        </form>
      </div>
    </main>
  )
}
