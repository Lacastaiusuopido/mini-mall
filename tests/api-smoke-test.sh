#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://127.0.0.1:8088}"
USER_ID="${USER_ID:-10001}"

curl_base=(curl --noproxy '*' -fsS)

echo "1. 商品列表"
"${curl_base[@]}" "$BASE_URL/api/products"
echo

echo "2. 商品详情"
"${curl_base[@]}" "$BASE_URL/api/products/1"
echo

echo "3. 创建订单"
"${curl_base[@]}" -X POST "$BASE_URL/api/orders" \
  -H 'Content-Type: application/json' \
  -H "X-User-Id: $USER_ID" \
  -d '{"productId":1,"quantity":1}'
echo

echo "4. 我的订单"
"${curl_base[@]}" -H "X-User-Id: $USER_ID" "$BASE_URL/api/orders/my"
echo

echo "接口冒烟测试结束"
