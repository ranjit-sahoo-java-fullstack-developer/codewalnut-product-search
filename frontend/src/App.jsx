import { useEffect, useState } from 'react';
import { formatPrice } from './format.js';

const DEBOUNCE_MS = 300;
const PAGE_SIZE = 20;

export default function App() {
  const [input, setInput] = useState('');
  const [query, setQuery] = useState('');     // debounced value that drives requests
  const [category, setCategory] = useState('');
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // Debounce typing; changing the query resets to the first page.
  useEffect(() => {
    const t = setTimeout(() => {
      setQuery(input.trim());
      setPage(0);
    }, DEBOUNCE_MS);
    return () => clearTimeout(t);
  }, [input]);

  // Fetch. Cleanup aborts the previous request, so a stale response can never overwrite a newer one.
  useEffect(() => {
    const controller = new AbortController();
    const params = new URLSearchParams({ q: query, page: String(page), size: String(PAGE_SIZE) });
    if (category) params.set('category', category);

    setLoading(true);
    setError(null);
    fetch(`/api/products/search?${params}`, { signal: controller.signal })
      .then((res) => {
        if (!res.ok) throw new Error(`Search failed (${res.status})`);
        return res.json();
      })
      .then((json) => {
        setData(json);
        setLoading(false);
      })
      .catch((err) => {
        if (err.name === 'AbortError') return; // superseded by a newer request; leave loading state alone
        setError(err.message);
        setLoading(false);
      });
    return () => controller.abort();
  }, [query, category, page]);

  const hasResults = data && data.items.length > 0;

  return (
    <main className="container py-4">
      <h1 className="h3 mb-3">Catalog search</h1>

      <div className="row g-3 mb-3">
        <div className="col-12 col-md-8">
          <label htmlFor="q" className="form-label">Name starts with</label>
          <input id="q" className="form-control" type="search" maxLength={80} value={input}
                 onChange={(e) => setInput(e.target.value)} autoComplete="off" />
        </div>
        <div className="col-12 col-md-4">
          <label htmlFor="category" className="form-label">Category</label>
          <select id="category" className="form-select" value={category}
                  onChange={(e) => { setCategory(e.target.value); setPage(0); }}>
            <option value="">All categories</option>
            <option value="TOOLS">Tools</option>
            <option value="OFFICE">Office</option>
            <option value="ELECTRONICS">Electronics</option>
          </select>
        </div>
      </div>

      <div aria-live="polite" className="mb-2 text-body-secondary">
        {loading && 'Loading…'}
        {!loading && !error && data && `${data.total.toLocaleString('en-US')} products`}
      </div>

      {error && <div className="alert alert-danger" role="alert">{error}. Check your input or try again.</div>}

      {!error && !loading && data && !hasResults && (
        <div className="alert alert-secondary">No products match. Try a shorter name or another category.</div>
      )}

      {hasResults && (
        <div className="table-responsive" style={{ opacity: loading ? 0.6 : 1 }}>
          <table className="table table-striped align-middle">
            <thead>
              <tr><th scope="col">ID</th><th scope="col">Name</th><th scope="col">Category</th>
                  <th scope="col" className="text-end">Price</th></tr>
            </thead>
            <tbody>
              {data.items.map((p) => (
                <tr key={p.id}>
                  <td>{p.id}</td><td>{p.name}</td><td>{p.category}</td>
                  <td className="text-end">{formatPrice(p.priceCents)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {data && data.totalPages > 0 && (
        <nav className="d-flex align-items-center gap-3" aria-label="Pagination">
          <button className="btn btn-outline-primary" disabled={page === 0 || loading}
                  onClick={() => setPage((p) => p - 1)}>Previous</button>
          <span>Page {page + 1} of {data.totalPages}</span>
          <button className="btn btn-outline-primary" disabled={page + 1 >= data.totalPages || loading}
                  onClick={() => setPage((p) => p + 1)}>Next</button>
        </nav>
      )}
    </main>
  );
}
