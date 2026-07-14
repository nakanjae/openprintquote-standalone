'use client';

import { useState } from 'react';
import type { HardcoverOptions } from '@/types/estimate';
import {
  DEFAULT_HARDCOVER,
  SAVARY_PAPER_OPTIONS,
  SAVARY_COLOR_OPTIONS,
  getWeightsForPaper,
  SAVARY_PRINT_COLOR_OPTIONS,
  HARDCOVER_KIND_OPTIONS,
  SAVARY_KIND_OPTIONS,
  PARK_OPTIONS,
} from '@/types/estimate';

interface Props {
  open: boolean;
  initial?: HardcoverOptions;
  onConfirm: (opts: HardcoverOptions) => void;
  onCancel: () => void;
}

export default function HardcoverModal({ open, initial, onConfirm, onCancel }: Props) {
  const [opts, setOpts] = useState<HardcoverOptions>(initial ?? DEFAULT_HARDCOVER);

  if (!open) return null;

  function set<K extends keyof HardcoverOptions>(key: K, value: HardcoverOptions[K]) {
    setOpts((prev) => ({ ...prev, [key]: value }));
  }

  const savaryWeights = getWeightsForPaper(opts.savaryPaper);
  const coatingOn = opts.saCoating !== '없음';
  const parkOn    = opts.savaryPark !== '없음';
  const hyungOn   = opts.savaryHyung === '있음';
  const bubunOn   = opts.savaryBubun === '있음';
  const epoxyOn   = opts.savaryEpoxy === '있음';

  const dupGaeWeights   = getWeightsForPaper(opts.dupGaePaper);
  const dupGaeCoatingOn = opts.dupGaeCoating !== '없음';
  const dupGaeParkOn    = opts.dupGaePark !== '없음';
  const dupGaeHyungOn   = opts.dupGaeHyung === '있음';
  const dupGaeBubunOn   = opts.dupGaeBubun === '있음';
  const dupGaeEpoxyOn   = opts.dupGaeEpoxy === '있음';

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
      <div className="bg-white rounded-xl shadow-2xl w-full max-w-2xl mx-4 max-h-[90vh] overflow-y-auto">

        {/* 헤더 */}
        <div className="flex items-center justify-between px-6 py-4 border-b">
          <h2 className="text-lg font-bold text-gray-800">하드커버 옵션 설정</h2>
          <button onClick={onCancel} className="text-gray-400 hover:text-gray-600 text-xl leading-none">✕</button>
        </div>

        <div className="px-6 py-5 space-y-6">

          {/* 덮개 유무 */}
          <Section title="덮개 유무">
            <RadioGroup
              name="hardDupGae"
              options={['없음', '있음']}
              value={opts.hardDupGae}
              onChange={(v) => set('hardDupGae', v as '없음' | '있음')}
            />
          </Section>

          {/* 덮개표지 상세 (덮개 유무=있음일 때만) — 일반 표지 폼과는 별개 필드 */}
          {opts.hardDupGae === '있음' && (
            <Section title="덮개표지 상세" indent>
              <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
                <Field label="용지">
                  <select
                    value={opts.dupGaePaper}
                    onChange={(e) => {
                      const p = e.target.value;
                      setOpts((prev) => ({
                        ...prev,
                        dupGaePaper: p,
                        dupGaeWeight: getWeightsForPaper(p)[0],
                      }));
                    }}
                    className="input"
                  >
                    {SAVARY_PAPER_OPTIONS.map((p) => (
                      <option key={p.value} value={p.value}>{p.display}</option>
                    ))}
                  </select>
                </Field>
                <Field label="평량">
                  <select value={opts.dupGaeWeight} onChange={(e) => set('dupGaeWeight', e.target.value)} className="input">
                    {dupGaeWeights.map((w) => <option key={w}>{w}</option>)}
                  </select>
                </Field>
                <Field label="인쇄도수">
                  <select value={opts.dupGaePrintColor} onChange={(e) => set('dupGaePrintColor', e.target.value)} className="input">
                    {SAVARY_PRINT_COLOR_OPTIONS.map((c) => <option key={c}>{c}</option>)}
                  </select>
                </Field>
              </div>

              <div className="flex flex-wrap gap-4 mt-4 mb-2">
                <label className="flex items-center gap-1.5 cursor-pointer text-sm">
                  <input type="checkbox" checked={dupGaeCoatingOn}
                    onChange={(e) => set('dupGaeCoating', e.target.checked ? '유광코팅' : '없음')}
                    className="accent-blue-600" />
                  코팅
                </label>
                <label className="flex items-center gap-1.5 cursor-pointer text-sm">
                  <input type="checkbox" checked={dupGaeParkOn}
                    onChange={(e) => set('dupGaePark', e.target.checked ? '금박' : '없음')}
                    className="accent-blue-600" />
                  박
                </label>
                <label className="flex items-center gap-1.5 cursor-pointer text-sm">
                  <input type="checkbox" checked={dupGaeHyungOn}
                    onChange={(e) => set('dupGaeHyung', e.target.checked ? '있음' : '없음')}
                    className="accent-blue-600" />
                  형압
                </label>
                <label className="flex items-center gap-1.5 cursor-pointer text-sm">
                  <input type="checkbox" checked={dupGaeEpoxyOn}
                    onChange={(e) => set('dupGaeEpoxy', e.target.checked ? '있음' : '없음')}
                    className="accent-blue-600" />
                  에폭시
                </label>
                <label className="flex items-center gap-1.5 cursor-pointer text-sm">
                  <input type="checkbox" checked={dupGaeBubunOn}
                    onChange={(e) => set('dupGaeBubun', e.target.checked ? '있음' : '없음')}
                    className="accent-blue-600" />
                  부분코팅
                </label>
              </div>

              {dupGaeCoatingOn && (
                <div className="ml-4 mb-3">
                  <p className="text-xs text-gray-500 mb-1">코팅 종류</p>
                  <RadioGroup
                    name="dupGaeCoating"
                    options={['유광코팅', '무광코팅']}
                    value={opts.dupGaeCoating}
                    onChange={(v) => set('dupGaeCoating', v)}
                  />
                </div>
              )}

              {dupGaeParkOn && (
                <div className="ml-4 mb-3 space-y-2">
                  <p className="text-xs text-gray-500 mb-1">박 종류</p>
                  <RadioGroup
                    name="dupGaePark"
                    options={PARK_OPTIONS}
                    value={opts.dupGaePark}
                    onChange={(v) => set('dupGaePark', v)}
                  />
                  <div className="flex gap-3 mt-2">
                    <Field label="가로(mm)">
                      <input type="number" min={0} value={opts.dupGaeParkGaRo}
                        onChange={(e) => set('dupGaeParkGaRo', e.target.value)} className="input w-24" />
                    </Field>
                    <Field label="세로(mm)">
                      <input type="number" min={0} value={opts.dupGaeParkSeRo}
                        onChange={(e) => set('dupGaeParkSeRo', e.target.value)} className="input w-24" />
                    </Field>
                  </div>
                </div>
              )}

              {dupGaeHyungOn && (
                <div className="ml-4 mb-3 flex gap-3">
                  <Field label="형압 가로(mm)">
                    <input type="number" min={0} value={opts.dupGaeHyungGaRo}
                      onChange={(e) => set('dupGaeHyungGaRo', e.target.value)} className="input w-24" />
                  </Field>
                  <Field label="형압 세로(mm)">
                    <input type="number" min={0} value={opts.dupGaeHyungSeRo}
                      onChange={(e) => set('dupGaeHyungSeRo', e.target.value)} className="input w-24" />
                  </Field>
                </div>
              )}
            </Section>
          )}

          {/* 양장 종류 */}
          <Section title="양장 종류">
            <RadioGroup
              name="kindOfHard"
              options={HARDCOVER_KIND_OPTIONS}
              value={opts.kindOfHard}
              onChange={(v) => set('kindOfHard', v)}
            />
          </Section>

          {/* 사바리 종류 */}
          <Section title="사바리 종류">
            <RadioGroup
              name="kindOfSavary"
              options={SAVARY_KIND_OPTIONS}
              value={opts.kindOfSavary}
              onChange={(v) => set('kindOfSavary', v as HardcoverOptions['kindOfSavary'])}
            />
          </Section>

          {/* 인쇄사바리 세부 */}
          {opts.kindOfSavary === '인쇄사바리' && (
            <Section title="인쇄사바리 상세" indent>
              <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
                <Field label="용지">
                  <select
                    value={opts.savaryPaper}
                    onChange={(e) => {
                      const p = e.target.value;
                      setOpts((prev) => ({
                        ...prev,
                        savaryPaper: p,
                        savaryWeight: getWeightsForPaper(p)[0],
                      }));
                    }}
                    className="input"
                  >
                    {SAVARY_PAPER_OPTIONS.map((p) => (
                      <option key={p.value} value={p.value}>{p.display}</option>
                    ))}
                  </select>
                </Field>
                <Field label="평량">
                  <select value={opts.savaryWeight} onChange={(e) => set('savaryWeight', e.target.value)} className="input">
                    {savaryWeights.map((w) => <option key={w}>{w}</option>)}
                  </select>
                </Field>
                <Field label="인쇄도수">
                  <select value={opts.savaryPrintColor} onChange={(e) => set('savaryPrintColor', e.target.value)} className="input">
                    {SAVARY_PRINT_COLOR_OPTIONS.map((c) => <option key={c}>{c}</option>)}
                  </select>
                </Field>
              </div>
            </Section>
          )}

          {/* 지사바리 색상 */}
          {opts.kindOfSavary === '지사바리' && (
            <Section title="지크로스 색상" indent>
              <RadioGroup name="jiVal" options={SAVARY_COLOR_OPTIONS} value={opts.jiVal} onChange={(v) => set('jiVal', v)} wrap />
            </Section>
          )}

          {/* 천사바리 색상 */}
          {opts.kindOfSavary === '천사바리' && (
            <Section title="천크로스 색상" indent>
              <RadioGroup name="chonVal" options={SAVARY_COLOR_OPTIONS} value={opts.chonVal} onChange={(v) => set('chonVal', v)} wrap />
            </Section>
          )}

          {/* 후가공 — 인쇄사바리 자체 후가공만 지원(지/천사바리는 재료비만 계산되어 엔진이 후가공 필드를 읽지 않음) */}
          {opts.kindOfSavary === '인쇄사바리' && (
            <Section title="후가공">
              <div className="flex flex-wrap gap-4 mb-4">
                {/* 코팅 */}
                <label className="flex items-center gap-1.5 cursor-pointer text-sm">
                  <input type="checkbox" checked={coatingOn}
                    onChange={(e) => set('saCoating', e.target.checked ? '유광코팅' : '없음')}
                    className="accent-blue-600" />
                  코팅
                </label>
                {/* 박 */}
                <label className="flex items-center gap-1.5 cursor-pointer text-sm">
                  <input type="checkbox" checked={parkOn}
                    onChange={(e) => set('savaryPark', e.target.checked ? '금박' : '없음')}
                    className="accent-blue-600" />
                  박
                </label>
                {/* 형압 */}
                <label className="flex items-center gap-1.5 cursor-pointer text-sm">
                  <input type="checkbox" checked={hyungOn}
                    onChange={(e) => set('savaryHyung', e.target.checked ? '있음' : '없음')}
                    className="accent-blue-600" />
                  형압
                </label>
                {/* 에폭시 */}
                <label className="flex items-center gap-1.5 cursor-pointer text-sm">
                  <input type="checkbox" checked={epoxyOn}
                    onChange={(e) => set('savaryEpoxy', e.target.checked ? '있음' : '없음')}
                    className="accent-blue-600" />
                  에폭시
                </label>
                {/* 부분코팅 */}
                <label className="flex items-center gap-1.5 cursor-pointer text-sm">
                  <input type="checkbox" checked={bubunOn}
                    onChange={(e) => set('savaryBubun', e.target.checked ? '있음' : '없음')}
                    className="accent-blue-600" />
                  부분코팅
                </label>
              </div>

              {/* 코팅 종류 */}
              {coatingOn && (
                <div className="ml-4 mb-3">
                  <p className="text-xs text-gray-500 mb-1">코팅 종류</p>
                  <RadioGroup
                    name="saCoating"
                    options={['유광코팅', '무광코팅']}
                    value={opts.saCoating}
                    onChange={(v) => set('saCoating', v)}
                  />
                </div>
              )}

              {/* 박 종류 */}
              {parkOn && (
                <div className="ml-4 mb-3 space-y-2">
                  <p className="text-xs text-gray-500 mb-1">박 종류</p>
                  <RadioGroup
                    name="savaryPark"
                    options={PARK_OPTIONS}
                    value={opts.savaryPark}
                    onChange={(v) => set('savaryPark', v)}
                  />
                  <div className="flex gap-3 mt-2">
                    <Field label="가로(mm)">
                      <input type="number" min={0} value={opts.savaryParkGaRo}
                        onChange={(e) => set('savaryParkGaRo', e.target.value)} className="input w-24" />
                    </Field>
                    <Field label="세로(mm)">
                      <input type="number" min={0} value={opts.savaryParkSeRo}
                        onChange={(e) => set('savaryParkSeRo', e.target.value)} className="input w-24" />
                    </Field>
                  </div>
                </div>
              )}

              {/* 형압 치수 */}
              {hyungOn && (
                <div className="ml-4 mb-3 flex gap-3">
                  <Field label="형압 가로(mm)">
                    <input type="number" min={0} value={opts.savaryHyungGaRo}
                      onChange={(e) => set('savaryHyungGaRo', e.target.value)} className="input w-24" />
                  </Field>
                  <Field label="형압 세로(mm)">
                    <input type="number" min={0} value={opts.savaryHyungSeRo}
                      onChange={(e) => set('savaryHyungSeRo', e.target.value)} className="input w-24" />
                  </Field>
                </div>
              )}
            </Section>
          )}

        </div>

        {/* 하단 버튼 */}
        <div className="flex gap-3 px-6 py-4 border-t bg-gray-50 rounded-b-xl justify-end">
          <button type="button" onClick={onCancel}
            className="px-5 py-2 border border-gray-300 rounded-lg text-sm text-gray-600 hover:bg-gray-100 transition">
            취소
          </button>
          <button type="button" onClick={() => onConfirm(opts)}
            className="px-5 py-2 bg-blue-600 text-white rounded-lg text-sm font-semibold hover:bg-blue-700 transition">
            확인
          </button>
        </div>
      </div>
    </div>
  );
}

function Section({ title, indent = false, children }: { title: string; indent?: boolean; children: React.ReactNode }) {
  return (
    <div className={indent ? 'ml-4 pl-4 border-l-2 border-blue-200' : ''}>
      <p className="text-sm font-semibold text-gray-700 mb-2">{title}</p>
      {children}
    </div>
  );
}

function Field({ label, children }: { label: string; children: React.ReactNode }) {
  return (
    <div>
      <label className="block text-xs text-gray-500 mb-1">{label}</label>
      {children}
    </div>
  );
}

function RadioGroup({ name, options, value, onChange, wrap = false }: {
  name: string; options: readonly string[]; value: string; onChange: (v: string) => void; wrap?: boolean;
}) {
  return (
    <div className={`flex ${wrap ? 'flex-wrap' : ''} gap-x-5 gap-y-2`}>
      {options.map((opt) => (
        <label key={opt} className="flex items-center gap-1.5 text-sm cursor-pointer">
          <input type="radio" name={name} value={opt} checked={value === opt}
            onChange={() => onChange(opt)} className="accent-blue-600" />
          {opt}
        </label>
      ))}
    </div>
  );
}
