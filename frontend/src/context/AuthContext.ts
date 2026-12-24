import { createContext } from 'react'
import type { AuthSession } from '../types/hospital'

export interface AuthContextValue {
  session: AuthSession | null
  signIn: (email: string, password: string) => Promise<void>
  register: (email: string, password: string) => Promise<void>
  signOut: () => void
}

export const AuthContext = createContext<AuthContextValue | null>(null)
