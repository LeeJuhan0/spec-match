#!/bin/sh
# EC2 에서 실행한다. SSM Parameter Store 의 /specmatch/prod 아래 값을 .env 로 내려받고 컨테이너를 다시 올린다.
set -eu
cd "$(dirname "$0")/.."
aws ssm get-parameters-by-path --path /specmatch/prod --with-decryption --region ap-northeast-2 \
  --query 'Parameters[].[Name,Value]' --output text \
  | while read -r name value; do echo "${name##*/}=$value"; done > .env
chmod 600 .env
docker compose -f compose.prod.yaml up -d --build
docker image prune -f > /dev/null
