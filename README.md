# Load Balancer + Rate Limiter (Node.js)

A small reverse proxy with:
- **Round-robin load balancing** across two backends (4001, 4002), starting with 4001.
- **Token bucket rate limiting** per client IP: burst capacity 5, refill 1 token/second. Blocked requests get `429`.

Requires Node.js only. No `npm install` needed.

## Run locally

Open three terminals in this folder.

```bash
# Terminal 1
PORT=4001 node backend.js

# Terminal 2
PORT=4002 node backend.js

# Terminal 3
node proxy.js
```

## Try the features

Run the demo script in a fourth terminal (restart the proxy first to reset buckets):

```bash
./test.sh
```

Or manually:

```bash
# Round-robin: the "port" field alternates 4001, 4002, 4001, ...
curl http://localhost:3000/
curl http://localhost:3000/

# Rate limiting: first 5 return 200, the rest return 429
for i in $(seq 1 20); do curl -s -o /dev/null -w "%{http_code}\n" http://localhost:3000/; done
```

## How it works

- `pickBackend()` keeps a counter and returns `BACKENDS[i]`, then advances `i = (i + 1) % BACKENDS.length`.
- `isAllowed(clientId)` keeps `{ tokens, lastRefill }` per client in a Map. On each call it adds `elapsedSeconds * 1` tokens (capped at 5), then spends one token if at least 1 is available.
- The rate limit check runs before backend selection, so rejected requests do not advance the round-robin.
