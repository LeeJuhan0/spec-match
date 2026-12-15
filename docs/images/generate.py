"""README 그림 생성. python3 docs/images/generate.py 로 SVG 를 다시 만든다."""
import os

HERE = os.path.dirname(os.path.abspath(__file__))
FONT = "-apple-system, 'Pretendard Variable', 'Noto Sans KR', sans-serif"
INK, MUTED, LINE, BLUE, ORANGE = "#1a1c20", "#868b94", "#dcdee3", "#3b6fe0", "#ff6600"
COLORS = {"orange": "#ff6600", "green": "#079171", "blue": "#3b6fe0", "red": "#e5484d", "purple": "#7c5cff", "dark": "#2a3038", "teal": "#0e9aa7", "pink": "#e0457b", "yellow": "#d99a00"}


class Canvas:
    def __init__(self, width, height):
        self.width, self.height, self.items = width, height, []

    def add(self, text):
        self.items.append(text)

    def box(self, x, y, w, h, label="", stroke=INK, dash=False, fill="none", label_color=None, radius=14):
        style = ' stroke-dasharray="6 5"' if dash else ""
        self.add(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{radius}" fill="{fill}" stroke="{stroke}" stroke-width="1.5"{style}/>')
        if label:
            width = len(label) * 8 + 16
            self.add(f'<rect x="{x + 16}" y="{y - 9}" width="{width}" height="18" fill="#fff"/>')
            self.add(f'<text x="{x + 24}" y="{y + 4}" font-size="12" font-weight="700" fill="{label_color or stroke}">{label}</text>')

    def node(self, x, y, color, mark, title, caption=""):
        self.add(f'<rect x="{x - 22}" y="{y - 22}" width="44" height="44" rx="11" fill="{COLORS[color]}"/>')
        self.add(f'<text x="{x}" y="{y + 5}" font-size="13" font-weight="700" fill="#fff" text-anchor="middle">{mark}</text>')
        self.add(f'<text x="{x}" y="{y + 42}" font-size="13" font-weight="700" fill="{INK}" text-anchor="middle">{title}</text>')
        if caption:
            self.add(f'<text x="{x}" y="{y + 59}" font-size="11" fill="{MUTED}" text-anchor="middle">{caption}</text>')

    def arrow(self, points, label="", dash=False, color=BLUE, label_at=None):
        path = " ".join(f"{x},{y}" for x, y in points)
        style = ' stroke-dasharray="5 4"' if dash else ""
        marker = "arrow-gray" if color != BLUE else "arrow"
        self.add(f'<polyline points="{path}" fill="none" stroke="{color}" stroke-width="1.6"{style} marker-end="url(#{marker})"/>')
        if label:
            x, y = label_at or ((points[0][0] + points[1][0]) / 2, points[0][1] - 7)
            self.add(f'<text x="{x}" y="{y}" font-size="11" fill="{MUTED}" text-anchor="middle">{label}</text>')

    def text(self, x, y, value, size=12, weight=400, color=INK, anchor="start"):
        self.add(f'<text x="{x}" y="{y}" font-size="{size}" font-weight="{weight}" fill="{color}" text-anchor="{anchor}">{value}</text>')

    def save(self, name):
        defs = (
            '<defs>'
            f'<marker id="arrow" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto"><path d="M0 0L10 5L0 10z" fill="{BLUE}"/></marker>'
            f'<marker id="arrow-gray" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto"><path d="M0 0L10 5L0 10z" fill="{MUTED}"/></marker>'
            '</defs>'
        )
        body = "\n".join(self.items)
        svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {self.width} {self.height}" font-family="{FONT}">\n{defs}\n<rect width="{self.width}" height="{self.height}" fill="#fff"/>\n{body}\n</svg>\n'
        with open(os.path.join(HERE, name), "w", encoding="utf-8") as file:
            file.write(svg)


def architecture():
    c = Canvas(1180, 560)
    c.node(70, 230, "dark", "WEB", "사용자 브라우저", "React 화면")
    c.node(70, 440, "dark", "GH", "GitHub Actions", "테스트, 배포")
    c.box(170, 40, 990, 490, "AWS 서울 리전")
    c.box(260, 90, 520, 400, "EC2 t3.micro 1대 (docker compose)", stroke=ORANGE, dash=True)
    c.node(360, 230, "green", "API", "Spring Boot", "화면 제공, 매칭 API")
    c.text(360, 303, "수집 스케줄러, 파싱 워커", 11, color=MUTED, anchor="middle")
    c.node(560, 150, "blue", "PG", "PostgreSQL", "공고, 기준, 자격증 마스터")
    c.node(560, 310, "orange", "MQ", "RabbitMQ", "파싱 큐, 실패 큐")
    c.node(700, 150, "red", "PRO", "Prometheus", "지표 수집")
    c.node(700, 310, "yellow", "GRA", "Grafana", "운영 대시보드")
    c.node(950, 130, "teal", "ALIO", "잡알리오", "공고 목록, 공고문 PDF")
    c.node(950, 270, "purple", "BR", "Amazon Bedrock", "Claude 로 정량 기준 추출")
    c.node(950, 410, "pink", "SSM", "SSM Parameter Store", "비밀값")
    c.arrow([(96, 230), (334, 230)], "HTTP")
    c.arrow([(386, 222), (460, 222), (460, 150), (534, 150)])
    c.arrow([(386, 238), (460, 238), (460, 310), (534, 310)])
    c.arrow([(586, 310), (674, 310)], dash=True, color=MUTED)
    c.arrow([(700, 176), (700, 284)], dash=True, color=MUTED)
    c.arrow([(360, 204), (360, 110), (860, 110), (860, 130), (924, 130)], "하루 3회 수집", label_at=(620, 103))
    c.arrow([(586, 322), (640, 322), (640, 400), (860, 400), (860, 270), (924, 270)], "공고문 글자", label_at=(750, 393))
    c.arrow([(924, 410), (800, 410), (800, 470), (360, 470), (360, 318)], "기동 시 조회", dash=True, color=MUTED, label_at=(580, 463))
    c.arrow([(96, 440), (300, 440)], "main 푸시 시 배포", dash=True, color=MUTED, label_at=(200, 432))
    c.save("architecture.svg")


def pipeline():
    c = Canvas(1180, 470)
    c.node(70, 120, "dark", "CRON", "수집 스케줄러", "9시, 14시, 19시")
    c.node(240, 120, "green", "SVC", "수집 서비스", "한 번에 10건까지")
    c.box(330, 50, 250, 150, "한 트랜잭션", stroke=ORANGE, dash=True)
    c.node(400, 120, "blue", "PG", "posting", "신규 공고 저장")
    c.node(510, 120, "blue", "PG", "posting_outbox", "파싱 요청 기록")
    c.node(690, 120, "orange", "MQ", "posting.parse", "공고 번호")
    c.node(860, 120, "green", "WRK", "파싱 워커", "재시도 3회")
    c.node(1040, 60, "teal", "ALIO", "잡알리오", "공고문 PDF")
    c.node(1040, 200, "purple", "BR", "Bedrock", "정량 기준 추출")
    c.node(860, 350, "blue", "PG", "저장 (한 트랜잭션)", "공고, 기준, 전형, 자격증 마스터, 추출 기록")
    c.node(690, 350, "red", "DLQ", "posting.parse.failed", "3회 실패한 메시지")
    c.node(510, 350, "dark", "CRON", "재전송 스케줄러", "1분마다")
    c.arrow([(96, 120), (214, 120)])
    c.arrow([(266, 120), (374, 120)])
    c.arrow([(426, 120), (484, 120)])
    c.arrow([(536, 120), (664, 120)], "커밋 뒤 발행", label_at=(600, 112))
    c.arrow([(716, 120), (834, 120)])
    c.arrow([(886, 112), (960, 112), (960, 60), (1014, 60)])
    c.arrow([(886, 128), (960, 128), (960, 200), (1014, 200)])
    c.arrow([(860, 190), (860, 324)])
    c.arrow([(834, 136), (690, 200), (690, 324)], "재시도 소진", dash=True, color=MUTED, label_at=(735, 250))
    c.arrow([(510, 190), (510, 324)], "남은 행 조회", dash=True, color=MUTED, label_at=(460, 262))
    c.arrow([(536, 350), (610, 350), (610, 150), (664, 136)], "재발행", dash=True, color=MUTED, label_at=(636, 250))
    c.save("pipeline.svg")


def match_sync():
    c = Canvas(1180, 240)
    c.node(90, 100, "dark", "WEB", "브라우저", "스펙 입력")
    c.node(400, 100, "green", "API", "매칭 API", "POST /api/v1/matches")
    c.node(720, 100, "blue", "PG", "PostgreSQL", "공고와 기준 조회 4회")
    c.node(1020, 100, "green", "DOM", "도메인 계산", "지원 자격, 충족률")
    c.arrow([(116, 92), (374, 92)], "요청")
    c.arrow([(374, 108), (116, 108)], "결과 응답", label_at=(245, 124))
    c.arrow([(426, 100), (694, 100)])
    c.arrow([(746, 100), (994, 100)])
    c.text(590, 210, "요청 하나가 계산을 끝내고 바로 응답한다. 초당 800건에서 p95 6.5ms.", 13, color=MUTED, anchor="middle")
    c.save("match-sync.svg")


def match_queue():
    c = Canvas(1180, 330)
    c.node(90, 100, "dark", "WEB", "브라우저", "스펙 입력")
    c.node(330, 100, "green", "API", "접수 API", "POST /api/v1/match-jobs")
    c.node(560, 100, "orange", "MQ", "match.job", "작업 번호와 입력값")
    c.node(790, 100, "green", "WRK", "매칭 워커", "소비자 4개")
    c.node(1020, 100, "blue", "PG", "match_job", "결과 저장")
    c.node(330, 250, "green", "API", "조회 API", "GET /api/v1/match-jobs/{id}")
    c.arrow([(116, 100), (304, 100)], "요청, 202 응답")
    c.arrow([(356, 100), (534, 100)])
    c.arrow([(586, 100), (764, 100)])
    c.arrow([(816, 100), (994, 100)])
    c.arrow([(90, 170), (90, 250), (304, 250)], "50ms 마다 조회", label_at=(190, 242))
    c.arrow([(356, 250), (1020, 250), (1020, 170)], "완료 여부", dash=True, color=MUTED, label_at=(690, 242))
    c.text(590, 315, "접수와 조회가 나뉘어 요청 수가 늘고 워커가 밀리면 대기한다. 초당 400건에서 완료까지 p95 15.3s.", 13, color=MUTED, anchor="middle")
    c.save("match-queue.svg")


TABLES = {
    "posting": ("공고", "orange", ["PK id", "notice_id UK", "organization", "organization_type", "title", "period", "regions", "job_fields", "registered_on", "pdf_url", "status", "verified", "collected_at", "parsed_at"]),
    "posting_stage": ("전형 단계", "orange", ["PK id", "FK posting_id", "name", "stage_order", "total_score", "selection", "carry_over"]),
    "criterion": ("정량 기준", "orange", ["PK id", "FK posting_id", "label", "group_name", "target", "stage", "category", "role", "test", "rule", "minimum", "full_score", "max_count", "points", "unit", "quote"]),
    "criterion_step": ("구간 점수표", "orange", ["FK criterion_id", "minimum", "points"]),
    "criterion_certificate": ("기준이 인정하는 자격증", "orange", ["FK criterion_id", "FK certificate_id"]),
    "certificate": ("자격증 마스터", "green", ["PK id", "name", "normalized_name UK"]),
    "users": ("사용자", "purple", ["PK id", "google_subject UK", "display_name", "created_at"]),
    "user_spec": ("사용자 스펙", "purple", ["PK FK user_id", "toeic", "toeic_speaking", "teps", "toefl", "opic", "korean_history_grade", "degree", "updated_at"]),
    "user_certificate": ("사용자 보유 자격증", "purple", ["FK user_id", "FK certificate_id"]),
    "posting_outbox": ("파싱 요청 아웃박스", "blue", ["PK id", "notice_id UK", "created_at"]),
    "extraction_log": ("AI 추출 기록", "blue", ["PK id", "FK posting_id", "model", "notice_text", "output_json", "input_tokens", "output_tokens", "elapsed_millis", "faithfulness", "evaluated_at", "created_at"]),
    "match_job": ("큐 매칭 작업", "blue", ["PK id", "status", "result_json", "created_at", "completed_at"]),
    "inquiry": ("문의", "blue", ["PK id", "content", "contact", "created_at"]),
}
PLACES = {
    "posting": (40, 110), "posting_stage": (40, 472), "posting_outbox": (40, 694),
    "criterion": (320, 110), "extraction_log": (320, 512),
    "criterion_step": (600, 110), "criterion_certificate": (600, 252), "certificate": (600, 374), "match_job": (600, 516),
    "user_certificate": (880, 374), "users": (880, 110), "user_spec": (1160, 110), "inquiry": (1160, 374),
}
LINKS = [("posting_stage", "posting"), ("criterion", "posting"), ("extraction_log", "posting"), ("criterion_step", "criterion"), ("criterion_certificate", "criterion"), ("criterion_certificate", "certificate"), ("user_certificate", "certificate"), ("user_certificate", "users"), ("user_spec", "users")]
WIDTH, ROW = 240, 20


def erd():
    c = Canvas(1440, 840)
    c.text(40, 50, "스펙매치 ERD", 24, 700)
    c.text(230, 50, "PostgreSQL 테이블 13개, Flyway 마이그레이션 기준", 13, color=MUTED)
    for title, color, x in [("공고와 기준", "orange", 40), ("자격증 마스터", "green", 600), ("사용자", "purple", 880)]:
        c.text(x, 88, title, 14, 700, COLORS[color])
    c.text(880, 520, "파란 선의 표는 운영 테이블이다. posting_outbox, extraction_log, match_job, inquiry", 11, color=MUTED)

    def height(name):
        return 44 + len(TABLES[name][2]) * ROW + 8

    for child, parent in LINKS:
        cx, cy = PLACES[child]
        px, py = PLACES[parent]
        if cx == px:
            c.arrow([(cx + 20, cy), (px + 20, py + height(parent))], color=MUTED)
            continue
        if cx > px:
            c.arrow([(cx, cy + 22), (px + WIDTH, py + 22)], color=MUTED)
            continue
        c.arrow([(cx + WIDTH, cy + 22), (px, py + 22)], color=MUTED)

    for name, (title, color, columns) in TABLES.items():
        x, y = PLACES[name]
        c.add(f'<rect x="{x}" y="{y}" width="{WIDTH}" height="{height(name)}" rx="8" fill="#fff" stroke="{LINE}" stroke-width="1.2"/>')
        c.add(f'<rect x="{x}" y="{y}" width="{WIDTH}" height="4" rx="2" fill="{COLORS[color]}"/>')
        c.text(x + 12, y + 22, title, 13, 700)
        c.text(x + 12, y + 37, name, 10, color=MUTED)
        for index, column in enumerate(columns):
            parts = column.split(" ")
            keys = [part for part in parts if part in ("PK", "FK", "UK")]
            label = next(part for part in parts if part not in ("PK", "FK", "UK"))
            row_y = y + 58 + index * ROW
            c.text(x + 12, row_y, " ".join(keys), 9, 700, COLORS["red"] if "PK" in keys else COLORS["teal"])
            c.text(x + 62, row_y, label, 11)
    c.save("erd.svg")


def query_tuning():
    c = Canvas(1180, 520)
    columns = [
        (40, "튜닝 전", "요청마다 연관 데이터를 한 건씩 조회", COLORS["red"], [
            ("posting", "1", "where status = ? and verified = ?"),
            ("criterion", "공고 수만큼", "where posting_id = ?"),
            ("criterion_step", "기준 수만큼", "where criterion_id = ?"),
            ("criterion_certificate", "기준 수만큼", "where criterion_id = ?"),
            ("certificate", "1", "전체 조회"),
        ], "공고 11건에 요청당 쿼리 30개"),
        (420, "1차: 배치 조회", "hibernate.default_batch_fetch_size = 200", COLORS["yellow"], [
            ("posting", "1", "where status = ? and verified = ?"),
            ("criterion", "1", "where posting_id = any (?)"),
            ("criterion_step", "기준 200개당 1", "where criterion_id = any (?)"),
            ("criterion_certificate", "기준 200개당 1", "where criterion_id = any (?)"),
            ("certificate", "1", "전체 조회"),
        ], "공고 11건에 4개, 116건에 14개"),
        (800, "2차: 메모리 보관", "PostingCatalog 가 60초마다 한 번 읽음", COLORS["green"], [
            ("posting", "60초에 1", "요청은 메모리의 공고를 읽음"),
            ("criterion", "60초에 1", "파싱과 가져오기 때 비움"),
            ("criterion_step", "60초에 몇 번", ""),
            ("criterion_certificate", "60초에 몇 번", ""),
            ("certificate", "60초에 1", ""),
        ], "공고 116건에 요청당 쿼리 0개"),
    ]
    for x, title, caption, color, rows, footer in columns:
        c.add(f'<rect x="{x}" y="40" width="340" height="440" rx="14" fill="#fff" stroke="{LINE}" stroke-width="1.5"/>')
        c.add(f'<rect x="{x}" y="40" width="340" height="6" rx="3" fill="{color}"/>')
        c.text(x + 20, 80, title, 18, 700)
        c.text(x + 20, 102, caption, 12, color=MUTED)
        for index, (table, count, clause) in enumerate(rows):
            y = 132 + index * 60
            c.add(f'<rect x="{x + 20}" y="{y}" width="300" height="48" rx="8" fill="#f3f4f5"/>')
            c.text(x + 32, y + 20, table, 13, 700)
            c.text(x + 308, y + 20, count, 12, 700, color, "end")
            c.text(x + 32, y + 38, clause, 11, color=MUTED)
        c.text(x + 170, 458, footer, 13, 700, color, "middle")
    c.arrow([(384, 260), (416, 260)])
    c.arrow([(764, 260), (796, 260)])
    c.save("query-tuning.svg")


if __name__ == "__main__":
    query_tuning()
    architecture()
    pipeline()
    match_sync()
    match_queue()
    erd()
