#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://127.0.0.1:8088}"
TOTAL="${TOTAL:-20}"
CONCURRENCY="${CONCURRENCY:-5}"
PRODUCT_ID="${PRODUCT_ID:-1}"
USER_ID_BASE="${USER_ID_BASE:-20000}"

work_dir="$(mktemp -d)"
trap 'rm -rf "$work_dir"' EXIT

one_order() {
  local idx="$1"
  local user_id=$((USER_ID_BASE + idx))
  local code
  code="$(
    curl --noproxy '*' -sS -o "$work_dir/response-$idx.json" -w '%{http_code}' \
      -X POST "$BASE_URL/api/orders" \
      -H 'Content-Type: application/json' \
      -H "X-User-Id: $user_id" \
      -d "{\"productId\":$PRODUCT_ID,\"quantity\":1}" || true
  )"
  echo "$code" > "$work_dir/status-$idx.txt"
}

running=0
for i in $(seq 1 "$TOTAL"); do
  one_order "$i" &
  running=$((running + 1))
  if [ "$running" -ge "$CONCURRENCY" ]; then
    wait -n || true
    running=$((running - 1))
  fi
done
wait || true

echo "并发下单请求数: $TOTAL"
echo "并发度: $CONCURRENCY"
echo "HTTP 状态码分布:"
sort "$work_dir"/status-*.txt | uniq -c

echo "业务响应码分布:"
grep -ho '"code":"[^"]*"' "$work_dir"/response-*.json | sort | uniq -c || true

echo "压测脚本结束；可继续运行 tests/inspect-data.sh 查看库存、订单和 MQ 消费记录。"
