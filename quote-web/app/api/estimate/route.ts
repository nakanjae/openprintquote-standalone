import { NextRequest, NextResponse } from 'next/server';
import { calculateEstimate } from '@/lib/api';

export async function POST(req: NextRequest) {
  try {
    const body = (await req.json()) as Record<string, unknown>;
    if (!body.category) {
      return NextResponse.json({ error: 'category is required' }, { status: 400 });
    }
    const result = await calculateEstimate(body);
    // Java가 est 필드를 JSON 문자열로 이중 직렬화하는 경우 파싱
    if (typeof result.est === 'string') {
      result.est = JSON.parse(result.est as unknown as string);
    }
    return NextResponse.json(result);
  } catch (e) {
    const msg = e instanceof Error ? e.message : '알 수 없는 오류';
    return NextResponse.json({ error: msg }, { status: 500 });
  }
}
