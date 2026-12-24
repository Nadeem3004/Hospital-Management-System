import { useState, type FormEvent } from 'react'
import { ApiError } from '../services/api'
import { PasswordInput } from './PasswordInput'

interface AuthScreenProps {
  onSignIn: (email: string, password: string) => Promise<void>
  onRegister: (email: string, password: string) => Promise<void>
}

export function AuthScreen({ onSignIn, onRegister }: AuthScreenProps) {
  const [mode, setMode] = useState<'signin' | 'register'>('signin')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      if (mode === 'signin') await onSignIn(email, password)
      else await onRegister(email, password)
    } catch (cause) {
      setError(cause instanceof ApiError ? cause.message : 'We could not complete your request.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-brand">
        <div className="auth-orb auth-orb-top" aria-hidden="true" />
        <div className="auth-orb auth-orb-bottom" aria-hidden="true" />
        <div className="brand-lockup auth-lockup">
          <span className="brand-mark">+</span>
          <span>HealthCare+</span>
        </div>
        <div className="auth-brand-copy">
          <span className="eyebrow eyebrow-light">HOSPITAL MANAGEMENT</span>
          <h1>Care that connects every part of your journey.</h1>
          <p>Appointments, clinical teams and health records in one calm, secure place.</p>
          <div className="auth-highlights">
            <div className="auth-highlight">
              <span className="auth-highlight-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <rect x="3" y="4" width="18" height="18" rx="2" />
                  <line x1="16" y1="2" x2="16" y2="6" />
                  <line x1="8" y1="2" x2="8" y2="6" />
                  <line x1="3" y1="10" x2="21" y2="10" />
                </svg>
              </span>
              <div>
                <strong>Smart scheduling</strong>
                <span>Book open slots in real time</span>
              </div>
            </div>
            <div className="auth-highlight">
              <span className="auth-highlight-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
                  <polyline points="9 12 11 14 15 10" />
                </svg>
              </span>
              <div>
                <strong>Role-based security</strong>
                <span>Protected clinical & patient records</span>
              </div>
            </div>
          </div>
        </div>
        <div className="auth-brand-footer">A better experience, from first visit to follow-up.</div>
      </section>

      <section className="auth-panel">
        <div className="auth-card auth-card-elevated">
          <div className="auth-card-badge">
            <span className="auth-status-dot" />
            <span>Secure Portal</span>
          </div>
          <span className="eyebrow">{mode === 'signin' ? 'WELCOME BACK' : 'GET STARTED'}</span>
          <h2>{mode === 'signin' ? 'Sign in to HealthCare+' : 'Create your patient account'}</h2>
          <p className="muted">
            {mode === 'signin'
              ? 'Enter your account details to continue.'
              : 'Your account will be set up with patient access.'}
          </p>

          <form className="form-stack" onSubmit={submit}>
            <label className="field">
              <span>Email address</span>
              <input
                autoComplete="email"
                type="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                placeholder="you@example.com"
                required
              />
            </label>
            <label className="field">
              <span>Password</span>
              <PasswordInput
                key={mode}
                autoComplete={mode === 'signin' ? 'current-password' : 'new-password'}
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                minLength={mode === 'register' ? 8 : undefined}
                placeholder={mode === 'register' ? 'At least 8 characters' : 'Enter your password'}
                required
              />
            </label>
            {error && <div className="inline-alert" role="alert">{error}</div>}
            <button className="button button-primary button-wide" type="submit" disabled={busy}>
              {busy ? 'Please wait…' : mode === 'signin' ? 'Sign in' : 'Create account'}
            </button>
          </form>

          <p className="auth-switch">
            {mode === 'signin' ? 'New to HealthCare+?' : 'Already have an account?'}{' '}
            <button
              className="text-button"
              type="button"
              onClick={() => {
                setError('')
                setMode(mode === 'signin' ? 'register' : 'signin')
              }}
            >
              {mode === 'signin' ? 'Create an account' : 'Sign in'}
            </button>
          </p>
          <p className="auth-note">Staff accounts are created by your hospital administrator.</p>
        </div>
      </section>
    </main>
  )
}
