#!/usr/bin/env bash
# Demo: (a) round-robin across both backends, (b) 429 after the burst of 5.
# All requests come from the same machine/IP, so they share one token bucket.
# Start both backends and the proxy first (see README).

URL=http://localhost:3000/

echo "=== (a) Round-robin: 4 requests (shows which backend port answered) ==="
for i in 1 2 3 4; do
  curl -s $URL
  echo
done

echo
echo "=== (b) Rate limiting: 8 more rapid requests (bucket had 5, 4 used) ==="
for i in $(seq 1 8); do
  curl -s -o /dev/null -w "request $i -> HTTP %{http_code}\n" $URL
done

echo
echo "=== (c) Wait 3 seconds, ~3 tokens refill ==="
sleep 3
for i in 1 2 3 4; do
  curl -s -o /dev/null -w "after wait, request $i -> HTTP %{http_code}\n" $URL
done
