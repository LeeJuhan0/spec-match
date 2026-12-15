import { useEffect, useState } from 'react'
import { getCertificates, getLoginOptions, getMe, logout, matchPostings, saveSpec } from '../../api'
import { ApiError, type Certificate, type MatchResponse, type User } from '../../api/types'
import { CertificatePicker } from '../../components/CertificatePicker'
import { Icon } from '../../components/Icon'
import { Snow } from '../../components/Snow'
import { Card, Field } from '../../components/ui'
import { PostingCard } from './PostingCard'
import { EMPTY_FORM, SCORE_FIELDS, fromUserSpec, isEmptySpec, loadForm, saveForm, toRequest, toUserSpec, validate, type SpecForm } from './specForm'

const OPIC = ['NL', 'NM', 'NH', 'IL', 'IM1', 'IM2', 'IM3', 'IH', 'AL']
const FILTERS = [
  ['all', '전체'],
  ['eligible', '지원 가능'],
  ['ineligible', '지원 자격 미충족'],
] as const
type Filter = (typeof FILTERS)[number][0]

const SORTS = [
  ['percent', '충족률 높은 순'],
  ['latest', '최근 등록 순'],
  ['name', '기관 이름 순'],
] as const
type Sort = (typeof SORTS)[number][0]

const unique = (values: string[]) => [...new Set(values)].sort((a, b) => a.localeCompare(b, 'ko'))

const DEGREES = [
  ['HIGH_SCHOOL', '고졸'],
  ['ASSOCIATE', '전문학사'],
  ['BACHELOR', '학사'],
  ['MASTER', '석사'],
  ['DOCTOR', '박사'],
]

export function MatchPage() {
  const [form, setForm] = useState<SpecForm>(loadForm)
  const [targets, setTargets] = useState<Record<string, string>>({})
  const [matches, setMatches] = useState<MatchResponse[] | null>(null)
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [failure, setFailure] = useState('')
  const [loading, setLoading] = useState(false)
  const [certificates, setCertificates] = useState<Certificate[]>([])
  const [user, setUser] = useState<User | null>(null)
  const [googleLogin, setGoogleLogin] = useState(false)
  const [filter, setFilter] = useState<Filter>('all')
  const [financialOnly, setFinancialOnly] = useState(false)
  const [region, setRegion] = useState('')
  const [jobField, setJobField] = useState('')
  const [sort, setSort] = useState<Sort>('percent')

  const run = async (nextForm: SpecForm, nextTargets: Record<string, string>) => {
    const found = validate(nextForm)
    setErrors(found)
    if (Object.keys(found).length > 0) return
    setLoading(true)
    setFailure('')
    try {
      setMatches(await matchPostings(toRequest(nextForm, nextTargets)))
      if (user) await saveSpec(toUserSpec(nextForm))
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
    run(form, targets)
    getCertificates().then(setCertificates).catch(() => setCertificates([]))
    getLoginOptions().then((options) => setGoogleLogin(options.google)).catch(() => setGoogleLogin(false))
    getMe()
      .then((me) => {
        setUser(me)
        if (me === null || isEmptySpec(me.spec)) return
        const saved = fromUserSpec(me.spec)
        setForm(saved)
        saveForm(saved)
        run(saved, targets)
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
    run(next, targets)
  }

  const chooseTarget = (noticeId: string, target: string) => {
    const next = { ...targets, [noticeId]: target }
    setTargets(next)
    run(form, next)
  }

  const reset = () => {
    setForm(EMPTY_FORM)
    saveForm(EMPTY_FORM)
    run(EMPTY_FORM, targets)
  }

  const counts = {
    all: matches?.length ?? 0,
    eligible: matches?.filter((match) => match.eligible).length ?? 0,
    ineligible: matches?.filter((match) => !match.eligible).length ?? 0,
  }
  const regions = unique(matches?.flatMap((match) => match.regions) ?? [])
  const jobFields = unique(matches?.flatMap((match) => match.jobFields) ?? [])
  const shown = (matches ?? [])
    .filter((match) => filter === 'all' || match.eligible === (filter === 'eligible'))
    .filter((match) => !financialOnly || match.financial)
    .filter((match) => region === '' || match.regions.includes(region))
    .filter((match) => jobField === '' || match.jobFields.includes(jobField))
    .sort((a, b) => {
      if (sort === 'name') return a.organization.localeCompare(b.organization, 'ko')
      if (sort === 'latest') return (b.registeredOn ?? '').localeCompare(a.registeredOn ?? '')
      return (b.percent ?? -1) - (a.percent ?? -1)
    })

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
        {FILTERS.map(([value, label]) => (
          <button key={value} className={value === filter ? 'chip selected' : 'chip'} onClick={() => setFilter(value)}>
            {value === 'all' && <Icon name="filter" size={16} />}
            {label}
            <span className="n">{counts[value]}</span>
          </button>
        ))}
        <button className={financialOnly ? 'chip selected' : 'chip'} onClick={() => setFinancialOnly(!financialOnly)}>
          <Icon name="FINANCE" size={16} />
          금융 공기업
        </button>
        <select className="chip" aria-label="지역" value={region} onChange={(event) => setRegion(event.target.value)}>
          <option value="">지역 전체</option>
          {regions.map((name) => (
            <option key={name}>{name}</option>
          ))}
        </select>
        <select className="chip" aria-label="직무" value={jobField} onChange={(event) => setJobField(event.target.value)}>
          <option value="">직무 전체</option>
          {jobFields.map((name) => (
            <option key={name}>{name}</option>
          ))}
        </select>
        <select className="chip" aria-label="정렬" value={sort} onChange={(event) => setSort(event.target.value as Sort)}>
          {SORTS.map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
        <span className="chip-count">{shown.length}건</span>
      </div>
      <div className="columns">
        <Card title="내 스펙" icon="user">
          <form
            className="stack"
            onSubmit={(event) => {
              event.preventDefault()
              run(form, targets)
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
          {matches !== null && matches.length === 0 && <p className="notice neutral">아직 공개된 공고가 없습니다. 수집한 공고는 원문 대조를 마친 뒤에 공개됩니다.</p>}
          {matches !== null && matches.length > 0 && shown.length === 0 && <p className="notice neutral">이 조건에 해당하는 공고가 없습니다.</p>}
          {shown.map((match) => <PostingCard key={match.noticeId} match={match} onTarget={(target) => chooseTarget(match.noticeId, target)} />)}
          <p className="footnote">
            로그인하지 않으면 입력한 스펙은 이 브라우저에만 저장되고 서버에는 남지 않습니다. 구글로 로그인하면 계정에 저장되어 다른 기기에서도 불러옵니다. 충족률은 공고문에서 AI 가 추출한 정량 기준만으로 계산한 참고 값이며, 지원 전에 공고 원문을 반드시 확인해야 합니다.
          </p>
        </div>
      </div>
    </div>
  )
}
