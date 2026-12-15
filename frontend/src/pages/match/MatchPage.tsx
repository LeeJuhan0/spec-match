import { useEffect, useState } from 'react'
import { getCertificates, getLoginOptions, getMe, logout, matchPostings, saveSpec } from '../../api'
import { ApiError, type Certificate, type Eligibility, type MatchCondition, type MatchPage as MatchPageData, type MatchSort, type User } from '../../api/types'
import { CertificatePicker } from '../../components/CertificatePicker'
import { Icon } from '../../components/Icon'
import { InquiryDialog } from '../../components/InquiryDialog'
import { Snow } from '../../components/Snow'
import { Card, Field } from '../../components/ui'
import { PostingCard } from './PostingCard'
import { EMPTY_FORM, SCORE_FIELDS, fromUserSpec, isEmptySpec, loadForm, saveForm, toRequest, toUserSpec, validate, type SpecForm } from './specForm'

const OPIC = ['NL', 'NM', 'NH', 'IL', 'IM1', 'IM2', 'IM3', 'IH', 'AL']
const ELIGIBILITIES: [Eligibility, string, 'all' | 'eligible' | 'ineligible'][] = [
  ['ALL', '전체', 'all'],
  ['ELIGIBLE', '지원 가능', 'eligible'],
  ['INELIGIBLE', '지원 자격 미충족', 'ineligible'],
]
const SORTS: [MatchSort, string][] = [
  ['PERCENT', '충족률 높은 순'],
  ['LATEST', '최근 등록 순'],
  ['NAME', '기관 이름 순'],
]
const DEGREES = [
  ['HIGH_SCHOOL', '고졸'],
  ['ASSOCIATE', '전문학사'],
  ['BACHELOR', '학사'],
  ['MASTER', '석사'],
  ['DOCTOR', '박사'],
]
const FIRST: MatchCondition = { page: 0, eligibility: 'ALL', financial: false, region: '', jobField: '', sort: 'PERCENT' }

function pagesAround(current: number, total: number): number[] {
  const start = Math.max(0, Math.min(current - 2, total - 5))
  return Array.from({ length: Math.min(5, total) }, (_, index) => start + index)
}

export function MatchPage() {
  const [form, setForm] = useState<SpecForm>(loadForm)
  const [targets, setTargets] = useState<Record<string, string>>({})
  const [condition, setCondition] = useState<MatchCondition>(FIRST)
  const [result, setResult] = useState<MatchPageData | null>(null)
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [failure, setFailure] = useState('')
  const [loading, setLoading] = useState(false)
  const [certificates, setCertificates] = useState<Certificate[]>([])
  const [user, setUser] = useState<User | null>(null)
  const [googleLogin, setGoogleLogin] = useState(false)

  const run = async (nextForm: SpecForm, nextTargets: Record<string, string>, nextCondition: MatchCondition, save = false) => {
    const found = validate(nextForm)
    setErrors(found)
    if (Object.keys(found).length > 0) return
    setLoading(true)
    setFailure('')
    try {
      setResult(await matchPostings(toRequest(nextForm, nextTargets), nextCondition))
      if (save && user) await saveSpec(toUserSpec(nextForm))
    } catch (error) {
      if (error instanceof ApiError) {
        setErrors(Object.fromEntries(error.details.map((detail) => [detail.field, detail.reason])))
        setFailure(error.message)
      } else {
        setFailure('서버에 연결하지 못했습니다. 잠시 뒤 다시 시도해 주세요.')
      }
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    run(form, targets, condition)
    getCertificates().then(setCertificates).catch(() => setCertificates([]))
    getLoginOptions().then((options) => setGoogleLogin(options.google)).catch(() => setGoogleLogin(false))
    getMe()
      .then((me) => {
        setUser(me)
        if (me === null || isEmptySpec(me.spec)) return
        const saved = fromUserSpec(me.spec)
        setForm(saved)
        saveForm(saved)
        run(saved, targets, condition)
      })
      .catch(() => setUser(null))
  }, [])

  const change = (key: keyof SpecForm, value: string) => {
    const next = { ...form, [key]: value }
    setForm(next)
    saveForm(next)
    setErrors(validate(next))
  }

  const changeCertificates = (certificateIds: number[]) => {
    const next = { ...form, certificateIds }
    setForm(next)
    saveForm(next)
    run(next, targets, condition, true)
  }

  const chooseTarget = (noticeId: string, target: string) => {
    const next = { ...targets, [noticeId]: target }
    setTargets(next)
    run(form, next, condition)
  }

  const search = (changes: Partial<MatchCondition>) => {
    const next = { ...condition, page: 0, ...changes }
    setCondition(next)
    run(form, targets, next)
    if (changes.page !== undefined) window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const reset = () => {
    setForm(EMPTY_FORM)
    saveForm(EMPTY_FORM)
    run(EMPTY_FORM, targets, condition, true)
  }

  const matches = result?.matches
  const counts = result?.counts ?? { all: 0, eligible: 0, ineligible: 0 }

  return (
    <div className="page">
      <Snow />
      <header className="header">
        <span className="logo">
          <Icon name="logo" size={28} />
          스펙매치
        </span>
        <span className="row">
          <span className="count">
            <Icon name="building" size={16} />
            공개된 공고 {counts.all}건
          </span>
          <InquiryDialog />
          {user && (
            <button className="count as-button" onClick={() => logout().then(() => location.reload())}>
              <Icon name="user" size={16} />
              {user.displayName} · 로그아웃
            </button>
          )}
          {!user && googleLogin && (
            <a className="count as-button" href="/oauth2/authorization/google">
              <Icon name="user" size={16} />
              구글로 로그인하고 스펙 저장
            </a>
          )}
        </span>
      </header>
      <h1 className="page-title">
        <Icon name="check" size={24} />
        내 스펙에 맞는 공기업 공고
      </h1>
      <p className="page-sub">공고문의 어학, 한국사, 자격증, 학위 기준과 내 스펙을 맞춰 지원 자격과 정량 충족률을 보여 줍니다.</p>
      <div className="chips">
        {ELIGIBILITIES.map(([value, label, key]) => (
          <button key={value} className={value === condition.eligibility ? 'chip selected' : 'chip'} onClick={() => search({ eligibility: value })}>
            {value === 'ALL' && <Icon name="filter" size={16} />}
            {label}
            <span className="n">{counts[key]}</span>
          </button>
        ))}
        <button className={condition.financial ? 'chip selected' : 'chip'} onClick={() => search({ financial: !condition.financial })}>
          <Icon name="FINANCE" size={16} />
          금융 공기업
        </button>
        <select className="chip" aria-label="지역" value={condition.region} onChange={(event) => search({ region: event.target.value })}>
          <option value="">지역 전체</option>
          {result?.regions.map((name) => <option key={name}>{name}</option>)}
        </select>
        <select className="chip" aria-label="직무" value={condition.jobField} onChange={(event) => search({ jobField: event.target.value })}>
          <option value="">직무 전체</option>
          {result?.jobFields.map((name) => <option key={name}>{name}</option>)}
        </select>
        <select className="chip" aria-label="정렬" value={condition.sort} onChange={(event) => search({ sort: event.target.value as MatchSort })}>
          {SORTS.map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
        {matches && <span className="chip-count">{matches.totalElements}건</span>}
      </div>
      <div className="columns">
        <Card title="내 스펙" icon="user">
          <form
            className="stack"
            onSubmit={(event) => {
              event.preventDefault()
              run(form, targets, condition, true)
            }}
          >
            <div className="grid-2">
              {SCORE_FIELDS.map((field) => (
                <Field key={field.key} label={field.label} error={errors[field.key]} hint={form[field.key].trim() === '' ? `비워 두면 미응시 · ${field.max}점 만점` : `${field.max}점 만점`}>
                  <input inputMode="numeric" placeholder="미응시" value={form[field.key]} onChange={(event) => change(field.key, event.target.value)} />
                </Field>
              ))}
              <Field label="오픽">
                <select value={form.opic} onChange={(event) => change('opic', event.target.value)}>
                  <option value="">미응시</option>
                  {OPIC.map((grade) => (
                    <option key={grade}>{grade}</option>
                  ))}
                </select>
              </Field>
              <Field label="한국사능력검정" error={errors.koreanHistoryGrade}>
                <select value={form.koreanHistoryGrade} onChange={(event) => change('koreanHistoryGrade', event.target.value)}>
                  <option value="">미응시</option>
                  {[1, 2, 3, 4, 5, 6].map((grade) => (
                    <option key={grade} value={grade}>
                      {grade}급
                    </option>
                  ))}
                </select>
              </Field>
            </div>
            <Field label="최종 학위">
              <select value={form.degree} onChange={(event) => change('degree', event.target.value)}>
                <option value="">선택 안 함</option>
                {DEGREES.map(([value, label]) => (
                  <option key={value} value={value}>
                    {label}
                  </option>
                ))}
              </select>
            </Field>
            <Field label="보유 자격증" hint="공고에서 파싱한 자격증 목록에서 골라 추가합니다. 여러 개를 넣을 수 있습니다.">
              <CertificatePicker all={certificates} selected={form.certificateIds} onChange={changeCertificates} />
            </Field>
            {failure && <p className="notice critical">{failure}</p>}
            <button className="button block" disabled={loading || Object.keys(errors).length > 0}>
              {loading ? '계산하는 중' : '매칭 결과 보기'}
            </button>
            <button type="button" className="pill" style={{ alignSelf: 'center' }} onClick={reset}>
              입력 지우기
            </button>
          </form>
        </Card>
        <div>
          {matches && counts.all === 0 && <p className="notice neutral">조건에 맞는 공개된 공고가 없습니다.</p>}
          {matches && counts.all > 0 && matches.items.length === 0 && <p className="notice neutral">이 조건에 해당하는 공고가 없습니다.</p>}
          {matches?.items.map((match) => <PostingCard key={match.noticeId} match={match} onTarget={(target) => chooseTarget(match.noticeId, target)} />)}
          {matches && matches.totalPages > 1 && (
            <nav className="pagination" aria-label="페이지">
              <button className="pill" disabled={matches.page === 0} onClick={() => search({ page: matches.page - 1 })}>
                이전
              </button>
              {pagesAround(matches.page, matches.totalPages).map((page) => (
                <button key={page} className={page === matches.page ? 'pill selected' : 'pill'} aria-current={page === matches.page} onClick={() => search({ page })}>
                  {page + 1}
                </button>
              ))}
              <button className="pill" disabled={matches.page >= matches.totalPages - 1} onClick={() => search({ page: matches.page + 1 })}>
                다음
              </button>
              <span className="chip-count">
                {matches.page + 1} / {matches.totalPages} 쪽
              </span>
            </nav>
          )}
          <p className="footnote">
            로그인하지 않으면 입력한 스펙은 이 브라우저에만 저장되고 서버에는 남지 않습니다. 구글로 로그인하면 계정에 저장되어 다른 기기에서도 불러옵니다. 충족률은 공고문에서 AI 가 추출한 정량 기준만으로 계산한 참고 값이며, 지원 전에 공고 원문을 반드시 확인해야 합니다.
          </p>
        </div>
      </div>
    </div>
  )
}
