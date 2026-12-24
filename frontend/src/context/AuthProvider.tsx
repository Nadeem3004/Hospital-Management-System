import { useMemo, useState, type ReactNode } from 'react'
import { apiRequest } from '../services/api'
import type { AuthSession } from '../types/hospital'
import { AuthContext } from './AuthContext'

const storageKey = 'hospital-management-session'

function readSavedSession(): AuthSession | null {
  const saved = sessionStorage.getItem(storageKey)
  if (!saved) return null
  try {
    const session: AuthSession = JSON.parse(saved)
    const expiry = Date.parse(session.expiresAt)
    if (!session.accessToken || !Number.isFinite(expiry) || expiry <= Date.now()) {
      sessionStorage.removeItem(storageKey)
      return null
    }
    return session
  } catch {
    sessionStorage.removeItem(storageKey)
    return null
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<AuthSession | null>(readSavedSession)

  async function establishSession(path: string, email: string, password: string) {
    const result = await apiRequest<AuthSession>(path, {
      method: 'POST',
      body: { email, password },
    })
    sessionStorage.setItem(storageKey, JSON.stringify(result))
    setSession(result)
  }

  const value = useMemo(
    () => ({
      session,
      signIn: (email: string, password: string) => establishSession('/api/auth/login', email, password),
      register: (email: string, password: string) => establishSession('/api/auth/register', email, password),
      signOut: () => {
        sessionStorage.removeItem(storageKey)
        setSession(null)
      },
    }),
    [session],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
