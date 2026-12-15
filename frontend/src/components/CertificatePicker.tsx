import { useState } from 'react'
import type { Certificate } from '../api/types'
import { Icon } from './Icon'

const MAX_SHOWN = 60

export function CertificatePicker({ all, selected, onChange }: { all: Certificate[]; selected: number[]; onChange: (ids: number[]) => void }) {
  const [query, setQuery] = useState('')
  const [open, setOpen] = useState(false)
  const keyword = query.replace(/\s+/g, '').toLowerCase()
  const candidates = all.filter((certificate) => !selected.includes(certificate.id) && certificate.name.replace(/\s+/g, '').toLowerCase().includes(keyword))
  const chosen = all.filter((certificate) => selected.includes(certificate.id))

  return (
    <div className="picker">
      {chosen.length > 0 && (
        <div className="row">
          {chosen.map((certificate) => (
            <span key={certificate.id} className="tag">
              {certificate.name}
              <button type="button" aria-label={`${certificate.name} 빼기`} onClick={() => onChange(selected.filter((id) => id !== certificate.id))}>
                <Icon name="remove" size={12} />
              </button>
            </span>
          ))}
        </div>
      )}
      <div className="picker-input">
        <input placeholder={all.length === 0 ? '공고에서 파싱한 자격증이 아직 없습니다' : '자격증 이름으로 찾기'} value={query} disabled={all.length === 0} onFocus={() => setOpen(true)} onChange={(event) => setQuery(event.target.value)} />
        <button type="button" className="pill" disabled={all.length === 0} onClick={() => setOpen(!open)}>
          <Icon name={open ? 'chevron' : 'plus'} size={14} />
          {open ? '접기' : '추가하기'}
        </button>
      </div>
      {open && all.length > 0 && (
        <ul className="picker-list">
          {candidates.length === 0 && <li className="picker-empty">찾는 자격증이 목록에 없습니다. 공고에 나온 자격증만 고를 수 있습니다.</li>}
          {candidates.slice(0, MAX_SHOWN).map((certificate) => (
            <li key={certificate.id}>
              <button type="button" onClick={() => onChange([...selected, certificate.id])}>
                <Icon name="plus" size={14} />
                {certificate.name}
              </button>
            </li>
          ))}
          {candidates.length > MAX_SHOWN && <li className="picker-empty">{candidates.length - MAX_SHOWN}개가 더 있습니다. 이름을 입력해 좁혀 주세요.</li>}
        </ul>
      )}
    </div>
  )
}
