"""추출 결과 JSON 이 형식에 맞는지 검사한다. 사용법: python3 tools/backlog/validate.py <파일>..."""
import json
import sys

ENUMS = {
    "category": {"LANGUAGE", "KOREAN_HISTORY", "ENGINEERING", "IT", "DATA", "FINANCE", "ACCOUNTING", "COMPUTER", "DEGREE", "ETC"},
    "role": {"REQUIREMENT", "BONUS", "SCORE"},
    "test": {"TOEIC", "TOEIC_SPEAKING", "TEPS", "TOEFL", "OPIC", "KOREAN_HISTORY", "DEGREE", "CERTIFICATE"},
    "rule": {"MINIMUM", "LINEAR", "TABLE", "HOLDING"},
    "unit": {"POINT", "PERCENT"},
    "combine": {"BEST", "SUM"},
}
TEXT_LIMITS = {"label": 200, "group": 200, "target": 100, "stage": 100}
RANGES = {"TOEIC": 990, "TOEIC_SPEAKING": 200, "TEPS": 600, "TOEFL": 120, "OPIC": 9, "KOREAN_HISTORY": 6, "DEGREE": 5}


def check(path):
    errors = []
    data = json.load(open(path, encoding="utf-8"))
    if set(data) != {"stages", "criteria"}:
        return ["최상위 키는 stages 와 criteria 여야 한다"]
    names = set()
    for index, stage in enumerate(data["stages"]):
        if set(stage) != {"name", "order", "totalScore", "selection", "carryOver"}:
            errors.append(f"stages[{index}] 필드가 다르다")
            continue
        if not isinstance(stage["order"], int) or not isinstance(stage["totalScore"], (int, float)):
            errors.append(f"stages[{index}] order 는 정수, totalScore 는 숫자")
        if len(stage["name"]) > 100:
            errors.append(f"stages[{index}] name 이 100자를 넘는다")
        names.add(stage["name"])
    required = {"label", "group", "target", "stage", "category", "role", "test", "rule", "minimum", "full", "steps", "names", "maxCount", "points", "unit", "combine", "groupMax", "quote"}
    for index, criterion in enumerate(data["criteria"]):
        where = f"criteria[{index}]"
        if set(criterion) != required:
            errors.append(f"{where} 필드가 다르다: {sorted(set(criterion) ^ required)}")
            continue
        for field, allowed in ENUMS.items():
            if criterion[field] not in allowed:
                errors.append(f"{where} {field} 값 {criterion[field]!r} 은 허용되지 않는다")
        for field, limit in TEXT_LIMITS.items():
            if not isinstance(criterion[field], str) or len(criterion[field]) > limit:
                errors.append(f"{where} {field} 는 {limit}자 이하 문자열")
        if not criterion["label"] or not criterion["group"] or not criterion["target"]:
            errors.append(f"{where} label, group, target 은 비울 수 없다")
        if criterion["stage"] and criterion["stage"] not in names:
            errors.append(f"{where} stage {criterion['stage']!r} 가 stages 에 없다")
        for field in ("minimum", "full", "points", "groupMax"):
            if not isinstance(criterion[field], (int, float)) or criterion[field] < 0:
                errors.append(f"{where} {field} 는 0 이상 숫자")
        if not isinstance(criterion["maxCount"], int) or criterion["maxCount"] < 1:
            errors.append(f"{where} maxCount 는 1 이상 정수")
        holding = criterion["rule"] == "HOLDING"
        if holding != (criterion["test"] == "CERTIFICATE"):
            errors.append(f"{where} HOLDING 규칙과 CERTIFICATE 시험은 함께 써야 한다")
        if holding and not criterion["names"]:
            errors.append(f"{where} HOLDING 은 names 가 있어야 한다")
        if not holding and criterion["names"]:
            errors.append(f"{where} HOLDING 이 아니면 names 는 빈 배열")
        if any(not isinstance(name, str) or not name.strip() or len(name) > 100 for name in criterion["names"]):
            errors.append(f"{where} names 의 이름은 1자 이상 100자 이하")
        limit = RANGES.get(criterion["test"])
        if limit and criterion["rule"] == "MINIMUM" and not 0 < criterion["minimum"] <= limit:
            errors.append(f"{where} minimum {criterion['minimum']} 이 {criterion['test']} 척도 1~{limit} 를 벗어난다")
        if criterion["rule"] == "LINEAR" and (limit is None or not 0 < criterion["full"] <= limit):
            errors.append(f"{where} LINEAR 의 full {criterion['full']} 이 척도를 벗어난다")
        if criterion["rule"] == "TABLE":
            if not criterion["steps"]:
                errors.append(f"{where} TABLE 은 steps 가 있어야 한다")
            for step in criterion["steps"]:
                if set(step) != {"minimum", "points"} or (limit and not 0 < step["minimum"] <= limit):
                    errors.append(f"{where} steps 의 minimum 이 척도를 벗어나거나 필드가 다르다")
        if criterion["rule"] != "TABLE" and criterion["steps"]:
            errors.append(f"{where} TABLE 이 아니면 steps 는 빈 배열")
        if criterion["role"] == "REQUIREMENT" and criterion["points"] != 0:
            errors.append(f"{where} REQUIREMENT 의 points 는 0")
    groups = {}
    for criterion in data["criteria"]:
        if not isinstance(criterion, dict) or "group" not in criterion:
            continue
        key = (criterion.get("role"), criterion.get("stage"), criterion.get("target"), criterion.get("group"))
        groups.setdefault(key, set()).add((criterion.get("combine"), criterion.get("groupMax")))
    for key, values in groups.items():
        if len(values) > 1:
            errors.append(f"group {key[3]!r} 의 항목은 combine 과 groupMax 가 같아야 한다: {sorted(map(str, values))}")
    return errors


if __name__ == "__main__":
    failed = 0
    for path in sys.argv[1:]:
        try:
            errors = check(path)
        except Exception as error:
            errors = [f"읽을 수 없다: {error!r}"]
        if errors:
            failed += 1
            print(path)
            for message in errors[:15]:
                print("  -", message)
    print("검사", len(sys.argv) - 1, "건, 실패", failed, "건")
    sys.exit(1 if failed else 0)
