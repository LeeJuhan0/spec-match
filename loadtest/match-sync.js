import http from 'k6/http'
import { check } from 'k6'

const BASE = __ENV.BASE_URL || 'http://app:8080'
const RATE = Number(__ENV.RATE || 50)

export const options = {
  scenarios: {
    match: { executor: 'constant-arrival-rate', rate: RATE, timeUnit: '1s', duration: __ENV.DURATION || '30s', preAllocatedVUs: 50, maxVUs: 400 },
  },
  summaryTrendStats: ['avg', 'med', 'p(95)', 'p(99)', 'max'],
}

const body = JSON.stringify({ toeic: 850, koreanHistoryGrade: 2, opic: 'IM2', certificateIds: (__ENV.CERTIFICATES || '').split(',').filter(Boolean).map(Number), targets: {} })
const params = { headers: { 'Content-Type': 'application/json' } }

export default function () {
  const response = http.post(`${BASE}/api/v1/matches`, body, params)
  check(response, { '200 응답': (r) => r.status === 200 })
}
