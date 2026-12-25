import http from 'k6/http';
import { check } from 'k6';

const BASE = __ENV.BASE || 'http://localhost:8080';

export const options = {
  vus: 50,
  duration: '60s',
  summaryTrendStats: ['avg', 'med', 'p(95)', 'p(99)', 'max'],
};

export default function () {
  const id = 1 + Math.floor(Math.random() * 20);
  const body = `<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:hs="http://oussama.com/hotel/soap">
  <soapenv:Body><hs:getReservationRequest><hs:id>${id}</hs:id></hs:getReservationRequest></soapenv:Body>
</soapenv:Envelope>`;
  check(http.post(`${BASE}/ws`, body, { headers: { 'Content-Type': 'text/xml;charset=UTF-8', SOAPAction: '""' } }),
    { ok: (r) => r.status === 200 });
}