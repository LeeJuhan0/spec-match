import type { ReactNode } from 'react'
import { Icon, type IconName } from './Icon'

export function Card({ title, icon, children }: { title?: string; icon?: IconName; children: ReactNode }) {
  return (
    <section className="card">
      {title && (
        <h2 className="card-title">
          {icon && <Icon name={icon} />}
          {title}
        </h2>
      )}
      {children}
    </section>
  )
}

export function Field({ label, hint, error, children }: { label: string; hint?: string; error?: string; children: ReactNode }) {
  return (
    <div className={error ? 'field invalid' : 'field'}>
      <label>{label}</label>
      {children}
      {error && <p className="error">{error}</p>}
      {!error && hint && <p className="hint">{hint}</p>}
    </div>
  )
}

export function Badge({ tone, children }: { tone: 'positive' | 'critical' | 'neutral' | 'brand'; children: ReactNode }) {
  return <span className={`badge ${tone}`}>{children}</span>
}
