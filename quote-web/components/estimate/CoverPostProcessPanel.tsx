'use client';

import { useState } from 'react';
import type { CoverPostProcess } from '@/types/estimate';
import { COATING_TYPE_OPTIONS, JEP_OPTIONS, DEFAULT_COVER_POST, PARK_OPTIONS } from '@/types/estimate';

interface Props {
  value: CoverPostProcess;
  onChange: (v: CoverPostProcess) => void;
  showFolding?: boolean;
}

export default function CoverPostProcessPanel({ value, onChange, showFolding = false }: Props) {
  const [coatingModal, setCoatingModal] = useState(false);
  const [jepModal, setJepModal]         = useState(false);
  const [tempCoating, setTempCoating]   = useState(value.coating !== '없음' ? value.coating : COATING_TYPE_OPTIONS[0]);
  const [tempJep, setTempJep]           = useState(value.jepVal || DEFAULT_COVER_POST.jepVal);

  function set<K extends keyof CoverPostProcess>(key: K, val: CoverPostProcess[K]) {
    onChange({ ...value, [key]: val });
  }

  const coatingOn = value.coatingYn === '있음';
  const jepOn     = value.jepCheck === '있음';

  function handleCoatingCheck(checked: boolean) {
    if (checked) {
      setTempCoating(value.coating !== '없음' ? value.coating : COATING_TYPE_OPTIONS[0]);
      setCoatingModal(true);
    } else {
      onChange({ ...value, coatingYn: '없음', coating: '없음' });
    }
  }

  function handleJepCheck(checked: boolean) {
    if (checked) {
      setTempJep(value.jepVal || DEFAULT_COVER_POST.jepVal);
      setJepModal(true);
    } else {
      onChange({ ...value, jepCheck: '없음' });
    }
  }

  const parkOn   = value.park !== '없음';
  const hyungOn  = value.hyungAp === '있음';

  const summary = [
    coatingOn && `코팅(${value.coating})`,
    parkOn    && `박(${value.park})`,
    hyungOn   && '형압',
    value.osi     === '있음' && '오시',
    value.missing === '있음' && '미싱',
    value.epoxy   === '있음' && '에폭시',
    value.bubun   === '있음' && '부분코팅',
    jepOn && `접지(${value.jepVal})`,
  ].filter(Boolean).join(' · ');

  return (
    <>
      {/* 코팅 모달 */}
      {coatingModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
          <div className="bg-white rounded-xl shadow-2xl w-80 mx-4">
            <div className="px-5 py-4 border-b">
              <h3 className="text-sm font-bold text-gray-800">코팅 종류 선택</h3>
            </div>
            <div className="px-5 py-4 grid grid-cols-2 gap-3">
              {COATING_TYPE_OPTIONS.map((opt) => (
                <label key={opt} className="flex items-center gap-2 text-sm cursor-pointer">
                  <input type="radio" name="coatingType" value={opt}
                    checked={tempCoating === opt} onChange={() => setTempCoating(opt)}
                    className="accent-blue-600" />
                  {opt}
                </label>
              ))}
            </div>
            <div className="flex gap-2 px-5 py-3 border-t justify-end">
              <button type="button"
                onClick={() => { setCoatingModal(false); onChange({ ...value, coatingYn: '없음', coating: '없음' }); }}
                className="px-4 py-1.5 border border-gray-300 rounded text-sm text-gray-600 hover:bg-gray-50">
                취소
              </button>
              <button type="button"
                onClick={() => { onChange({ ...value, coatingYn: '있음', coating: tempCoating }); setCoatingModal(false); }}
                className="px-4 py-1.5 bg-blue-600 text-white rounded text-sm hover:bg-blue-700">
                확인
              </button>
            </div>
          </div>
        </div>
      )}

      {/* 접지 모달 */}
      {jepModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
          <div className="bg-white rounded-xl shadow-2xl w-full max-w-lg mx-4">
            <div className="px-5 py-4 border-b">
              <h3 className="text-sm font-bold text-gray-800">접지 종류 선택</h3>
            </div>
            <div className="px-5 py-4 grid grid-cols-2 gap-2">
              {JEP_OPTIONS.map((opt) => (
                <label key={opt} className="flex items-center gap-2 text-sm cursor-pointer">
                  <input type="radio" name="jepType" value={opt}
                    checked={tempJep === opt} onChange={() => setTempJep(opt)}
                    className="accent-blue-600" />
                  {opt}
                </label>
              ))}
            </div>
            <div className="flex gap-2 px-5 py-3 border-t justify-end">
              <button type="button"
                onClick={() => { setJepModal(false); onChange({ ...value, jepCheck: '없음' }); }}
                className="px-4 py-1.5 border border-gray-300 rounded text-sm text-gray-600 hover:bg-gray-50">
                취소
              </button>
              <button type="button"
                onClick={() => { onChange({ ...value, jepCheck: '있음', jepVal: tempJep }); setJepModal(false); }}
                className="px-4 py-1.5 bg-blue-600 text-white rounded text-sm hover:bg-blue-700">
                확인
              </button>
            </div>
          </div>
        </div>
      )}

      {/* 패널 */}
      <div className="border border-blue-200 bg-blue-50/40 rounded-lg px-4 py-3">
        <p className="text-xs font-semibold text-blue-700 mb-2">표지 후가공 선택</p>
        <div className="flex flex-wrap gap-x-5 gap-y-2">
          {/* 코팅 */}
          <label className="flex items-center gap-1.5 text-sm cursor-pointer">
            <input type="checkbox" checked={coatingOn}
              onChange={(e) => handleCoatingCheck(e.target.checked)} className="accent-blue-600" />
            코팅
            {coatingOn && (
              <button type="button" onClick={() => { setTempCoating(value.coating); setCoatingModal(true); }}
                className="ml-1 text-xs text-blue-600 underline">
                ({value.coating})
              </button>
            )}
          </label>

          {/* 오시 / 미싱 — 포스터 등 */}
          {showFolding && (
            <>
              <label className="flex items-center gap-1.5 text-sm cursor-pointer">
                <input type="checkbox" checked={value.osi === '있음'}
                  onChange={(e) => set('osi', e.target.checked ? '있음' : '없음')} className="accent-blue-600" />
                오시
              </label>
              <label className="flex items-center gap-1.5 text-sm cursor-pointer">
                <input type="checkbox" checked={value.missing === '있음'}
                  onChange={(e) => set('missing', e.target.checked ? '있음' : '없음')} className="accent-blue-600" />
                미싱
              </label>
            </>
          )}

          {/* 에폭시 */}
          <label className="flex items-center gap-1.5 text-sm cursor-pointer">
            <input type="checkbox" checked={value.epoxy === '있음'}
              onChange={(e) => set('epoxy', e.target.checked ? '있음' : '없음')} className="accent-blue-600" />
            에폭시
          </label>

          {/* 부분코팅 */}
          <label className="flex items-center gap-1.5 text-sm cursor-pointer">
            <input type="checkbox" checked={value.bubun === '있음'}
              onChange={(e) => set('bubun', e.target.checked ? '있음' : '없음')} className="accent-blue-600" />
            부분코팅
          </label>

          {/* 박/형압 — 특수견적 별도 문의 (시스템 미지원) */}

          {/* 접지 — 포스터 등 */}
          {showFolding && (
            <label className="flex items-center gap-1.5 text-sm cursor-pointer">
              <input type="checkbox" checked={jepOn}
                onChange={(e) => handleJepCheck(e.target.checked)} className="accent-blue-600" />
              접지
              {jepOn && (
                <button type="button" onClick={() => { setTempJep(value.jepVal); setJepModal(true); }}
                  className="ml-1 text-xs text-blue-600 underline">
                  ({value.jepVal})
                </button>
              )}
            </label>
          )}
        </div>

        {summary && <p className="mt-2 text-xs text-blue-800 font-medium">{summary}</p>}
      </div>
    </>
  );
}
