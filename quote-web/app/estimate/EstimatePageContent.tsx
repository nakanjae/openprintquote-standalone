'use client';

import { useSearchParams } from 'next/navigation';
import EstimateForm from '@/components/estimate/EstimateForm';
import { CATEGORY_LABELS } from '@/types/estimate';
import type { Category } from '@/types/estimate';
import Link from 'next/link';

const VALID_CATEGORIES: Category[] = ['book', 'cada', 'digBook', 'masBook', 'pam', 'digPam'];

export default function EstimatePageContent() {
  const params = useSearchParams();
  const raw = params.get('category') ?? 'book';
  const category: Category = VALID_CATEGORIES.includes(raw as Category)
    ? (raw as Category)
    : 'book';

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
