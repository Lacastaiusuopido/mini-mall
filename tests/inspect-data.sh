#!/usr/bin/env bash
set -euo pipefail

MYSQL_CONTAINER="${MYSQL_CONTAINER:-mysql57}"
REDIS_CONTAINER="${REDIS_CONTAINER:-redis}"
MYSQL_USER="${LOCAL_MYSQL_USERNAME:-root}"
MYSQL_PASSWORD="${LOCAL_MYSQL_PASSWORD:-}"
REDIS_PASSWORD="${LOCAL_REDIS_PASSWORD:-}"

mysql_exec() {
  docker exec "$MYSQL_CONTAINER" sh -lc \
    "mysql -u'$MYSQL_USER' -p'$MYSQL_PASSWORD' mini_mall -e \"$1\""
}

redis_exec() {
  if [ -n "$REDIS_PASSWORD" ]; then
    docker exec "$REDIS_CONTAINER" redis-cli -a "$REDIS_PASSWORD" "$@"
  else
    docker exec "$REDIS_CONTAINER" redis-cli "$@"
  fi
}

echo "1. 商品库存"
mysql_exec "SELECT id, name, stock, status FROM product ORDER BY id;"

echo "2. 最近订单"
mysql_exec "SELECT id, order_no, user_id, total_amount, status, created_at FROM orders ORDER BY id DESC LIMIT 10;"

echo "3. 最近 MQ 消费记录"
mysql_exec "SELECT message_key, topic, consumer_group, status, created_at FROM mq_consume_log ORDER BY id DESC LIMIT 10;"

echo "4. Redis 商品相关 key"
redis_exec --scan --pattern 'product:*' | sort

echo "5. Redis 商品热度"
redis_exec zrevrange product:hot:zset 0 10 withscores

echo "6. Redis 最近访问"
redis_exec lrange product:recent:list 0 10
