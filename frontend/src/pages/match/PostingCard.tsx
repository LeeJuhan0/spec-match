import { useState } from 'react'
import type { MatchGroup, MatchItem, MatchResponse } from '../../api/types'
import { Icon } from '../../components/Icon'
import { Badge } from '../../components/ui'

const UNIT = { POINT: '점', PERCENT: '%' }
const COMMON = '공통'
const TEST: Record<string, string> = { TOEIC: '토익', TOEIC_SPEAKING: '토익스피킹', TEPS: '텝스', TOEFL: '토플', OPIC: '오픽', KOREAN_HISTORY: '한국사', DEGREE: '학위', CERTIFICATE: '자격증' }
const NAMES_SHOWN = 8

function bestOf(group: MatchGroup): MatchItem {
  return [...group.items].sort((a, b) => b.earned - a.earned || Number(b.satisfied) - Number(a.satisfied))[0]
}

function holdingSummary(group: MatchGroup) {
  const names = [...new Set(group.items.flatMap((item) => item.certificates))]
  const owned = [...new Set(group.items.flatMap((item) => item.ownedCertificates))]
  return { names, owned }
}

function Detail({ group }: { group: MatchGroup }) {
  const [all, setAll] = useState(false)
  const unit = UNIT[group.unit]
  if (group.items[0].rule === 'HOLDING') {
    const { names, owned } = holdingSummary(group)
    const tiers = group.items.filter((item) => item.certificates.length > 0)
    const scored = group.role !== 'REQUIREMENT'
    return (
      <div className="detail">
        <p>
          인정 자격증 {names.length}종
          {scored && (group.combine === 'SUM' ? ` · 자격증마다 점수를 더해 최대 ${group.max}${unit}` : ` · 가장 높은 하나만 인정 · 최대 ${group.max}${unit}`)}
          {!scored && ' 중 하나 이상 보유'}
        </p>
        <p>{owned.length > 0 ? `보유: ${owned.join(', ')}` : '보유한 인정 자격증 없음'}</p>
        {(all ? tiers : tiers.slice(0, 2)).map((item, index) => (
          <p key={index} className="names">
            {scored && (
              <strong>
                {item.points}
                {unit}
                {item.maxCount > 1 && ` (최대 ${item.maxCount}개)`}
              </strong>
            )}{' '}
            {(all ? item.certificates : item.certificates.slice(0, NAMES_SHOWN)).join(', ')}
            {!all && item.certificates.length > NAMES_SHOWN && ` 외 ${item.certificates.length - NAMES_SHOWN}종`}
          </p>
        ))}
        {(tiers.length > 2 || names.length > NAMES_SHOWN) && (
          <button type="button" className="text-button" style={{ margin: 0, alignSelf: 'flex-start' }} onClick={() => setAll(!all)}>
            {all ? '접기' : `점수 등급 ${tiers.length}개와 자격증 모두 보기`}
          </button>
        )}
      </div>
    )
  }
  const tests = [...new Set(group.items.map((item) => TEST[item.test]))]
  const entered = group.items.filter((item) => item.entered)
  return (
    <div className="detail">
      <p>{tests.length > 1 ? `${tests.join(', ')} 중 하나만 충족하면 됩니다` : `${tests[0]} 성적으로 판단합니다`}</p>
      <p>{entered.length > 0 ? `입력한 시험: ${[...new Set(entered.map((item) => TEST[item.test]))].join(', ')}` : '미응시 (입력한 성적 없음)'}</p>
    </div>
  )
}

function Group({ group }: { group: MatchGroup }) {
  const [quote, setQuote] = useState(false)
  const best = bestOf(group)
  const ratio = group.max > 0 ? (group.earned / group.max) * 100 : 0
  return (
    <div className="group">
      <div className="spread">
        <span className="group-label">
          <span className="category">
            <Icon name={group.category} size={16} />
          </span>
          {group.label}
          {group.stage && <small className="group-stage">{group.stage}</small>}
        </span>
        {group.role === 'REQUIREMENT' ? (
          <Badge tone={group.satisfied ? 'positive' : 'critical'}>{group.satisfied ? '충족' : '미충족'}</Badge>
        ) : (
          <span className="group-score">
            <strong>{group.earned}</strong> / {group.max}
            {UNIT[group.unit]}
          </span>
        )}
      </div>
      {group.role !== 'REQUIREMENT' && (
        <div className="bar thin">
          <div style={{ width: `${ratio}%` }} />
        </div>
      )}
      <Detail group={group} />
      <button type="button" className="text-button" onClick={() => setQuote(!quote)}>
        {quote ? '근거 접기' : '공고문 근거 보기'}
      </button>
      {quote && <p className="quote">{best.quote || best.label}</p>}
    </div>
  )
}

function Advice({ match }: { match: MatchResponse }) {
  const missing = match.requirements.filter((group) => !group.satisfied)
  const gains = match.scores
    .filter((group) => group.max - group.earned > 0.005)
    .sort((a, b) => (b.max - b.earned) / b.max - (a.max - a.earned) / a.max)
    .slice(0, 3)
  if (missing.length === 0 && gains.length === 0) return null
  return (
    <div className="advice">
      <p className="advice-title">추가로 준비하면 좋은 항목</p>
      <ul>
        {missing.map((group) => (
          <li key={'r' + group.label}>
            <Badge tone="critical">지원 자격</Badge>
            {group.label} 기준을 먼저 충족해야 합니다
          </li>
        ))}
        {gains.map((group) => {
          const names = holdingSummary(group).names
          return (
            <li key={'s' + group.label}>
              <Badge tone="brand">
                +{Math.round((group.max - group.earned) * 100) / 100}
                {UNIT[group.unit]}
              </Badge>
              {group.label}
              {group.items[0].rule === 'HOLDING' && names.length > 0 && ` (예: ${names.slice(0, 3).join(', ')})`}
            </li>
          )
        })}
      </ul>
    </div>
  )
}

function Stages({ match }: { match: MatchResponse }) {
  if (match.stages.length === 0) return null
  return (
    <div className="stages">
      {match.stages.map((stage, index) => (
        <div key={stage.name} className="stage">
          <p className="stage-name">
            <span className="stage-order">{index + 1}</span>
            {stage.name}
            {stage.totalScore > 0 && <small>만점 {stage.totalScore}점</small>}
          </p>
          {stage.max > 0 && (
            <p className="stage-score">
              내 정량 점수 <strong>{stage.earned}</strong> / {stage.max}점
              {stage.totalScore > 0 && stage.max <= stage.totalScore && ` · 전형 만점의 ${Math.round((stage.max / stage.totalScore) * 100)}% 가 정량 항목`}
              {stage.totalScore > 0 && stage.max > stage.totalScore && ' · 항목별 만점의 합이 전형 만점보다 큽니다. 항목 사이의 합산 상한은 반영하지 못했습니다'}
            </p>
          )}
          <p>선발: {stage.selection}</p>
          <p>다음 전형 반영: {stage.carryOver}</p>
        </div>
      ))}
    </div>
  )
}

export function PostingCard({ match, onTarget }: { match: MatchResponse; onTarget: (target: string) => void }) {
  const earned = match.scores.reduce((sum, group) => sum + group.earned, 0)
  return (
    <section className="card">
      <div className="spread">
        <div>
          <p className="posting-org">
            {match.organization} · {match.period}
          </p>
          <p className="posting-title">{match.title}</p>
          <p className="posting-meta">
            {match.financial && <span>금융</span>}
            {match.regions.slice(0, 4).map((name) => (
              <span key={name}>{name}</span>
            ))}
            {match.regions.length > 4 && <span>외 {match.regions.length - 4}곳</span>}
            {match.jobFields.slice(0, 3).map((name) => (
              <span key={name}>{name}</span>
            ))}
          </p>
        </div>
        {match.percent !== null && (
          <p className="percent">
            {match.percent}
            <small>%</small>
          </p>
        )}
      </div>
      <div className="row" style={{ margin: '12px 0' }}>
        <Badge tone={match.eligible ? 'positive' : 'critical'}>
          <Icon name={match.eligible ? 'check' : 'close'} size={14} />
          {match.eligible ? '지원 자격 충족' : '지원 자격 미충족'}
        </Badge>
        {match.percent === null ? <Badge tone="neutral">정량 평가 항목 없음</Badge> : <Badge tone="neutral">정량 항목 {match.scores.length}개 · 받은 점수 합 {Math.round(earned * 100) / 100}</Badge>}
      </div>
      {match.percent !== null && (
        <div className="bar" role="progressbar" aria-valuenow={match.percent} aria-valuemin={0} aria-valuemax={100}>
          <div style={{ width: `${match.percent}%` }} />
        </div>
      )}
      {match.targets.length > 0 && match.targets.length <= 5 && (
        <div className="row" style={{ marginTop: 14 }}>
          {[COMMON, ...match.targets].map((target) => (
            <button key={target} className={target === match.target ? 'pill selected' : 'pill'} onClick={() => onTarget(target)}>
              {target === COMMON ? '공통 기준만' : target}
            </button>
          ))}
        </div>
      )}
      {match.targets.length > 5 && (
        <div className="field" style={{ marginTop: 14 }}>
          <label>모집 분야 ({match.targets.length}개)</label>
          <select value={match.target} onChange={(event) => onTarget(event.target.value)}>
            <option value={COMMON}>공통 기준만</option>
            {match.targets.map((target) => (
              <option key={target}>{target}</option>
            ))}
          </select>
        </div>
      )}
      <Stages match={match} />
      <Advice match={match} />
      <div style={{ marginTop: 12 }}>
        {[...match.requirements, ...match.scores].map((group) => (
          <Group key={group.role + group.label} group={group} />
        ))}
      </div>
      <div className="row" style={{ marginTop: 14 }}>
        <a className="pill" href={match.noticeUrl} target="_blank" rel="noreferrer">
          <Icon name="link" size={14} />
          공고 원문
        </a>
        <a className="pill" href={match.pdfUrl} target="_blank" rel="noreferrer">
          <Icon name="document" size={14} />
          공고문 PDF
        </a>
      </div>
    </section>
  )
}
