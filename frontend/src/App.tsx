import { useCallback, useEffect, useState } from 'react'
import { AppShell, type NavigationItem, type PageId } from './components/AppShell'
import { AuthScreen } from './components/AuthScreen'
import { PatientProfileSetup } from './components/PatientProfileSetup'
import { AuthProvider } from './context/AuthProvider'
import { useAuth } from './context/useAuth'
import { AppointmentsPage } from './pages/AppointmentsPage'
import { DashboardPage } from './pages/DashboardPage'
import { DoctorsPage } from './pages/DoctorsPage'
import { MedicalRecordsPage } from './pages/MedicalRecordsPage'
import { PatientsPage } from './pages/PatientsPage'
import { ApiError, apiRequest } from './services/api'
import type { AuthSession, Doctor, Patient } from './types/hospital'
import './App.css'
import './styles/polish.css'

const navigationByRole: Record<string, NavigationItem[]> = {
  PATIENT: [
    { id: 'dashboard', label: 'Overview', marker: '⌂' },
    { id: 'appointments', label: 'Appointments', marker: '◷' },
    { id: 'doctors', label: 'Care team', marker: '✚' },
    { id: 'records', label: 'Medical records', marker: '▤' },
  ],
  DOCTOR: [
    { id: 'dashboard', label: 'Overview', marker: '⌂' },
    { id: 'appointments', label: 'Appointments', marker: '◷' },
    { id: 'doctors', label: 'Care team & hours', marker: '✚' },
    { id: 'records', label: 'Medical records', marker: '▤' },
  ],
  RECEPTIONIST: [
    { id: 'dashboard', label: 'Overview', marker: '⌂' },
    { id: 'patients', label: 'Patients', marker: '♙' },
    { id: 'doctors', label: 'Doctors & departments', marker: '✚' },
    { id: 'appointments', label: 'Appointments', marker: '◷' },
  ],
  ADMIN: [
    { id: 'dashboard', label: 'Overview', marker: '⌂' },
    { id: 'patients', label: 'Patients', marker: '♙' },
    { id: 'doctors', label: 'Doctors & departments', marker: '✚' },
    { id: 'appointments', label: 'Appointments', marker: '◷' },
    { id: 'records', label: 'Medical records', marker: '▤' },
  ],
}

function HospitalApp() {
  const { session, signIn, register, signOut } = useAuth()
  const [patient, setPatient] = useState<Patient | null>(null)
  const [doctor, setDoctor] = useState<Doctor | null>(null)
  const [profileLoading, setProfileLoading] = useState(false)
  const [profileMissing, setProfileMissing] = useState(false)
  const [accountError, setAccountError] = useState('')
  const [activePage, setActivePage] = useState<PageId>('dashboard')
  const [notice, setNotice] = useState<{ message: string; tone: 'success' | 'error' } | null>(null)

  const notify = useCallback((message: string, tone: 'success' | 'error' = 'success') => {
    setNotice({ message, tone })
  }, [])

  useEffect(() => {
    if (!notice) return
    const timeout = window.setTimeout(() => setNotice(null), 5000)
    return () => window.clearTimeout(timeout)
  }, [notice])

  useEffect(() => {
    let active = true
    const activeSession = session
    if (!activeSession) {
      return
    }

    async function loadProfile(currentSession: AuthSession) {
      setProfileLoading(true)
      try {
        if (currentSession.role === 'PATIENT') {
          const profile = await apiRequest<Patient>('/api/patients/me', { token: currentSession.accessToken })
          if (active) setPatient(profile)
        } else if (currentSession.role === 'DOCTOR') {
          const profile = await apiRequest<Doctor>(
            `/api/doctors/by-email?email=${encodeURIComponent(currentSession.email)}`,
            { token: currentSession.accessToken },
          )
          if (active) setDoctor(profile)
        }
      } catch (cause) {
        if (!active) return
        if (currentSession.role === 'PATIENT' && cause instanceof ApiError && cause.status === 404) {
          setProfileMissing(true)
        } else if (currentSession.role === 'DOCTOR' && cause instanceof ApiError && cause.status === 404) {
          setAccountError('Your staff account is active, but a doctor profile has not been linked yet. Ask an administrator to complete setup.')
        } else {
          setAccountError(cause instanceof Error ? cause.message : 'Your profile could not be loaded.')
        }
      } finally {
        if (active) setProfileLoading(false)
      }
    }
    void loadProfile(activeSession)
    return () => { active = false }
  }, [session])

  function handleSignOut() {
    signOut()
    setNotice(null)
    setPatient(null)
    setDoctor(null)
    setProfileMissing(false)
    setAccountError('')
    setActivePage('dashboard')
  }

  if (!session) return <AuthScreen onSignIn={signIn} onRegister={register} />
  if (profileLoading) {
    return <main className="session-loading"><div className="loading-mark">+</div><span>Preparing your secure workspace…</span></main>
  }
  if (session.role === 'PATIENT' && profileMissing) {
    return (
      <PatientProfileSetup
        session={session}
        onCreated={(created) => {
          setPatient(created)
          setProfileMissing(false)
          notify('Your patient profile is ready.')
        }}
        onSignOut={handleSignOut}
      />
    )
  }

  const navigation = navigationByRole[session.role] ?? navigationByRole.PATIENT
  const page = activePage === 'patients' && session.role === 'PATIENT' ? 'dashboard' : activePage

  return (
    <AppShell
      session={session}
      navigation={navigation}
      activePage={page}
      onNavigate={setActivePage}
      onSignOut={handleSignOut}
    >
      {notice && <div className={`toast toast-${notice.tone}`} role="status">{notice.message}</div>}
      {accountError && <div className="inline-alert account-alert" role="alert">{accountError}</div>}
      <div className="page-transition" key={page}>
        {page === 'dashboard' && (
          <DashboardPage session={session} patient={patient} doctor={doctor} onNavigate={setActivePage} />
        )}
        {page === 'patients' && (session.role === 'ADMIN' || session.role === 'RECEPTIONIST' || session.role === 'DOCTOR') && (
          <PatientsPage session={session} onPatientCreated={(created) => notify(`${created.name} was added.`)} />
        )}
        {page === 'doctors' && <DoctorsPage session={session} doctorProfile={doctor} />}
        {page === 'appointments' && <AppointmentsPage session={session} patient={patient} doctor={doctor} />}
        {page === 'records' && <MedicalRecordsPage session={session} patient={patient} doctor={doctor} />}
      </div>
    </AppShell>
  )
}

function App() {
  return (
    <AuthProvider>
      <HospitalApp />
    </AuthProvider>
  )
}

export default App
