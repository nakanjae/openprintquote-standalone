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

/**
 * 폼 옵션 카탈로그(카테고리별 규격/제본/후가공 값 등) — 서버(quote-standalone)의
 * {@code /api/v1/catalog}가 원본이다. 이 타입은 서버의 catalog.json 구조와 그대로 대응한다
 * (public/quote-standalone/src/main/resources/catalog.json 참고).
 */
export interface PaperOption {
  display: string;
  value: string;
}

export interface CoverPostProcessDefaults {
  coating: string; coatingYn: string;
  osi: string; missing: string; epoxy: string; bubun: string;
  jepCheck: string; jepVal: string;
  park: string; parkGaRo: string; parkSeRo: string;
  hyungAp: string; hyungApGaRo: string; hyungApSeRo: string;
}

export interface HardcoverDefaults {
  hardDupGae: string; kindOfHard: string; kindOfSavary: string;
  savaryPaper: string; savaryWeight: string; savaryPrintColor: string; savaryBulColor: string;
  jiVal: string; chonVal: string;
  saCoating: string; savaryPark: string; savaryParkGaRo: string; savaryParkSeRo: string;
  savaryHyung: string; savaryHyungGaRo: string; savaryHyungSeRo: string;
  savaryBubun: string; savaryEpoxy: string;
  dupGaePaper: string; dupGaeWeight: string; dupGaePrintColor: string;
  dupGaeCoating: string; dupGaePark: string; dupGaeParkGaRo: string; dupGaeParkSeRo: string;
  dupGaeHyung: string; dupGaeHyungGaRo: string; dupGaeHyungSeRo: string;
  dupGaeBubun: string; dupGaeEpoxy: string;
}

export interface Catalog {
  categoryLabels: Record<string, string>;
  sizeOptions: Record<string, string[]>;
  bindOptions: Record<string, string[]>;
  bookVarOptions: Record<string, string[]>;
  coverPaperOptions: PaperOption[];
  bon1PaperOptions: PaperOption[];
  paperWeightMap: Record<string, string[]>;
  colorOptions: string[];
  colorOptionsPam: string[];
  colorOptionsMyun: string[];
  savaryPrintColorOptions: string[];
  printMethodOptions: string[];
  coatingOptions: string[];
  coatingTypeOptions: string[];
  jepOptions: string[];
  parkOptions: string[];
  savaryPaperOptions: PaperOption[];
  savaryColorOptions: string[];
  defaultCoverPost: CoverPostProcessDefaults;
  defaultHardcover: HardcoverDefaults;
  hardcoverKindOptions: string[];
  savaryKindOptions: string[];
}

export async function getCatalog(): Promise<Catalog> {
  const res = await fetch(`${API_BASE}/api/v1/catalog`, {
    headers: buildServerHeaders(),
    // 서버 기동 중에만 바뀌는 정적에 가까운 데이터라 캐시해도 무방하나,
    // 자기 단가/옵션을 고치고 재시작하는 운영 방식과 맞춰 매 요청 최신값을 받는다.
    cache: 'no-store',
  });
  if (!res.ok) {
    throw new Error(`카탈로그 조회 실패: ${res.status}`);
  }
  return res.json() as Promise<Catalog>;
}
