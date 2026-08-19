# Session 06 – Bài 3: REST API + ChatClient + Tool Calling

## Endpoint
```
GET/POST /api/v1/agent/chat?prompt=...
```

## application.yml
- `OPEN_ROUTER_API_KEY`
- `OPEN_ROUTER_BASED_URL` (default https://openrouter.ai/api/v1)
- `OPEN_ROUTER_MODEL` (default google/gemini-2.5-flash)

## Test
```bash
export OPEN_ROUTER_API_KEY=sk-or-v1-xxxx
mvn spring-boot:run

curl "http://localhost:8080/api/v1/agent/chat?prompt=Chuyển%20500000%20VND%20từ%20tài%20khoản%20ACC-123%20đến%20tài%20khoản%20987654321%20tại%20Vietcombank%20với%20nội%20dung%20trả%20tiền%20ăn"
```
