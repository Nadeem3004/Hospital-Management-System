import { useEffect, useState } from 'react'
import { AnimatedDonutChart, CountUpNumber, SkeletonList, type ChartSegment } from '../components/Motion'
import { apiRequest } from '../services/api'
import type { Appointment, AuthSession, Doctor, MedicalRecord, Patient } from '../types/hospital'

interface DashboardPageProps {
  session: AuthSession
  patient: Patient | null
  doctor: Doctor | null
  onNavigate: (page: 'appointments' | 'patients' | 'doctors' | 'records') => void
}

function formatDate(value: string) {
  return new Intl.DateTimeFormat(undefined, { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(value))
}

export function DashboardPage({ session, patient, doctor, onNavigate }: DashboardPageProps) {
  const [patients, setPatients] = useState<Patient[]>([])
  const [doctors, setDoctors] = useState<Doctor[]>([])
  const [appointments, setAppointments] = useState<Appointment[]>([])
  const [records, setRecords] = useState<MedicalRecord[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    async function load() {
      setLoading(true)
      setError('')
      try {
        if (session.role === 'PATIENT' && patient) {
          const [patientAppointments, patientRecords] = await Promise.all([
            apiRequest<Appointment[]>(`/api/appointments?patientId=${patient.id}`, { token: session.accessToken }),
            apiRequest<MedicalRecord[]>(`/api/medical-records?patientId=${patient.id}`, { token: session.accessToken }),
          ])
          if (active) {
            setAppointments(patientAppointments)
            setRecords(patientRecords)
          }
        } else if (session.role === 'DOCTOR' && doctor) {
          const doctorAppointments = await apiRequest<Appointment[]>(
            `/api/appointments?doctorId=${doctor.id}`,
            { token: session.accessToken },
          )
          if (active) setAppointments(doctorAppointments)
        } else if (session.role === 'ADMIN' || session.role === 'RECEPTIONIST') {
          const [patientList, doctorList] = await Promise.all([
            apiRequest<Patient[]>('/api/patients', { token: session.accessToken }),
            apiRequest<Doctor[]>('/api/doctors', { token: session.accessToken }),
          ])
          if (active) {
            setPatients(patientList)
            setDoctors(doctorList)
          }
        }
      } catch (cause) {
        if (active) setError(cause instanceof Error ? cause.message : 'Dashboard data could not be loaded.')
      } finally {
        if (active) setLoading(false)
      }
    }
    void load()
    return () => { active = false }
  }, [doctor, patient, session])

  const nextAppointment = appointments
    .filter((appointment) => appointment.status === 'BOOKED' && new Date(appointment.appointmentDateTime) >= new Date())
    .sort((a, b) => a.appointmentDateTime.localeCompare(b.appointmentDateTime))[0]

  const isAdminView = session.role === 'ADMIN' || session.role === 'RECEPTIONIST'
  const chartSegments: ChartSegment[] = isAdminView
    ? [
        { label: 'Patients', value: patients.length, color: '#2a8b7c' },
        { label: 'Doctors', value: doctors.length, color: '#4b7594' },
        { label: 'Services', value: 6, color: '#c48a69' },
      ]
    : [
        { label: 'Booked', value: appointments.filter((item) => item.status === 'BOOKED').length, color: '#d09b3e' },
        { label: 'Completed', value: appointments.filter((item) => item.status === 'COMPLETED').length, color: '#2a8b7c' },
        { label: 'Cancelled', value: appointments.filter((item) => item.status === 'CANCELLED').length, color: '#c97b6d' },
      ]
  const chartTotal = isAdminView
    ? patients.length + doctors.length + 6
    : appointments.length
  const chartLabel = isAdminView ? 'Resources' : 'Visits'

  const [todayLabel] = useState(() =>
    new Intl.DateTimeFormat(undefined, { weekday: 'long', month: 'long', day: 'numeric' }).format(new Date()),
  )

  return (
    <div className="page-stack">
      <section className="hero-banner">
        <div className="hero-glow" aria-hidden="true" />
        <div className="hero-content">
          <div className="hero-meta">
            <span className="hero-date">{todayLabel}</span>
            <span className="hero-pill">Live workspace</span>
          </div>
          <h1>Good day{patient ? `, ${patient.name.split(' ')[0]}` : doctor ? `, Dr. ${doctor.name.split(' ').slice(-1)[0]}` : ''}</h1>
          <p>Here’s what’s happening across your care workspace today.</p>
        </div>
        <button className="button hero-cta" onClick={() => onNavigate('appointments')} type="button">
          <span aria-hidden="true">＋</span> {session.role === 'PATIENT' ? 'Book an appointment' : 'View appointments'}
        </button>
      </section>

      {error && <div className="inline-alert" role="alert">{error}</div>}

      <section className="stat-grid" aria-label="Summary">
        {session.role === 'PATIENT' ? (
          <>
            <StatCard label="Upcoming visits" value={appointments.filter((item) => item.status === 'BOOKED').length} icon="01" tone="mint" loading={loading} />
            <StatCard label="Health records" value={records.length} icon="02" tone="blue" loading={loading} />
            <StatCard label="Next appointment" value={nextAppointment ? formatDate(nextAppointment.appointmentDateTime) : 'Not booked'} icon="03" tone="peach" loading={loading} />
          </>
        ) : session.role === 'DOCTOR' ? (
          <>
            <StatCard label="My appointments" value={appointments.length} icon="01" tone="mint" loading={loading} />
            <StatCard label="Booked" value={appointments.filter((item) => item.status === 'BOOKED').length} icon="02" tone="blue" loading={loading} />
            <StatCard label="Completed" value={appointments.filter((item) => item.status === 'COMPLETED').length} icon="03" tone="peach" loading={loading} />
          </>
        ) : (
          <>
            <StatCard label="Registered patients" value={patients.length} icon="01" tone="mint" loading={loading} />
            <StatCard label="Medical team" value={doctors.length} icon="02" tone="blue" loading={loading} />
            <StatCard label="Services online" value={6} icon="03" tone="peach" loading={loading} />
          </>
        )}
      </section>

      <section className="panel stagger-card" style={{ animationDelay: '160ms' }}>
        <div className="panel-heading">
          <div>
            <span className="eyebrow">ANALYTICS</span>
            <h2>{isAdminView ? 'Workspace overview' : 'Visit breakdown'}</h2>
          </div>
          <span className="table-meta">{isAdminView ? 'Live directory counts' : 'By appointment status'}</span>
        </div>
        {loading ? (
          <SkeletonList rows={2} />
        ) : (
          <AnimatedDonutChart
            segments={chartSegments}
            centerValue={chartTotal}
            centerLabel={chartLabel}
          />
        )}
      </section>

      <section className="dashboard-grid">
        <div className="panel panel-large">
          <div className="panel-heading">
            <div><span className="eyebrow">YOUR SCHEDULE</span><h2>Appointments</h2></div>
            <button className="text-button" onClick={() => onNavigate('appointments')} type="button">See all</button>
          </div>
          {loading ? <SkeletonList rows={3} /> : appointments.length === 0 ? (
            <div className="empty-state">
              <div className="empty-symbol">◷</div>
              <strong>No appointments yet</strong>
              <span>Your upcoming visits will appear here.</span>
              {session.role === 'PATIENT' && (
                <button className="button button-secondary" onClick={() => onNavigate('appointments')} type="button">
                  Find a time
                </button>
              )}
            </div>
          ) : (
            <div className="appointment-preview-list">
              {appointments.slice(0, 4).map((appointment) => (
                <div className="appointment-preview" key={appointment.id}>
                  <div className="date-chip">
                    <strong>{new Date(appointment.appointmentDateTime).getDate()}</strong>
                    <span>{new Intl.DateTimeFormat(undefined, { month: 'short' }).format(new Date(appointment.appointmentDateTime))}</span>
                  </div>
                  <div className="appointment-preview-copy">
                    <strong>{appointment.appointmentReason}</strong>
                    <span>{formatDate(appointment.appointmentDateTime)}</span>
                  </div>
                  <StatusPill status={appointment.status} />
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="panel care-panel">
          <span className="eyebrow">QUICK ACCESS</span>
          <h2>Care, made simpler</h2>
          <p className="muted">Go straight to the tools you need most.</p>
          <div className="quick-links">
            {session.role === 'PATIENT' ? (
              <>
                <QuickLink title="Book a visit" detail="Browse doctors and available times" marker="＋" onClick={() => onNavigate('appointments')} />
                <QuickLink title="My health records" detail="Review notes and prescriptions" marker="▤" onClick={() => onNavigate('records')} />
              </>
            ) : (
              <>
                <QuickLink title="Manage appointments" detail="Review visits and update status" marker="◷" onClick={() => onNavigate('appointments')} />
                <QuickLink title="Browse care team" detail="Find departments and doctors" marker="✚" onClick={() => onNavigate('doctors')} />
              </>
            )}
          </div>
        </div>
      </section>

      <section className="privacy-note">
        <span className="privacy-icon">✓</span>
        <div><strong>Your information is protected</strong><span>Access to patient information is limited by your account permissions.</span></div>
      </section>
    </div>
  )
}

function StatCard({ label, value, icon, tone, loading }: { label: string; value: string | number; icon: string; tone: string; loading?: boolean }) {
  return (
    <article className="stat-card">
      <div className={`stat-icon stat-${tone}`}>{icon}</div>
      <span>{label}</span>
      {loading ? (
        <span className="skeleton skeleton-value" aria-label="Loading value" />
      ) : (
        <strong className="stat-value">
          {typeof value === 'number' ? <CountUpNumber value={value} /> : value}
        </strong>
      )}
      <div className="stat-foot"><span className="stat-foot-dot" /> Updated just now</div>
    </article>
  )
}

function QuickLink({ title, detail, marker, onClick }: { title: string; detail: string; marker: string; onClick: () => void }) {
  return (
    <button className="quick-link" onClick={onClick} type="button">
      <span className="quick-link-marker">{marker}</span>
      <span><strong>{title}</strong><small>{detail}</small></span>
      <span className="quick-link-arrow">›</span>
    </button>
  )
}

export function StatusPill({ status }: { status: string }) {
  return <span className={`status-pill status-${status.toLowerCase()}`}>{status.toLowerCase()}</span>
}
