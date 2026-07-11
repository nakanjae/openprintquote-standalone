import { Suspense } from 'react';
import EstimatePageContent from './EstimatePageContent';

export default function EstimatePage() {
  return (
    <Suspense fallback={<div className="p-8 text-center text-gray-500">로딩 중...</div>}>
      <EstimatePageContent />
    </Suspense>
  );
}
