'use client';

import { useSearchParams } from 'next/navigation';
import { useEffect, useState } from 'react';
import EstimateForm from '@/components/estimate/EstimateForm';
import { CATEGORY_LABELS, ensureCatalogLoaded } from '@/types/estimate';
import type { Category } from '@/types/estimate';
import Link from 'next/link';

const VALID_CATEGORIES: Category[] = ['book', 'cada', 'digBook', 'pam', 'digPam', 'digRotary'];

export default function EstimatePageContent() {
  const params = useSearchParams();
  const raw = params.get('category') ?? 'book';
  const category: Category = VALID_CATEGORIES.includes(raw as Category)
    ? (raw as Category)
    : 'book';

  // 카탈로그(규격/제본/후가공 등 옵션 값)를 서버에서 받아온 뒤에만 폼을 마운트한다.
  // EstimateForm은 마운트 시점에 이 값들을 useState 초기값으로 "복사"해서 쓰기 때문에,
  // 카탈로그가 이미 갱신된 뒤에 마운트돼야 최신 값이 반영된다(types/estimate.ts 참고).
  // 실패해도 폴백값으로 계속 진행하므로 무한 로딩은 아니다.
  const [catalogReady, setCatalogReady] = useState(false);
  useEffect(() => {
    let cancelled = false;
    ensureCatalogLoaded().finally(() => {
      if (!cancelled) setCatalogReady(true);
    });
    return () => { cancelled = true; };
  }, []);

  if (!catalogReady) {
    return <div className="p-8 text-center text-gray-500">옵션 불러오는 중...</div>;
  }

  return (
    <div className="max-w-3xl mx-auto px-4 py-10">
      {/* 탭 */}
      <div className="flex flex-wrap gap-2 mb-8">
        {VALID_CATEGORIES.map((c) => (
          <Link
            key={c}
            href={`/estimate?category=${c}`}
            className={`px-4 py-2 rounded-full text-sm font-medium border transition ${
              category === c
                ? 'bg-blue-600 text-white border-blue-600'
                : 'bg-white text-gray-600 border-gray-300 hover:border-blue-400'
            }`}
          >
            {CATEGORY_LABELS[c]}
          </Link>
        ))}
      </div>

      <div className="bg-white rounded-xl shadow p-6">
        <h1 className="text-xl font-bold text-gray-800 mb-6 border-b pb-4">
          {CATEGORY_LABELS[category]} 견적
        </h1>
        <EstimateForm key={category} category={category} />
      </div>
    </div>
  );
}
