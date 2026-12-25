import http from 'k6/http';
import { check } from 'k6';

const BASE = __ENV.BASE || 'http://localhost:8080';
const QUERY = JSON.stringify({ query: 'query($id: ID){ reservation(id:$id){ id clientNom dateDebut } }' });

export const options = {
  vus: 50,
  duration: '60s',
  summaryTrendStats: ['avg', 'med', 'p(95)', 'p(99)', 'max'],
};

export default function () {
  const v = { id: String(1 + Math.floor(Math.random() * 20)) };
  const body = JSON.stringify({ query: 'query($id: ID){ reservation(id:$id){ id clientNom dateDebut } }', variables: v });
  check(http.post(`${BASE}/graphql`, body, { headers: { 'Content-Type': 'application/json' } }),
    { ok: (r) => r.status === 200 && !r.body.includes('"errors"') });
}