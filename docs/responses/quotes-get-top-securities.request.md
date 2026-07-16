# Запрос quotes-get-top-securities

Согласно документации API (`/tradernet-api/get-example?id=quotes-get-top-securities`),
`https://tradernet.com/tradernet-api/quotes-get-top-securities` — это страница документации,
а не сам эндпоинт. Реальный вызов идёт на `https://tradernet.com/api/` методом GET с
параметром `q`, в котором передаётся JSON `{"cmd": "...", "params": {...}}`.

## HTTP-запрос

```
GET https://tradernet.com/api/?q=%7B%22cmd%22%3A%22getTopSecurities%22%2C%22params%22%3A%7B%22type%22%3A%22stocks%22%2C%22exchange%22%3A%22russia%22%2C%22gainers%22%3A0%2C%22limit%22%3A30%7D%7D
```

## Тело параметра `q` (до URL-кодирования)

```json
{
  "cmd": "getTopSecurities",
  "params": {
    "type": "stocks",
    "exchange": "russia",
    "gainers": 0,
    "limit": 30
  }
}
```

## Эквивалентная команда curl

```bash
curl -s -G \
  --data-urlencode 'q={"cmd":"getTopSecurities","params":{"type":"stocks","exchange":"russia","gainers":0,"limit":30}}' \
  "https://tradernet.com/api/"
```

Ответ сервера сохранён в `quotes-get-top-securities.json` (в этой же папке).
Ответ пришёл с `content-type: application/json; charset=UTF-8`, авторизация не требовалась.
