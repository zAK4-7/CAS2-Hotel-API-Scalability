import http from 'k6/http';
import { check } from 'k6';

const BASE = __ENV.BASE || 'http://localhost:8080';

export const options = {
  scenarios: {
    read: {
      executor: 'constant-vus',
      vus: 50,
      duration: '60s',
      exec: 'readOp',
    },
  },
  summaryTrendStats: ['avg', 'med', 'p(95)', 'p(99)', 'max'],
};

const headers = { 'Content-Type': 'application/json' };

export function readOp() {
  const id = 1 + Math.floor(Math.random() * 20);
  check(http.get(`${BASE}/api/reservations/${id}`), { ok: (r) => r.status === 200 });
}

export default function () {
  readOp();
}