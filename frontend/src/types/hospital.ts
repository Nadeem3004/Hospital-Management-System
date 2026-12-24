export type UserRole = 'PATIENT' | 'DOCTOR' | 'RECEPTIONIST' | 'ADMIN'
export type AppointmentStatus = 'BOOKED' | 'CANCELLED' | 'COMPLETED'

export interface AuthSession {
  accessToken: string
  tokenType: string
  expiresAt: string
  userId: string
  email: string
  role: UserRole
}

export interface Patient {
  id: string
  name: string
  dateOfBirth: string
  gender: string
  phoneNumber: string
  email: string
}

export interface Department {
  id: string
  name: string
}

export interface Doctor {
  id: string
  name: string
  specialization: string
  phoneNumber: string
  email: string
  departmentId: string
  departmentName: string
}

export interface Availability {
  id: string
  doctorId: string
  startsAt: string
  endsAt: string
  reserved: boolean
}

export interface Appointment {
  id: string
  patientId: string
  doctorId: string
  appointmentDateTime: string
  appointmentReason: string
  status: AppointmentStatus
}

export interface AppointmentHistory {
  id: string
  appointmentId: string
  status: AppointmentStatus
  remarks: string | null
  createdAt: string
}

export interface MedicalRecord {
  id: string
  appointmentId: string
  patientId: string
  doctorId: string
  diagnosis: string
  treatmentNotes: string
  recordedAt: string
}

export interface PrescriptionMedicine {
  id: string
  medicineName: string
  dosage: string
  frequency: string
  durationDays: number
}

export interface Prescription {
  id: string
  recordId: string
  prescriptionDate: string
  instructions: string | null
  medicines: PrescriptionMedicine[]
}
