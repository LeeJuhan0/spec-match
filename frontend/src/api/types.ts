export type OpicGrade = 'NL' | 'NM' | 'NH' | 'IL' | 'IM1' | 'IM2' | 'IM3' | 'IH' | 'AL'
export type Degree = 'HIGH_SCHOOL' | 'ASSOCIATE' | 'BACHELOR' | 'MASTER' | 'DOCTOR'

export interface MatchRequest {
  toeic: number | null
  toeicSpeaking: number | null
  teps: number | null
  toefl: number | null
  opic: OpicGrade | null
  koreanHistoryGrade: number | null
  degree: Degree | null
  certificateIds: number[]
  targets: Record<string, string>
}

export type Category = 'LANGUAGE' | 'KOREAN_HISTORY' | 'ENGINEERING' | 'IT' | 'DATA' | 'FINANCE' | 'ACCOUNTING' | 'COMPUTER' | 'DEGREE' | 'ETC'

export interface Certificate {
  id: number
  name: string
}

export interface MatchItem {
  label: string
  test: string
  rule: 'MINIMUM' | 'LINEAR' | 'TABLE' | 'HOLDING'
  entered: boolean
  satisfied: boolean
  earned: number
  points: number
  minimum: number
  full: number
  maxCount: number
  certificates: string[]
  ownedCertificates: string[]
  quote: string
}

export interface MatchGroup {
  label: string
  stage: string
  category: Category
  role: 'REQUIREMENT' | 'BONUS' | 'SCORE'
  unit: 'POINT' | 'PERCENT'
  combine: 'BEST' | 'SUM'
  satisfied: boolean
  earned: number
  max: number
  items: MatchItem[]
}

export interface MatchStage {
  name: string
  totalScore: number
  selection: string
  carryOver: string
  earned: number
  max: number
}

export interface MatchResponse {
  noticeId: string
  organization: string
  title: string
  period: string
  noticeUrl: string
  pdfUrl: string
  organizationType: string
  financial: boolean
  regions: string[]
  jobFields: string[]
  registeredOn: string | null
  targets: string[]
  target: string
  eligible: boolean
  percent: number | null
  stages: MatchStage[]
  requirements: MatchGroup[]
  scores: MatchGroup[]
}

export interface ErrorDetail {
  field: string
  reason: string
}

export class ApiError extends Error {
  constructor(
    message: string,
    public code: string,
    public details: ErrorDetail[],
  ) {
    super(message)
  }
}

export interface UserSpec {
  toeic: number | null
  toeicSpeaking: number | null
  teps: number | null
  toefl: number | null
  opic: OpicGrade | null
  koreanHistoryGrade: number | null
  degree: Degree | null
  certificateIds: number[]
}

export interface User {
  displayName: string
  spec: UserSpec
}

export type Eligibility = 'ALL' | 'ELIGIBLE' | 'INELIGIBLE'
export type MatchSort = 'PERCENT' | 'LATEST' | 'NAME'

export interface MatchCondition {
  page: number
  eligibility: Eligibility
  financial: boolean
  region: string
  jobField: string
  sort: MatchSort
}

export interface MatchPage {
  matches: { items: MatchResponse[]; page: number; size: number; totalElements: number; totalPages: number }
  counts: { all: number; eligible: number; ineligible: number }
  regions: string[]
  jobFields: string[]
}
