#!/bin/sh
# 사용법: loadtest/run.sh <sync|queue> <초당 요청 수> [지속 시간]
# 앞선 테스트의 여파가 섞이지 않게 응답이 정상으로 돌아온 뒤 15초를 더 기다렸다가 실행한다.
MODE=$1; RATE=$2; DURATION=${3:-20s}
BASE=${BASE_URL:-http://localhost:8080}
until [ "$(curl -s -o /dev/null -m 2 -w '%{http_code}' "$BASE/api/v1/certificates")" = "200" ]; do sleep 2; done
sleep 15
docker run --rm -i --network spec-match_default -e RATE="$RATE" -e DURATION="$DURATION" -e CERTIFICATES="$(cat "$(dirname "$0")/.certs")" \
  grafana/k6 run - < "$(dirname "$0")/match-$MODE.js" 2>&1 \
  | grep -a -E '^ +(http_req_duration|http_req_failed|http_reqs|dropped_iterations|match_end_to_end|match_completed)\.' \
  | sed -E 's/\.{3,}:/:/; s/^ +//'
