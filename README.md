<div align="center">

# 스펙매치_AI활용실습과제

공기업 채용 공고의 정량 기준과 내 스펙을 맞춰 보는 웹 서비스

</div>

<br>

## 💡 기획 의도

공기업 공고문은 기관마다 어학 환산표, 자격증 가점, 전형별 배점이 달라서 지원할 때마다 수십 쪽의 PDF 를 다시 읽어야 합니다.

스펙매치는 공고문을 AI 로 한 번 읽어 두고, 스펙을 입력하면 공고마다 지원 자격과 정량 충족률을 바로 보여 줍니다.

<br>

## 📱 서비스 소개

<p align="center">
  <img src="docs/images/app-match.jpg" width="100%" alt="토익, 오픽, 한국사, 자격증을 넣으면 공고의 전형별 점수와 충족률이 나오는 화면">
</p>

| 기능 | 내용 |
|---|---|
| 스펙 입력 | 토익, 토익스피킹, 텝스, 토플, 오픽, 한국사, 학위, 자격증. 비워 두면 미응시로 계산 |
| 자격증 선택 | 공고에서 파싱한 자격증 마스터 목록에서 골라 추가 |
| 지원 자격 | 여러 시험 중 하나만 충족하면 되는 조건을 묶어서 판정 |
| 정량 충족률 | 전형의 배점대로 받은 점수 합을 만점 합으로 나눈 값 |
| 전형 정보 | 전형별 만점, 선발 방식, 다음 전형에 점수가 반영되는지 |
| 준비 항목 | 점수를 더 받을 수 있는 항목과 인정 자격증 예시 |
| 근거 | 항목마다 공고문 원문 문장과 공고문 PDF 링크 |
| 찾기 | 지원 자격, 금융 공기업, 지역, 직무로 거르고 충족률, 최근 등록, 기관 이름으로 정렬. 20건씩 페이지 이동 |
| 로그인 | 구글 계정으로 로그인하면 스펙을 저장. 로그인하지 않아도 모든 기능 사용 |
| 문의 | 없는 공고나 틀린 점수를 문의로 남기면 DB 에 저장 |

<br>

## 🌐 시스템 구성

<p align="center">
  <img src="docs/images/architecture.svg" width="100%" alt="EC2 한 대에 Spring Boot, PostgreSQL, RabbitMQ, Prometheus, Grafana 를 올린 구성도">
</p>

- 운영 주소는 https://specmatch.kro.kr 입니다.
- 서버, DB, 큐, 모니터링을 EC2 한 대에 Docker Compose 로 올립니다.
- 공고는 잡알리오에서 하루 3회 수집하고, 그날 등록된 공고만 한 번에 10건까지 Bedrock 으로 파싱합니다.
- 지난 1년 치 공고 114건은 Bedrock 을 쓰지 않고 `tools/backlog` 의 규칙과 검증 스크립트로 추출해 가져왔습니다.
- 같은 기관의 공고는 가장 최근 것 하나만 화면에 보여 줍니다.

<br>

## 🔧 주요 기능과 구조

### 1. 수집과 파싱

<p align="center">
  <img src="docs/images/pipeline.svg" width="100%" alt="공고 저장과 아웃박스 기록을 한 트랜잭션으로 묶고 커밋 뒤 큐로 발행하는 흐름">
</p>

| 문제 | 해결 | 결과 |
|---|---|---|
| 공고를 저장한 뒤 큐 발행에 실패하면 파싱되지 않은 공고가 남음 | 공고와 파싱 요청을 한 트랜잭션에 저장하고 커밋 뒤에 발행하는 아웃박스 | 발행 10건을 모두 실패시켜도 10건이 남아 재전송으로 전달됨 |
| 커밋 직후 서버가 내려가면 발행이 누락됨 | 10초 넘게 남은 아웃박스 행을 1분마다 재발행 | 중복 발행은 수신 쪽이 이미 파싱한 공고를 건너뛰어 흡수 |
| Bedrock 과 PDF 내려받기는 느리고 실패할 수 있음 | 큐로 분리하고 3회 재시도 뒤 실패 큐로 이동 | 스캔본 PDF 1건이 실패 큐에 격리되고 나머지 16건은 파싱됨 |
| 파싱 결과가 일부만 저장되면 화면에 틀린 공고가 보임 | 공고, 전형, 기준, 자격증 마스터, 추출 기록을 한 트랜잭션으로 저장 | 실패하면 전부 되돌아가고 공고는 대기 상태로 남음 |
| AI 가 뽑은 수치가 틀릴 수 있음 | 파싱한 공고는 미검증으로 저장하고 원문 대조 뒤 공개 | 검증 전 공고는 목록과 매칭에 나오지 않음 |

전파 정책은 다음과 같습니다.

| 메서드 | 전파 | 이유 |
|---|---|---|
| `PostingCollectService.collect` | `REQUIRED` | 공고 저장과 아웃박스 기록을 함께 커밋 |
| `PostingRelayService.relay` | `REQUIRES_NEW` | 커밋 뒤 이벤트에서 불리므로 새 트랜잭션에서 아웃박스 행 삭제 |
| `PostingParseService.parse` | `REQUIRED` | 파싱 결과 전체를 한 번에 커밋 |

### 2. 매칭

<p align="center">
  <img src="docs/images/match-sync.svg" width="100%" alt="큐 없이 요청 안에서 계산하고 응답하는 매칭">
</p>

<p align="center">
  <img src="docs/images/match-queue.svg" width="100%" alt="큐에 접수하고 워커가 계산한 결과를 조회하는 매칭">
</p>

| 초당 요청 | 큐 없음 p95 | 큐 있음 완료까지 p95 | 큐 있음 상태 |
|---|---|---|---|
| 200 | 3.7ms | 54ms | 정상 |
| 400 | 7.3ms | 15.3s | 워커가 밀려 대기 |
| 800 | 6.5ms | 9.2s | 요청의 76% 를 보내지 못함 |

- 매칭은 수 밀리초에 끝나는 조회라서 큐를 거치면 조회 간격만큼 느려지고 요청 수가 늘어납니다.
- 그래서 화면은 큐 없는 매칭을 쓰고, 큐는 느리고 실패할 수 있는 파싱에만 둡니다.

### 3. 추출 형식

| 문제 | 해결 | 결과 |
|---|---|---|
| 기관마다 어학 시험과 등급 표기가 다름 | 오픽, 한국사, 학위를 순서 있는 숫자로 통일 | 모든 기준을 같은 비교식으로 계산 |
| 여러 시험 중 하나만 충족하면 되는 조건 | 같은 묶음 이름으로 추출하고 가장 유리한 항목을 선택 | 토익이 없어도 오픽으로 지원 자격 충족 |
| 자격증을 여러 개 인정하는 가점 | 한 개당 점수와 인정 개수 상한을 추출 | 상한까지만 합산 |
| 전형마다 배점과 반영 방식이 다름 | 전형 단계의 만점, 선발 방식, 다음 전형 반영 여부를 추출 | 서류 점수가 필기에 반영되지 않는 공고를 구분해 표시 |
| 자격증 이름을 직접 입력하면 표기가 달라 맞지 않음 | 공고에서 나온 이름으로 마스터 테이블을 쌓고 목록에서 선택 | 공고 118건에서 자격증 1,008종 |

<br>

## 📈 부하 테스트와 쿼리 튜닝

k6 로 20초 동안 일정한 도착률을 주고, Grafana 의 느린 쿼리 표와 `pg_stat_statements` 로 원인을 찾았습니다. AI 호출은 비용 때문에 부하 대상에서 뺐습니다.

<p align="center">
  <img src="docs/images/query-tuning.svg" width="100%" alt="튜닝 전, 배치 조회, 메모리 보관 단계의 테이블별 쿼리 수">
</p>

### 1차. 한 건씩 조회하던 연관 데이터를 묶어서 조회

| 문제 | 해결 | 결과 |
|---|---|---|
| 매칭 한 번에 쿼리 30개. 기준별 자격증 조회 17번, 공고별 기준 조회 11번 | Hibernate 배치 조회 크기 200 | 쿼리 4개 |

```sql
-- 튜닝 전: 기준 한 건마다 한 번씩 실행
select ci.criterion_id, ci.certificate_id from criterion_certificate ci where ci.criterion_id = $1
select c.* from criterion c where c.posting_id = $1 order by c.id

-- 튜닝 후: 식별자 배열로 한 번에 조회
select ci.criterion_id, ci.certificate_id from criterion_certificate ci where ci.criterion_id = any ($1)
select c.* from criterion c where c.posting_id = any ($1) order by c.id
```

```yaml
# application.yaml 에 추가한 설정
spring.jpa.properties.hibernate.default_batch_fetch_size: 200
```

| 초당 요청 | 튜닝 전 p95 | 튜닝 후 p95 | 튜닝 전 실패율 | 튜닝 후 실패율 |
|---|---|---|---|---|
| 400 | 11.5ms | 7.3ms | 0% | 0% |
| 600 | 89.4ms | 3.7ms | 0% | 0% |
| 800 | 11.3s | 6.5ms | 31.3% | 0% |

공고 11건, 자격증 184종일 때의 측정입니다.

### 2차. 요청마다 읽던 공고 전체를 메모리에 보관

| 문제 | 해결 | 결과 |
|---|---|---|
| 공고가 116건으로 늘자 요청마다 기준 1,287건과 자격증 1,122종을 읽어 초당 200건에서 실패율 65% | 공개된 공고 전체를 `PostingCatalog` 가 메모리에 두고 60초마다 다시 읽음 | 요청당 쿼리 14개에서 0개 |
| 메모리의 공고가 실제와 달라질 수 있음 | 파싱과 가져오기가 끝나면 보관한 내용을 비움 | 새 공고는 다음 요청부터, 공개 처리는 60초 안에 반영 |

```java
// MatchQueryService 의 변경: 리포지토리 두 개를 직접 읽던 것을 보관소 하나로 교체
- List<CertificateEntity> certificates = certificateRepository.findAll();
- new Postings(postingRepository.findAllPublished()).latestPerOrganization()
+ PublishedCatalog catalog = postingCatalog.get();
```

```
변경 전  MatchQueryService -> PostingRepository, CertificateRepository -> PostgreSQL (요청마다)
변경 후  MatchQueryService -> PostingCatalog -> PostingRepository, CertificateRepository -> PostgreSQL (60초마다)
         PostingParseService, PostingImportService -> PostingCatalog.evict
```

| 초당 요청 | 보관 전 p95 | 보관 후 p95 | 보관 전 실패율 | 보관 후 실패율 |
|---|---|---|---|---|
| 200 | 7.58s | 8.9ms | 64.7% | 0% |
| 400 | 21.1s | 11.9ms | 22.4% | 0% |
| 800 | 측정하지 않음 | 225.8ms | 측정하지 않음 | 0% |

공고 116건, 자격증 1,122종일 때의 측정입니다. 측정 조건과 원본 수치는 [`loadtest/results.md`](loadtest/results.md) 에 있습니다.

<br>

## 🚢 운영

<p align="center">
  <img src="docs/images/grafana-prod.jpg" width="100%" alt="운영 서버의 Grafana 대시보드. p95 가 긴 순서의 API 표와 평균 실행 시간이 긴 순서의 쿼리 표">
</p>

<p align="center"><sub>운영 서버(t3.micro)의 대시보드입니다. 왼쪽 표는 p95 가 긴 순서의 API, 오른쪽 표는 평균 실행 시간이 긴 순서의 쿼리입니다. 자격증 1,122종을 통째로 내려주는 자격증 조회가 가장 느립니다.</sub></p>

<p align="center">
  <img src="docs/images/grafana.jpg" width="100%" alt="로컬 부하 테스트 중의 요청 수, p95 응답 시간, 큐 길이, DB 커넥션 대기">
</p>

<p align="center"><sub>로컬 부하 테스트 중의 화면입니다. 과부하 구간에서 DB 커넥션을 기다리는 요청이 190개까지 쌓였습니다.</sub></p>

| 패널 | 보는 것 | 데이터 |
|---|---|---|
| p95 응답 시간, API 별 p95 | 어느 API 가 느려졌는지 | Prometheus, `http_server_requests_seconds_bucket` |
| 5xx 오류율, API 별 요청 수와 상태 | 오류가 어디서 나는지 | Prometheus, `http_server_requests_seconds_count` |
| 큐 길이, 실패 큐에 쌓인 메시지 | 파싱이 밀리거나 실패했는지 | RabbitMQ, `rabbitmq_queue_messages_ready` |
| DB 커넥션 | 커넥션을 기다리는 요청이 있는지 | Prometheus, `hikaricp_connections_pending` |
| 느린 API 순 | p95 가 긴 순서로 정렬한 API 와 요청 수 | Prometheus, `http_server_requests_seconds_bucket` |
| 느린 쿼리 상위 10개, 가장 많이 실행된 쿼리 | 어떤 쿼리가 느리고 몇 번 나갔는지 | PostgreSQL, `pg_stat_statements` |
| AI 추출 기록 | 모델, 토큰, 지연, 평가 점수 | PostgreSQL, `extraction_log` |

- 대시보드는 `monitoring/grafana/dashboards/spec-match.json` 으로 관리하고 Grafana 가 기동할 때 읽습니다.
- 지표 엔드포인트는 관리 포트 8081 에만 열고 밖으로 내보내지 않습니다.
- 비밀값은 코드에 두지 않습니다. 로컬은 깃에 올리지 않는 `.env` 를 쓰고, 배포에서는 SSM Parameter Store 와 EC2 의 IAM 역할을 씁니다.

<br>

## 🗂 ERD

<p align="center">
  <img src="docs/images/erd.svg" width="100%" alt="공고, 전형 단계, 정량 기준, 자격증 마스터, 사용자, 운영 테이블 13개의 관계">
</p>

<br>

## 🧱 코드 구조

```
src/main/java/com/specmatch
├── core/        설정, 예외, 응답 봉투, traceId, 큐 선언
├── posting/     공고 수집, 파싱, 가져오기, 조회, 자격증 마스터
├── match/       스펙과 공고의 매칭, 거르기와 정렬, 페이지
├── user/        구글 로그인, 스펙 저장
└── inquiry/     문의
```

```
posting/
├── controller/   PostingQueryController · CertificateQueryController
├── scheduler/    PostingCollectScheduler · PostingOutboxScheduler
├── messaging/    PostingParseListener · PostingParsePublisher · PostingOutboxRelay
├── service/      PostingCollectService · PostingRelayService · PostingParseService · PostingQueryService
├── client/       AlioClient · NoticePdfReader · CriteriaExtractClient
├── domain/       PostingEntity · CriterionEntity · CertificateEntity · Certificates · Postings …
└── repository/   PostingRepository · PostingIntake · CertificateRepository …
```

- 의존은 `controller, messaging, scheduler → service → repository, client` 한 방향이고 ArchUnit 이 검사합니다.
- 계산과 규칙은 `domain` 에 둡니다. 서비스는 DB 에서 한 번 읽어 도메인 객체에 넘깁니다.
- 테스트는 규칙을 도메인 단위 테스트로, 흐름을 PostgreSQL 컨테이너를 쓰는 인수 테스트로 검증합니다.

<br>

## 🧰 기술 스택

| 구분 | 스택 |
|---|---|
| Language · Framework | ![Java](https://img.shields.io/badge/Java_21-ED8B00?style=flat-square&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot_4.1-6DB33F?style=flat-square&logo=springboot&logoColor=white) ![React](https://img.shields.io/badge/React_19-61DAFB?style=flat-square&logo=react&logoColor=black) |
| Data · Messaging | ![PostgreSQL](https://img.shields.io/badge/PostgreSQL_17-4169E1?style=flat-square&logo=postgresql&logoColor=white) ![JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=flat-square&logo=spring&logoColor=white) ![Flyway](https://img.shields.io/badge/Flyway-CC0200?style=flat-square&logo=flyway&logoColor=white) ![RabbitMQ](https://img.shields.io/badge/RabbitMQ_4-FF6600?style=flat-square&logo=rabbitmq&logoColor=white) |
| AI | ![Bedrock](https://img.shields.io/badge/Amazon_Bedrock-7C5CFF?style=flat-square) ![Claude](https://img.shields.io/badge/Claude_Sonnet_4.6-D97757?style=flat-square) |
| Infra · DevOps | ![Amazon EC2](https://img.shields.io/badge/Amazon_EC2-FF9900?style=flat-square&logo=amazonec2&logoColor=white) ![Docker](https://img.shields.io/badge/Docker_Compose-2496ED?style=flat-square&logo=docker&logoColor=white) ![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=flat-square&logo=githubactions&logoColor=white) ![Prometheus](https://img.shields.io/badge/Prometheus-E6522C?style=flat-square&logo=prometheus&logoColor=white) ![Grafana](https://img.shields.io/badge/Grafana-F46800?style=flat-square&logo=grafana&logoColor=white) |
| Test · Quality | ![JUnit](https://img.shields.io/badge/JUnit-25A162?style=flat-square&logo=junit5&logoColor=white) ![Testcontainers](https://img.shields.io/badge/Testcontainers-291A3F?style=flat-square) ![ArchUnit](https://img.shields.io/badge/ArchUnit-555555?style=flat-square) ![k6](https://img.shields.io/badge/k6-7D64FF?style=flat-square&logo=k6&logoColor=white) |

<br>

## 💻 로컬 실행

<details>
<summary>필요한 것, 설정, 명령, 브랜치 보기</summary>

<br>

| 대상 | 용도 |
|---|---|
| Docker | 앱, PostgreSQL, RabbitMQ, Prometheus, Grafana 실행 |
| JDK 21, Node 22 | 테스트와 화면 개발 |
| AWS 자격 증명 | 공고 파싱. 없으면 수집과 파싱만 동작하지 않음 |

```bash
cp .env.example .env
docker compose up -d --build     # 앱 http://localhost:8080, Grafana http://localhost:3000
./gradlew test                   # 전체 테스트 (Docker 필요)
loadtest/run.sh sync 400         # k6 부하 테스트, 큐 방식은 queue
python3 docs/images/generate.py  # README 그림 다시 만들기
```

| 브랜치 | 용도 |
|---|---|
| `dev` | 개발. 푸시하면 CI 가 포맷 검사와 테스트를 실행하고, 로컬에서 Docker Compose 로 확인 |
| `prod` | 운영. 푸시하면 테스트 뒤 EC2 에 배포 |

파싱한 공고는 원문과 대조한 뒤 공개합니다.

```bash
docker compose exec postgres psql -U specmatch -d specmatch \
  -c "update posting set verified = true where notice_id = '307149'"
```

</details>
