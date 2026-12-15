"""잡알리오의 지난 공고를 모아 기관별 최신 한 건의 공고문 글자를 내려받는다.

사용법: python3 tools/backlog/collect.py <시작일 2026.01.01> <종료일 2026.12.16> <최대 기관 수>
결과: tools/backlog/work/notices.json, tools/backlog/work/texts/<공고 번호>.txt
"""
import html
import json
import os
import re
import subprocess
import sys
import tempfile
import time
import urllib.parse
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
WORK = os.path.join(HERE, "work")
LIST_URL = "https://job.alio.go.kr/recruit.do"
VIEW_URL = "https://job.alio.go.kr/recruitview.do?idx="
ROW = re.compile(r"<tr[^>]*>((?:(?!</tr>).)*?recruitview\.do\?idx=(\d+)(?:(?!</tr>).)*?)</tr>", re.S)
EXCLUDE = re.compile(r"의사|전공의|간호|약사|약무|요양|의료직|보건직|선수|병원|교수|연구원|인턴|계약직|기간제|대체|육아휴직|공무직|무기계약|청소|미화|경비|조리|운전")
PRIORITY = re.compile(r"한국전력|한전|수력원자력|발전|가스공사|석유공사|지역난방|도로공사|철도|수자원|토지주택|공항|항만|은행|금융|보증|예금|투자|무역보험|자산관리|주택금융|서민금융|예탁|거래소|마사회|관광공사|조폐|방송광고|건강보험|국민연금|근로복지|산업인력|농어촌|전기안전|가스안전|환경공단|국토정보|인천국제|부동산원|주택도시|에너지공단|전력거래|원자력|KDN|KPS|한국남부|한국남동|한국중부|한국서부|한국동서")


def fetch(url):
    request = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(request, timeout=60) as response:
        return response.read()


def clean(fragment):
    return re.sub(r"\s+", " ", html.unescape(re.sub(r"<[^>]+>", " ", fragment))).strip()


def list_page(start, end, org_type, career, page):
    query = urllib.parse.urlencode([("org_type", org_type), ("work_type", "R1010"), ("career", career), ("pageSet", "50"), ("pageNo", str(page)), ("ing", "2"), ("ing", "3"), ("s_date", start), ("e_date", end), ("order", "REG_DATE"), ("sort", "DESC")])
    page_html = fetch(f"{LIST_URL}?{query}").decode("utf-8", "ignore")
    rows = []
    for body, idx in ROW.findall(page_html):
        cells = [clean(cell) for cell in re.findall(r"<td[^>]*>(.*?)</td>", body, re.S)]
        dates = [cell for cell in cells if re.fullmatch(r"20\d\d\.\d\d\.\d\d", cell)]
        title = clean(re.search(r'idx=%s"[^>]*>(.*?)</a>' % idx, body, re.S).group(1))
        organization = cells[3] if len(cells) > 3 else ""
        rows.append({"noticeId": idx, "organization": organization, "title": title, "registeredOn": dates[0] if dates else "", "organizationType": org_type})
    return rows


def detail(notice_id):
    page_html = fetch(VIEW_URL + notice_id).decode("utf-8", "ignore")
    fields = {clean(name): clean(value) for name, value in re.findall(r"<th[^>]*>(.*?)</th>\s*<td[^>]*>(.*?)</td>", page_html, re.S)}
    notice = re.search(r"<th>공고문</th>.*?fileNo=(\d+)\"[^>]*>(.*?)</a>", page_html, re.S)
    if notice is None or not clean(notice.group(2)).lower().endswith(".pdf"):
        return None
    return {
        "period": fields.get("채용기간", ""),
        "regions": fields.get("근무지", ""),
        "jobFields": fields.get("표준직무(NCS)", ""),
        "headcount": fields.get("채용인원", ""),
        "pdfUrl": "https://www.alio.go.kr/download/download.json?fileNo=" + notice.group(1),
    }


def pdf_text(data):
    with tempfile.NamedTemporaryFile(suffix=".pdf") as file:
        file.write(data)
        file.flush()
        result = subprocess.run(["pdftotext", "-layout", file.name, "-"], capture_output=True)
    return result.stdout.decode("utf-8", "ignore").replace("\x00", "")


def main():
    start, end, limit = sys.argv[1], sys.argv[2], int(sys.argv[3])
    os.makedirs(os.path.join(WORK, "texts"), exist_ok=True)
    latest = {}
    for org_type in ["A2001", "A2002", "A2003", "A2004", "A2005"]:
        for career in ["R2010", "R2030"]:
            for page in range(1, 9):
                rows = list_page(start, end, org_type, career, page)
                for row in rows:
                    if EXCLUDE.search(row["title"]) or EXCLUDE.search(row["organization"]):
                        continue
                    current = latest.get(row["organization"])
                    if current is None or int(row["noticeId"]) > int(current["noticeId"]):
                        latest[row["organization"]] = row
                if len(rows) < 50:
                    break
                time.sleep(0.3)
    ordered = sorted(latest.values(), key=lambda row: (0 if PRIORITY.search(row["organization"]) else 1, -int(row["noticeId"])))
    print("기관", len(ordered), "우선 대상", sum(1 for row in ordered if PRIORITY.search(row["organization"])))
    done = []
    for row in ordered:
        if len(done) >= limit:
            break
        try:
            info = detail(row["noticeId"])
            if info is None:
                continue
            text = pdf_text(fetch(info["pdfUrl"]))
        except Exception as error:
            print("건너뜀", row["noticeId"], repr(error)[:80])
            continue
        if len(text.strip()) < 1500:
            continue
        with open(os.path.join(WORK, "texts", row["noticeId"] + ".txt"), "w", encoding="utf-8") as file:
            file.write(text)
        done.append({**row, **info, "characters": len(text)})
        time.sleep(0.3)
    with open(os.path.join(WORK, "notices.json"), "w", encoding="utf-8") as file:
        json.dump(done, file, ensure_ascii=False, indent=1)
    print("공고문 확보", len(done), "글자 합계", sum(row["characters"] for row in done))


if __name__ == "__main__":
    main()
