import { useState, type ReactNode } from 'react'
import type { AuthSession, UserRole } from '../types/hospital'
import { Modal } from './Motion'

export type PageId = 'dashboard' | 'appointments' | 'patients' | 'doctors' | 'records'

export interface NavigationItem {
  id: PageId
  label: string
  marker: string
}

interface AppShellProps {
  session: AuthSession
  navigation: NavigationItem[]
  activePage: PageId
  onNavigate: (page: PageId) => void
  onSignOut: () => void
  children: ReactNode
}

const roleNames: Record<UserRole, string> = {
  PATIENT: 'Patient',
  DOCTOR: 'Doctor',
  RECEPTIONIST: 'Reception',
  ADMIN: 'Administrator',
}

function NavIcon({ id }: { id: PageId }) {
  switch (id) {
    case 'dashboard':
      return (
        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <rect x="3" y="3" width="7" height="7" rx="1.5" />
          <rect x="14" y="3" width="7" height="7" rx="1.5" />
          <rect x="14" y="14" width="7" height="7" rx="1.5" />
          <rect x="3" y="14" width="7" height="7" rx="1.5" />
        </svg>
      )
    case 'appointments':
      return (
        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <rect x="3" y="4" width="18" height="18" rx="2" />
          <line x1="16" y1="2" x2="16" y2="6" />
          <line x1="8" y1="2" x2="8" y2="6" />
          <line x1="3" y1="10" x2="21" y2="10" />
        </svg>
      )
    case 'patients':
      return (
        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
          <circle cx="9" cy="7" r="4" />
          <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
          <path d="M16 3.13a4 4 0 0 1 0 7.75" />
        </svg>
      )
    case 'doctors':
      return (
        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <path d="M22 12h-4l-3 9L9 3l-3 9H2" />
        </svg>
      )
    case 'records':
      return (
        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
          <polyline points="14 2 14 8 20 8" />
          <line x1="16" y1="13" x2="8" y2="13" />
          <line x1="16" y1="17" x2="8" y2="17" />
        </svg>
      )
  }
}

export function AppShell({
  session,
  navigation,
  activePage,
  onNavigate,
  onSignOut,
  children,
}: AppShellProps) {
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false)
  const [helpOpen, setHelpOpen] = useState(false)
  const initials = session.email.slice(0, 1).toUpperCase()
  const activeNav = navigation.find((item) => item.id === activePage)

  return (
    <div className={`app-shell ${sidebarCollapsed ? 'sidebar-collapsed' : ''}`}>
      <aside className="sidebar">
        <div className="sidebar-header">
          <div className="brand-lockup sidebar-brand">
            <span className="brand-mark">+</span>
            <span className="sidebar-brand-text">HealthCare+</span>
          </div>
          <button
            className="sidebar-toggle"
            type="button"
            onClick={() => setSidebarCollapsed((collapsed) => !collapsed)}
            aria-label={sidebarCollapsed ? 'Expand sidebar' : 'Collapse sidebar'}
            aria-expanded={!sidebarCollapsed}
            title={sidebarCollapsed ? 'Expand sidebar' : 'Collapse sidebar'}
          >
            <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
              {sidebarCollapsed
                ? <polyline points="9 18 15 12 9 6" />
                : <polyline points="15 18 9 12 15 6" />}
            </svg>
          </button>
        </div>
        <div className="sidebar-label">WORKSPACE</div>
        <nav className="side-navigation" aria-label="Main navigation">
          {navigation.map((item) => (
            <button
              className={`nav-item ${activePage === item.id ? 'nav-item-active' : ''}`}
              key={item.id}
              onClick={() => onNavigate(item.id)}
              title={sidebarCollapsed ? item.label : undefined}
              type="button"
            >
              <span className="nav-marker" aria-hidden="true"><NavIcon id={item.id} /></span>
              <span className="nav-label">{item.label}</span>
              {activePage === item.id && <span className="nav-active-dot" />}
            </button>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <button
            className="sidebar-help"
            type="button"
            onClick={() => setHelpOpen(true)}
            title={sidebarCollapsed ? 'Need help?' : undefined}
          >
            <span className="help-orb">?</span>
            <span className="sidebar-help-copy"><strong>Need help?</strong><small>Contact your care team</small></span>
          </button>
          <div className="sidebar-version">HEALTHCARE+ · HOSPITAL PORTAL</div>
        </div>
      </aside>

      <div className="main-column">
        <header className="topbar">
          <div className="mobile-brand brand-lockup">
            <span className="brand-mark">+</span>
            <span>HealthCare+</span>
          </div>
          <div className="topbar-context">
            <span className="topbar-dot" />
            <span>Hospital workspace</span>
            <span className="topbar-sep">/</span>
            <strong className="topbar-page">{activeNav?.label ?? 'Overview'}</strong>
          </div>
          <div className="user-menu">
            <span className="role-badge">{roleNames[session.role]}</span>
            <div className="user-avatar">{initials}</div>
            <div className="user-copy">
              <strong>{session.email}</strong>
              <span>Signed in</span>
            </div>
            <button className="button button-quiet signout-button" type="button" onClick={onSignOut}>
              Sign out
            </button>
          </div>
        </header>
        <main className="page-content">{children}</main>
        <footer className="page-footer">
          <span>HealthCare+ Hospital Management</span>
          <span>Secure care coordination</span>
        </footer>
      </div>

      <Modal
        open={helpOpen}
        onClose={() => setHelpOpen(false)}
        eyebrow="SUPPORT"
        title="Need help with your workspace?"
      >
        <p>Reach out to the right hospital team depending on what you need.</p>
        <ul className="modal-list">
          <li>
            <strong>Appointments & scheduling</strong>
            Contact reception to reschedule urgent visits or request an earlier slot.
          </li>
          <li>
            <strong>Medical records & prescriptions</strong>
            Your care team updates notes after each completed visit.
          </li>
          <li>
            <strong>Account access</strong>
            Staff and doctor profiles are managed by your hospital administrator.
          </li>
        </ul>
        <div className="modal-actions">
          <button className="button button-primary" type="button" onClick={() => setHelpOpen(false)}>
            Got it
          </button>
        </div>
      </Modal>
    </div>
  )
}
