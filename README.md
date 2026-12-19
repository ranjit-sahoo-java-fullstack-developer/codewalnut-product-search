# Catalog search

Small Spring Boot search API + React/Bootstrap search page. Scope follows the assignment email: search only
(no login, admin or deployment). Search semantics follow the spec's `GET /api/products/search` section.

## Run

Prerequisites: Java 17+, Maven, Node 18+, Docker.

```bash
docker compose up -d                 # MongoDB on :27017
cd backend && mvn spring-boot:run    # API on :8080; seeds 50,007 products on first start
cd frontend && npm install && npm run dev   # UI on :5173, proxies /api to :8080
```

## Tests

```bash
cd backend && mvn test      # unit tests; SearchApiIT uses Testcontainers, so Docker must be running
cd frontend && npm test
```

## Design notes

- **Prefix match without regex:** `nameKey >= prefix AND nameKey < prefix + U+FFFF`. User input is never a pattern, so
  `.*` and `A+B` are literal, and the range uses the index. Limitation: names containing characters above the BMP
  could sort past the upper bound.
- **Indexes:** `{active, nameKey, _id}` for query-only searches and `{active, category, nameKey, _id}` for
  query + category. Equality fields first, then the sort fields, so Mongo can return sorted pages from the index
  without an in-memory sort.
- **Pagination in MongoDB** via skip/limit, with `page <= 1000` and `size <= 100` capping deep paging.
  Total is an exact `count`, which costs an extra index scan; keyset pagination would be the alternative for deep pages.
- **Validation** lives in the pure `SearchParams` class (unit tested); the controller only maps it to HTTP 400.
- **Frontend:** 300 ms debounce, page reset on query/category change, and each fetch is aborted by the effect
  cleanup so stale responses cannot overwrite newer ones.

## AI usage and verification

Used: Claude (Anthropic) to draft the initial scaffold.
Checked: <!-- fill in honestly, e.g. what you ran, the explain() output you inspected, what you changed -->
