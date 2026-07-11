export const API_BASE = process.env.NEXT_PUBLIC_API_BASE ?? 'http://localhost:8080';

/**
 * 서버 전용 함수 - 클라이언트에서 호출 불가
 * Server Actions 또는 Route Handlers에서만 사용
 *
 * quote-standalone 데모 백엔드는 인증이 없다 — API_KEY는 선택 사항이며,
 * 설정돼 있으면 헤더로 실어 보내지만 없어도 동작한다(SaaS quote-api를
 * 가리키도록 API_BASE를 바꿔 쓸 때만 의미가 있다).
 */
export function buildServerHeaders(): HeadersInit {
  if (typeof window !== 'undefined') {
    throw new Error('buildServerHeaders() must only be called server-side');
  }
  // Headers 객체를 통해 값 설정 (문자열 직접 삽입 방지)
  const h = new Headers();
  h.set('Content-Type', 'application/json');
  const key = process.env.API_KEY;
  if (key) h.set('X-API-KEY', key);
  return h;
}

async function apiFetch<T>(path: string, options?: RequestInit): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: buildServerHeaders(),
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(`API ${res.status}: ${text}`);
  }
  return res.json() as Promise<T>;
}

export interface EstimateRequest {
  category: string;
  busu?: number;
  size?: string;
  bindVal?: string;
  outPut?: string;
  bookVar?: string;
  coverPaper?: string;
  coverWeight?: string;
  coverColor?: string;
  coverCoating?: string;
  bon1Paper?: string;
  bon1Weight?: string;
  bon1Color?: string;
  bon1Page?: number;
  title?: string;
  estDate?: string;
  estReceiver?: string;
  estCompany?: string;
  estAddress?: string;
}

export interface EstimateItem {
  content: string;
  size: string;
  unit: string;
  danga: number;
  hap: number;
  bigo: string;
}

export interface CalcData {
  est: EstimateItem[];
  allTotal: number;
  spec: string;
  specClass?: { estAddress?: string; category?: string };
  estDate?: string;
  msg?: string;
}

export async function calculateEstimate(data: Record<string, unknown>): Promise<CalcData> {
  return apiFetch<CalcData>('/api/v1/quotes', {
    method: 'POST',
    body: JSON.stringify(data),
  });
}

export async function getServerTime(): Promise<string> {
  const res = await fetch(`${API_BASE}/api/v1/quotes/server-time`, {
    headers: buildServerHeaders(),
    cache: 'no-store',
  });
  return res.text();
}
