import { useEffect, useState, type FormEvent } from 'react'
import { CountUpNumber } from '../components/Motion'
import { apiRequest } from '../services/api'
import type {
  Appointment,
  AuthSession,
  Doctor,
  MedicalRecord,
  Patient,
  Prescription,
} from '../types/hospital'

interface MedicalRecordsPageProps {
  session: AuthSession
  patient: Patient | null
  doctor: Doctor | null
}

function formValue(form: FormData, key: string) {
  return String(form.get(key) ?? '').trim()
}

function dateLabel(value: string) {
  return new Intl.DateTimeFormat(undefined, { dateStyle: 'medium' }).format(new Date(value))
}

export function MedicalRecordsPage({ session, patient, doctor }: MedicalRecordsPageProps) {
  const [patients, setPatients] = useState<Patient[]>([])
  const [selectedPatientId, setSelectedPatientId] = useState(patient?.id ?? '')
  const [appointments, setAppointments] = useState<Appointment[]>([])
  const [appointmentsPatientId, setAppointmentsPatientId] = useState('')
  const [records, setRecords] = useState<MedicalRecord[]>([])
  const [recordsPatientId, setRecordsPatientId] = useState('')
  const [selectedRecordId, setSelectedRecordId] = useState('')
  const [prescriptions, setPrescriptions] = useState<Prescription[]>([])
  const [prescriptionsRecordId, setPrescriptionsRecordId] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [today] = useState(() => new Date().toISOString().slice(0, 10))

  const isPatient = session.role === 'PATIENT'
  const canCreate = session.role === 'ADMIN' || session.role === 'DOCTOR'

  useEffect(() => {
    if (session.role === 'DOCTOR' || session.role === 'ADMIN') {
      apiRequest<Patient[]>('/api/patients', { token: session.accessToken })
        .then((items) => {
          setPatients(items)
        })
        .catch((cause: unknown) => setError(cause instanceof Error ? cause.message : 'Patient list could not be loaded.'))
    }
  }, [session.accessToken, session.role])

  useEffect(() => {
    if (!selectedPatientId) return
    let active = true
    const requestPatientId = selectedPatientId
    async function loadPatientRecords() {
      try {
        const recordList = await apiRequest<MedicalRecord[]>(
          `/api/medical-records?patientId=${requestPatientId}`,
          { token: session.accessToken },
        )
        if (active) {
          setRecords(recordList)
          setRecordsPatientId(requestPatientId)
          setError('')
        }
        if (canCreate) {
          const appointmentPath = session.role === 'DOCTOR' && doctor
            ? `/api/appointments?doctorId=${doctor.id}`
            : `/api/appointments?patientId=${requestPatientId}`
          const appointmentList = await apiRequest<Appointment[]>(appointmentPath, { token: session.accessToken })
          if (active) {
            setAppointments(appointmentList.filter((item) =>
              item.status === 'COMPLETED'
              && (session.role !== 'DOCTOR' || item.patientId === requestPatientId)))
            setAppointmentsPatientId(requestPatientId)
          }
        }
      } catch (cause) {
        if (active) setError(cause instanceof Error ? cause.message : 'Medical records could not be loaded.')
      }
    }
    void loadPatientRecords()
    return () => { active = false }
  }, [canCreate, doctor, selectedPatientId, session.accessToken, session.role])

  useEffect(() => {
    if (!selectedRecordId) return
    let active = true
    apiRequest<Prescription[]>(`/api/medical-records/${selectedRecordId}/prescriptions`, {
      token: session.accessToken,
    }).then((items) => {
      if (active) {
        setPrescriptions(items)
        setPrescriptionsRecordId(selectedRecordId)
      }
    }).catch((cause: unknown) => {
      if (active) setError(cause instanceof Error ? cause.message : 'Prescriptions could not be loaded.')
    })
    return () => { active = false }
  }, [selectedRecordId, session.accessToken])

  async function createRecord(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const formElement = event.currentTarget
    const form = new FormData(formElement)
    setBusy(true)
    setError('')
    setSuccess('')
    try {
      const record = await apiRequest<MedicalRecord>('/api/medical-records', {
        method: 'POST',
        token: session.accessToken,
        body: {
          appointmentId: formValue(form, 'appointmentId'),
          diagnosis: formValue(form, 'diagnosis'),
          treatmentNotes: formValue(form, 'treatmentNotes'),
        },
      })
      setSuccess('Medical record saved for the completed appointment.')
      setSelectedRecordId(record.id)
      const updated = await apiRequest<MedicalRecord[]>(
        `/api/medical-records?patientId=${record.patientId}`,
        { token: session.accessToken },
      )
      setRecords(updated)
      setRecordsPatientId(record.patientId)
      formElement.reset()
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Medical record could not be saved.')
    } finally {
      setBusy(false)
    }
  }

  async function createPrescription(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const formElement = event.currentTarget
    const form = new FormData(formElement)
    if (!selectedRecordId) {
      setError('Select a medical record before adding a prescription.')
      return
    }
    setBusy(true)
    setError('')
    setSuccess('')
    try {
      await apiRequest<Prescription>(`/api/medical-records/${selectedRecordId}/prescriptions`, {
        method: 'POST',
        token: session.accessToken,
        body: {
          prescriptionDate: formValue(form, 'prescriptionDate'),
          instructions: formValue(form, 'instructions'),
          medicines: [{
            medicineName: formValue(form, 'medicineName'),
            dosage: formValue(form, 'dosage'),
            frequency: formValue(form, 'frequency'),
            durationDays: Number(formValue(form, 'durationDays')),
          }],
        },
      })
      setSuccess('Prescription added to the selected record.')
      const items = await apiRequest<Prescription[]>(
        `/api/medical-records/${selectedRecordId}/prescriptions`,
        { token: session.accessToken },
      )
      setPrescriptions(items)
      setPrescriptionsRecordId(selectedRecordId)
      formElement.reset()
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Prescription could not be saved.')
    } finally {
      setBusy(false)
    }
  }

  const visibleRecords = recordsPatientId === selectedPatientId ? records : []
  const visibleAppointments = appointmentsPatientId === selectedPatientId ? appointments : []
  const visiblePrescriptions = prescriptionsRecordId === selectedRecordId ? prescriptions : []

  return (
    <div className="page-stack">
      <section className="page-heading">
        <div><span className="eyebrow">CLINICAL NOTES</span><h1>Medical records</h1><p className="muted">Secure visit notes and prescription history.</p></div>
        <div className="heading-count"><strong><CountUpNumber value={records.length} /></strong><span>records</span></div>
      </section>
      {error && <div className="inline-alert" role="alert">{error}</div>}
      {success && <div className="inline-success" role="status">{success}</div>}

      <section className="panel">
        <div className="panel-heading">
          <div><span className="eyebrow">PATIENT RECORDS</span><h2>{isPatient ? 'Your health history' : 'Select a patient'}</h2></div>
          {!isPatient && (
            <label className="patient-select field">
              <span>Patient</span>
              <select value={selectedPatientId} onChange={(event) => {
                setSelectedPatientId(event.target.value)
                setSelectedRecordId('')
              }}>
                <option value="">Choose patient</option>
                {patients.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
              </select>
            </label>
          )}
        </div>
        {visibleRecords.length === 0 ? (
          <div className="empty-state"><div className="empty-symbol">▤</div><strong>No medical records yet</strong><span>Completed visit notes and prescriptions will appear here.</span></div>
        ) : (
          <div className="record-list">
            {visibleRecords.map((record) => (
              <article className={`record-card ${selectedRecordId === record.id ? 'record-card-selected' : ''}`} key={record.id}>
                <button className="record-main" onClick={() => setSelectedRecordId(record.id)} type="button">
                  <span className="record-icon">✚</span>
                  <span className="record-copy"><strong>{record.diagnosis}</strong><small>Visit {record.appointmentId.slice(0, 8)} · {dateLabel(record.recordedAt)}</small></span>
                  <span className="record-arrow">›</span>
                </button>
                {selectedRecordId === record.id && (
                  <div className="record-details">
                    <div><span className="detail-label">Treatment notes</span><p>{record.treatmentNotes}</p></div>
                    <div className="prescription-list">
                      <span className="detail-label">Prescriptions</span>
                      {visiblePrescriptions.length === 0 ? <p className="muted">No prescriptions for this visit.</p> : visiblePrescriptions.map((prescription) => (
                        <div className="prescription-card" key={prescription.id}>
                          <div className="prescription-heading"><strong>{dateLabel(prescription.prescriptionDate)}</strong><span>{prescription.instructions}</span></div>
                          {prescription.medicines.map((medicine) => (
                            <div className="medicine-row" key={medicine.id}>
                              <strong>{medicine.medicineName}</strong>
                              <span>{medicine.dosage} · {medicine.frequency} · {medicine.durationDays} days</span>
                            </div>
                          ))}
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </article>
            ))}
          </div>
        )}
      </section>

      {canCreate && (
        <div className="content-columns">
          <section className="panel form-panel">
            <div className="panel-heading"><div><span className="eyebrow">COMPLETED VISIT</span><h2>Add medical record</h2></div></div>
            <form className="form-stack" onSubmit={createRecord}>
              <label className="field"><span>Appointment</span>
                <select name="appointmentId" defaultValue="" required>
                  <option value="" disabled>Select completed appointment</option>
                  {visibleAppointments.map((item) => (
                    <option key={item.id} value={item.id}>
                      {dateLabel(item.appointmentDateTime)} · {item.appointmentReason}
                    </option>
                  ))}
                </select>
              </label>
              <label className="field"><span>Diagnosis</span><input name="diagnosis" maxLength={2000} required /></label>
              <label className="field"><span>Treatment notes</span><textarea name="treatmentNotes" rows={4} maxLength={5000} required /></label>
              <button className="button button-primary" disabled={busy || visibleAppointments.length === 0} type="submit">
                {busy ? 'Saving record…' : 'Save medical record'}
              </button>
              {visibleAppointments.length === 0 && <p className="form-footnote">A completed appointment is required before creating a record.</p>}
            </form>
          </section>

          <section className="panel form-panel">
            <div className="panel-heading"><div><span className="eyebrow">MEDICATION</span><h2>Add prescription</h2></div></div>
            <form className="form-stack" onSubmit={createPrescription}>
              <label className="field"><span>Selected record</span>
                <select value={selectedRecordId} onChange={(event) => setSelectedRecordId(event.target.value)} required>
                  <option value="">Select a record</option>
                  {visibleRecords.map((record) => <option key={record.id} value={record.id}>{record.diagnosis} · {dateLabel(record.recordedAt)}</option>)}
                </select>
              </label>
              <label className="field"><span>Prescription date</span><input name="prescriptionDate" type="date" max={today} defaultValue={today} required /></label>
              <label className="field"><span>Medicine</span><input name="medicineName" maxLength={200} required /></label>
              <div className="form-row">
                <label className="field"><span>Dosage</span><input name="dosage" placeholder="e.g. 500 mg" maxLength={200} required /></label>
                <label className="field"><span>Frequency</span><input name="frequency" placeholder="e.g. twice daily" maxLength={200} required /></label>
              </div>
              <label className="field"><span>Duration (days)</span><input name="durationDays" type="number" min={1} max={365} required /></label>
              <label className="field"><span>Instructions</span><textarea name="instructions" rows={2} maxLength={2000} /></label>
              <button className="button button-secondary" disabled={busy || visibleRecords.length === 0} type="submit">
                {busy ? 'Saving prescription…' : 'Add prescription'}
              </button>
            </form>
          </section>
        </div>
      )}
    </div>
  )
}
