import http from 'k6/http'
import { check, sleep } from 'k6'
import { Trend, Rate } from 'k6/metrics'

const BASE = __ENV.BASE_URL || 'http://app:8080'
const RATE = Number(__ENV.RATE || 50)
const endToEnd = new Trend('match_end_to_end', true)
const completed = new Rate('match_completed')

export const options = {
  scenarios: {
    match: { executor: 'constant-arrival-rate', rate: RATE, timeUnit: '1s', duration: __ENV.DURATION || '30s', preAllocatedVUs: 50, maxVUs: 1000 },
  },
  summaryTrendStats: ['avg', 'med', 'p(95)', 'p(99)', 'max'],
}

const body = JSON.stringify({ toeic: 850, koreanHistoryGrade: 2, opic: 'IM2', certificateIds: (__ENV.CERTIFICATES || '').split(',').filter(Boolean).map(Number), targets: {} })
const params = { headers: { 'Content-Type': 'application/json' } }

export default function () {
  const startedAt = Date.now()
  const submitted = http.post(`${BASE}/api/v1/match-jobs`, body, params)
  if (!check(submitted, { '202 접수': (r) => r.status === 202 })) {
    completed.add(false)
    return
  }
  const jobId = submitted.json('data.jobId')
  for (let attempt = 0; attempt < 200; attempt++) {
    sleep(0.05)
    const job = http.get(`${BASE}/api/v1/match-jobs/${jobId}`, { tags: { name: 'poll' } })
    if (job.json('data.status') === 'DONE') {
      endToEnd.add(Date.now() - startedAt)
      completed.add(true)
      return
    }
  }
  completed.add(false)
}
