# Student Budget Tracker API

Base URL: `http://localhost:8080`

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api` | API information |
| GET | `/api/transactions` | Get all transactions |
| GET | `/api/transactions/{id}` | Get one transaction |
| POST | `/api/transactions` | Create a transaction |
| PUT | `/api/transactions/{id}` | Update a transaction |
| DELETE | `/api/transactions/{id}` | Delete a transaction |
| GET | `/api/transactions/summary` | Get totals and balance |

Filters:

- `/api/transactions?type=EXPENSE`
- `/api/transactions?category=Food`

Example body:

```json
{
  "title": "Groceries",
  "amount": 42.75,
  "type": "EXPENSE",
  "category": "Food",
  "date": "2026-07-21",
  "description": "Weekly groceries"
}
```
