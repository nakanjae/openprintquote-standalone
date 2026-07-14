import { NextResponse } from 'next/server';
import { getCatalog } from '@/lib/api';

// quote-standalone의 GET /api/v1/catalog를 그대로 프록시한다. 서버 전용 fetch 헬퍼
// (buildServerHeaders)를 거치기 위해 Route Handler를 하나 둔다 — 클라이언트 컴포넌트가
// API_BASE/API_KEY를 직접 알 필요 없이 같은 오리진의 /api/catalog만 호출하면 된다.
export async function GET() {
  try {
    const catalog = await getCatalog();
    return NextResponse.json(catalog);
  } catch (e) {
    const msg = e instanceof Error ? e.message : '알 수 없는 오류';
    return NextResponse.json({ error: msg }, { status: 502 });
  }
}
