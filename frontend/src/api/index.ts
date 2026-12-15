import { ApiError, type Certificate, type MatchCondition, type MatchPage, type MatchRequest, type User, type UserSpec } from './types'

function csrfToken(): string {
  const cookie = document.cookie.split('; ').find((entry) => entry.startsWith('XSRF-TOKEN='))
  return cookie ? decodeURIComponent(cookie.split('=')[1]) : ''
}

async function call<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(path, { ...init, headers: { 'Content-Type': 'application/json', 'X-XSRF-TOKEN': csrfToken() } })
  const body = await response.json()
  if (!response.ok) {
    throw new ApiError(body.error.message, body.error.code, body.error.details ?? [])
  }
  return body.data
}

export async function matchPostings(request: MatchRequest, condition: MatchCondition): Promise<MatchPage> {
  const query = new URLSearchParams({ page: String(condition.page), eligibility: condition.eligibility, financial: String(condition.financial), region: condition.region, jobField: condition.jobField, sort: condition.sort })
  return call<MatchPage>(`/api/v1/matches?${query}`, { method: 'POST', body: JSON.stringify(request) })
}

export async function submitInquiry(content: string, contact: string): Promise<void> {
  await call('/api/v1/inquiries', { method: 'POST', body: JSON.stringify({ content, contact }) })
}

export async function getCertificates(): Promise<Certificate[]> {
  const data = await call<{ items: Certificate[] }>('/api/v1/certificates')
  return data.items
}

export async function getLoginOptions(): Promise<{ google: boolean }> {
  return call<{ google: boolean }>('/api/v1/login-options')
}

export async function getMe(): Promise<User | null> {
  const response = await fetch('/api/v1/users/me')
  if (response.status === 401) return null
  return (await response.json()).data
}

export async function saveSpec(spec: UserSpec): Promise<User> {
  return call<User>('/api/v1/users/me/spec', { method: 'PUT', body: JSON.stringify(spec) })
}

export async function logout(): Promise<void> {
  await fetch('/logout', { method: 'POST', headers: { 'X-XSRF-TOKEN': csrfToken() } })
}
