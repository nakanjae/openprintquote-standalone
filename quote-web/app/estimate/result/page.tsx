'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import type { CalcData } from '@/lib/api';
import type { EstimateFormData } from '@/types/estimate';

function fmt(n: number) {
  return n.toLocaleString('ko-KR');
}

export default function EstimateResultPage() {
  const [result, setResult] = useState<CalcData | null>(null);
  const [form, setForm] = useState<EstimateFormData | null>(null);

  useEffect(() => {
    const r = sessionStorage.getItem('estimateResult');
    const f = sessionStorage.getItem('estimateForm');
    if (r) setResult(JSON.parse(r));
    if (f) setForm(JSON.parse(f));
  }, []);

  if (!result) {
    return (
      <div className="max-w-2xl mx-auto px-4 py-20 text-center">
        <p className="text-gray-500 mb-4">견적 결과가 없습니다.</p>
        <Link href="/estimate" className="text-blue-600 hover:underline">← 견적 폼으로 돌아가기</Link>
      </div>
    );
  }

  const total = Math.floor((result.allTotal ?? 0) / 100) * 100;
  const tax = Math.floor(total / 10 / 100) * 100;
  const grandTotal = total + tax;

  function handlePrint() {
    window.print();
  }

  return (
    <div className="max-w-3xl mx-auto px-4 py-10">
      <div id="printArea" className="bg-white rounded-xl shadow p-8">
        {/* 헤더 */}
        <h2 className="text-2xl font-bold text-center mb-6">견 적 서</h2>

        <table className="w-full mb-6 text-sm">
          <tbody>
            <tr>
              <td className="py-1 w-1/2">
                수취인:{' '}
                <span className="text-blue-600 font-semibold">
                  {form?.estReceiver ?? '-'}
                </span>{' '}
                귀하
              </td>
              <td className="py-1 w-1/2">
                발행인:{' '}
                <span className="text-blue-600">{form?.estCompany ?? '-'}</span>
              </td>
            </tr>
            <tr>
              <td className="py-1">
                발행일: <span className="text-blue-600">{form?.estDate ?? '-'}</span>
              </td>
              <td className="py-1">
                주소:{' '}
                <span className="text-blue-600">
                  {result.specClass?.estAddress ?? form?.estAddress ?? ''}
                </span>
              </td>
            </tr>
          </tbody>
        </table>

        {/* 에러 메시지 (미지원/오류 prefix 있을 때만) */}
        {(result.msg?.startsWith('미지원:') || result.msg?.startsWith('오류:')) && (
          <div className="bg-red-50 border border-red-300 rounded-lg p-4 mb-4 text-sm text-red-700">
            ⚠️ {result.msg}
          </div>
        )}

        {/* 합계 */}
        <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 mb-4 text-sm">
          <p>
            <span className="text-blue-700 font-semibold">총계: </span>
            <span className="text-lg font-bold">{fmt(grandTotal)}원</span>
            <span className="text-gray-500 ml-2">
              (부가세 {fmt(tax)}원 포함)
            </span>
          </p>
          {result.spec && (
            <div
              className="mt-2 text-gray-700"
              dangerouslySetInnerHTML={{ __html: result.spec }}
            />
          )}
        </div>

        {/* 후가공 선택사양 */}
        {form?.coverPostProcess && (() => {
          const pp = form.coverPostProcess!;
          const items: { label: string; value: string }[] = [];

          if (pp.coating && pp.coating !== '없음')
            items.push({ label: '코팅', value: pp.coating });
          if (pp.park && pp.park !== '없음')
            items.push({ label: '박', value: `${pp.park}${pp.parkGaRo && pp.parkSeRo ? ` (${pp.parkGaRo}×${pp.parkSeRo}mm)` : ''}` });
          if (pp.hyungAp && pp.hyungAp !== '없음')
            items.push({ label: '형압', value: `있음${pp.hyungApGaRo && pp.hyungApSeRo ? ` (${pp.hyungApGaRo}×${pp.hyungApSeRo}mm)` : ''}` });
          if (pp.osi && pp.osi !== '없음')
            items.push({ label: '오시', value: '있음' });
          if (pp.missing && pp.missing !== '없음')
            items.push({ label: '미싱', value: '있음' });
          if (pp.epoxy && pp.epoxy !== '없음')
            items.push({ label: '에폭시', value: '있음' });
          if (pp.bubun && pp.bubun !== '없음')
            items.push({ label: '부분코팅', value: '있음' });
          if (pp.jepCheck && pp.jepCheck !== '없음')
            items.push({ label: '접지', value: pp.jepVal ?? '' });

          if (items.length === 0) return null;

          return (
            <div className="border border-orange-200 rounded-lg p-4 mb-6 text-sm bg-orange-50">
              <p className="font-semibold text-orange-700 mb-2">후가공 선택사양</p>
              <div className="grid grid-cols-2 gap-x-6 gap-y-1 text-gray-700">
                {items.map(({ label, value }) => (
                  <div key={label} className="flex gap-2">
                    <span className="text-gray-500 w-20 shrink-0">{label}</span>
                    <span className="font-medium">{value}</span>
                  </div>
                ))}
              </div>
            </div>
          );
        })()}

        {/* 명세 테이블 */}
        <table className="w-full text-sm border-collapse">
          <thead>
            <tr className="bg-gray-100">
              <th className="border border-gray-200 px-3 py-2 text-right">적요</th>
              <th className="border border-gray-200 px-3 py-2 text-center">규격</th>
              <th className="border border-gray-200 px-3 py-2 text-center">수량</th>
              <th className="border border-gray-200 px-3 py-2 text-right">단가(원)</th>
              <th className="border border-gray-200 px-3 py-2 text-right">합계(원)</th>
              <th className="border border-gray-200 px-3 py-2 text-center hidden sm:table-cell">비고</th>
            </tr>
          </thead>
          <tbody>
            {result.est?.map((item, i) => {
              const isHeader = item.danga === 0 && item.size === '' && item.unit === '';
              // hap=0인 헤더 행은 표시 안 함 (예: coverCheck=true 시 표지 합계 0원)
              if (isHeader && item.hap === 0) return null;
              return isHeader ? (
                <tr key={i} className="bg-blue-50">
                  <td colSpan={3} className="border border-gray-200 px-3 py-2 font-semibold text-blue-700"
                    dangerouslySetInnerHTML={{ __html: item.content }} />
                  <td className="border border-gray-200 px-3 py-2 text-right font-semibold text-blue-700">
                    {fmt(Math.round(item.hap))}
                  </td>
                  <td className="border border-gray-200 px-3 py-2" />
                  <td className="border border-gray-200 hidden sm:table-cell" />
                </tr>
              ) : (
                <tr key={i} className="hover:bg-gray-50">
                  <td className="border border-gray-200 px-3 py-2 text-left pl-6">{item.content}</td>
                  <td className="border border-gray-200 px-3 py-2 text-center">{item.size}</td>
                  <td className="border border-gray-200 px-3 py-2 text-center">{item.unit}</td>
                  <td className="border border-gray-200 px-3 py-2 text-right">
                    {item.danga > 0 ? fmt(Math.round(item.danga)) : ''}
                  </td>
                  <td className="border border-gray-200 px-3 py-2 text-right font-medium">
                    {fmt(Math.round(item.hap))}
                  </td>
                  <td className="border border-gray-200 px-3 py-2 text-center hidden sm:table-cell text-gray-500 text-xs">
                    {item.bigo}
                  </td>
                </tr>
              );
            })}
          </tbody>
          <tfoot>
            <tr className="bg-gray-50 font-semibold">
              <td colSpan={4} className="border border-gray-200 px-3 py-2 text-right">소계</td>
              <td className="border border-gray-200 px-3 py-2 text-right text-blue-700">{fmt(total)}</td>
              <td className="border border-gray-200 hidden sm:table-cell" />
            </tr>
            <tr className="bg-gray-50">
              <td colSpan={4} className="border border-gray-200 px-3 py-2 text-right">부가세 (10%)</td>
              <td className="border border-gray-200 px-3 py-2 text-right">{fmt(tax)}</td>
              <td className="border border-gray-200 hidden sm:table-cell" />
            </tr>
            <tr className="bg-blue-50 font-bold text-blue-800">
              <td colSpan={4} className="border border-gray-200 px-3 py-2 text-right">합계</td>
              <td className="border border-gray-200 px-3 py-2 text-right">{fmt(grandTotal)}</td>
              <td className="border border-gray-200 hidden sm:table-cell" />
            </tr>
          </tfoot>
        </table>
      </div>

      {/* 버튼 */}
      <div className="flex gap-3 mt-6 no-print">
        <Link
          href={`/estimate?category=${result.specClass?.category ?? form?.category ?? 'book'}`}
          className="px-6 py-2 border border-gray-300 rounded-lg text-gray-600 hover:bg-gray-50 transition text-sm"
        >
          ← 다시 견적
        </Link>
        <button
          onClick={handlePrint}
          className="px-6 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition text-sm"
        >
          🖨 인쇄
        </button>
      </div>

      <style>{`
        @media print {
          .no-print { display: none !important; }
          header, footer { display: none !important; }
        }
      `}</style>
    </div>
  );
}
