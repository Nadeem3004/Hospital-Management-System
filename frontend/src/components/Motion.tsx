import { useEffect, useRef, useState, type ReactNode } from 'react'

function prefersReducedMotion() {
  return typeof window !== 'undefined' && window.matchMedia('(prefers-reduced-motion: reduce)').matches
}

interface CountUpNumberProps {
  value: number
  duration?: number
}

export function CountUpNumber({ value, duration = 650 }: CountUpNumberProps) {
  const [display, setDisplay] = useState(() => (prefersReducedMotion() ? value : 0))
  const previousRef = useRef(prefersReducedMotion() ? value : 0)

  useEffect(() => {
    const startValue = previousRef.current
    const delta = value - startValue
    if (delta === 0 || prefersReducedMotion()) {
      previousRef.current = value
      const id = window.requestAnimationFrame(() => setDisplay(value))
      return () => window.cancelAnimationFrame(id)
    }

    let frame = 0
    const startTime = performance.now()

    function step(now: number) {
      const progress = Math.min((now - startTime) / duration, 1)
      const eased = 1 - Math.pow(1 - progress, 3)
      const next = Math.round(startValue + delta * eased)
      setDisplay(next)
      if (progress < 1) {
        frame = window.requestAnimationFrame(step)
      } else {
        previousRef.current = value
      }
    }

    frame = window.requestAnimationFrame(step)
    return () => window.cancelAnimationFrame(frame)
  }, [duration, value])

  return <>{display}</>
}

interface ModalProps {
  open: boolean
  title: string
  eyebrow?: string
  onClose: () => void
  children: ReactNode
}

export function Modal({ open, title, eyebrow, onClose, children }: ModalProps) {
  useEffect(() => {
    if (!open) return
    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === 'Escape') onClose()
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onClose, open])

  if (!open) return null

  return (
    <div
      className="modal-backdrop"
      onClick={onClose}
      role="presentation"
    >
      <div
        className="modal-dialog"
        role="dialog"
        aria-modal="true"
        aria-labelledby="modal-title"
        onClick={(event) => event.stopPropagation()}
      >
        <div className="modal-header">
          <div>
            {eyebrow && <span className="eyebrow">{eyebrow}</span>}
            <h2 id="modal-title">{title}</h2>
          </div>
          <button
            className="modal-close"
            type="button"
            onClick={onClose}
            aria-label="Close dialog"
          >
            ×
          </button>
        </div>
        <div className="modal-body">{children}</div>
      </div>
    </div>
  )
}

export interface ChartSegment {
  label: string
  value: number
  color: string
}

interface AnimatedDonutChartProps {
  segments: ChartSegment[]
  centerValue: number
  centerLabel: string
}

export function AnimatedDonutChart({ segments, centerValue, centerLabel }: AnimatedDonutChartProps) {
  const [drawn, setDrawn] = useState(prefersReducedMotion)

  useEffect(() => {
    if (prefersReducedMotion()) return
    const frame = window.requestAnimationFrame(() => setDrawn(true))
    return () => window.cancelAnimationFrame(frame)
  }, [])

  const size = 128
  const stroke = 14
  const radius = (size - stroke) / 2
  const circumference = 2 * Math.PI * radius
  const total = segments.reduce((sum, item) => sum + item.value, 0)

  const arcs = segments.reduce<{ items: Array<ChartSegment & { length: number; offset: number }>; cursor: number }>(
    (acc, segment) => {
      if (total <= 0 || segment.value <= 0) return acc
      const length = (segment.value / total) * circumference
      acc.items.push({ ...segment, length, offset: acc.cursor })
      acc.cursor += length
      return acc
    },
    { items: [], cursor: 0 },
  ).items

  return (
    <div className="chart-widget">
      <div className="chart-donut-wrap">
        <svg
          className="chart-donut"
          viewBox={`0 0 ${size} ${size}`}
          width={size}
          height={size}
          role="img"
          aria-label={`${centerLabel}: ${centerValue}`}
        >
          <circle
            className="chart-track"
            cx={size / 2}
            cy={size / 2}
            r={radius}
            strokeWidth={stroke}
          />
          {arcs.map((arc, index) => (
            <circle
              key={arc.label}
              className="chart-segment"
              cx={size / 2}
              cy={size / 2}
              r={radius}
              stroke={arc.color}
              strokeWidth={stroke}
              strokeDasharray={`${arc.length} ${circumference}`}
              strokeDashoffset={drawn ? -arc.offset : circumference}
              style={{ transitionDelay: `${index * 120}ms` }}
            />
          ))}
        </svg>
        <div className="chart-donut-center">
          <strong><CountUpNumber value={centerValue} /></strong>
          <span>{centerLabel}</span>
        </div>
      </div>

      <div className="chart-legend">
        {segments.map((segment, index) => {
          const share = total > 0 ? Math.round((segment.value / total) * 100) : 0
          return (
            <div className="chart-legend-row" key={segment.label}>
              <div className="chart-legend-label">
                <span className="chart-swatch" style={{ background: segment.color }} />
                <span>{segment.label}</span>
              </div>
              <div className="chart-bar-track">
                <div
                  className="chart-bar-fill"
                  style={{
                    background: segment.color,
                    transform: drawn ? `scaleX(${total > 0 ? segment.value / total : 0})` : 'scaleX(0)',
                    transitionDelay: `${140 + index * 90}ms`,
                  }}
                />
              </div>
              <span className="chart-legend-value">
                <CountUpNumber value={segment.value} />
                <small>{share}%</small>
              </span>
            </div>
          )
        })}
      </div>
    </div>
  )
}

export function SkeletonList({ rows = 3 }: { rows?: number }) {
  return (
    <div className="skeleton-list" aria-busy="true" aria-label="Loading">
      {Array.from({ length: rows }).map((_, index) => (
        <div className="skeleton-row" key={index}>
          <span className="skeleton skeleton-chip" />
          <div className="skeleton-copy">
            <span className="skeleton skeleton-line skeleton-line-title" />
            <span className="skeleton skeleton-line skeleton-line-sub" />
          </div>
          <span className="skeleton skeleton-pill" />
        </div>
      ))}
    </div>
  )
}
