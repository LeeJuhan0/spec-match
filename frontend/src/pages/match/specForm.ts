import type { Degree, MatchRequest, OpicGrade, UserSpec } from '../../api/types'

export interface SpecForm {
  toeic: string
  toeicSpeaking: string
  teps: string
  toefl: string
  opic: string
  koreanHistoryGrade: string
  degree: string
  certificateIds: number[]
}

export const EMPTY_FORM: SpecForm = { toeic: '', toeicSpeaking: '', teps: '', toefl: '', opic: '', koreanHistoryGrade: '', degree: '', certificateIds: [] }

export const SCORE_FIELDS = [
  { key: 'toeic', label: '토익', max: 990 },
  { key: 'toeicSpeaking', label: '토익스피킹', max: 200 },
  { key: 'teps', label: '텝스 (New TEPS)', max: 600 },
  { key: 'toefl', label: '토플 iBT', max: 120 },
] as const

const STORAGE_KEY = 'spec-match:form:v2'

export function loadForm(): SpecForm {
  try {
    return { ...EMPTY_FORM, ...JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '{}') }
  } catch {
    return EMPTY_FORM
  }
}

export function saveForm(form: SpecForm) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(form))
}

export function validate(form: SpecForm): Record<string, string> {
  const errors: Record<string, string> = {}
  for (const field of SCORE_FIELDS) {
    const text = form[field.key].trim()
    if (text === '') continue
    const value = Number(text)
    if (!Number.isInteger(value) || value < 0 || value > field.max) {
      errors[field.key] = `0 부터 ${field.max} 사이의 정수만 입력할 수 있습니다.`
    }
  }
  return errors
}

const numberOrNull = (text: string) => (text.trim() === '' ? null : Number(text))

export function toRequest(form: SpecForm, targets: Record<string, string>): MatchRequest {
  return {
    toeic: numberOrNull(form.toeic),
    toeicSpeaking: numberOrNull(form.toeicSpeaking),
    teps: numberOrNull(form.teps),
    toefl: numberOrNull(form.toefl),
    opic: (form.opic || null) as OpicGrade | null,
    koreanHistoryGrade: numberOrNull(form.koreanHistoryGrade),
    degree: (form.degree || null) as Degree | null,
    certificateIds: form.certificateIds,
    targets,
  }
}

export function toUserSpec(form: SpecForm): UserSpec {
  const { targets: _targets, ...spec } = toRequest(form, {})
  return spec
}

const text = (value: number | string | null) => (value === null ? '' : String(value))

export function fromUserSpec(spec: UserSpec): SpecForm {
  return {
    toeic: text(spec.toeic),
    toeicSpeaking: text(spec.toeicSpeaking),
    teps: text(spec.teps),
    toefl: text(spec.toefl),
    opic: text(spec.opic),
    koreanHistoryGrade: text(spec.koreanHistoryGrade),
    degree: text(spec.degree),
    certificateIds: spec.certificateIds,
  }
}

export function isEmptySpec(spec: UserSpec): boolean {
  return Object.values(fromUserSpec(spec)).every((value) => value === '' || (Array.isArray(value) && value.length === 0))
}
