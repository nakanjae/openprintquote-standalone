import type { EstimateFormData } from '@/types/estimate';
import { hasMeunj, hasBon2 } from '@/types/estimate';

/**
 * 카테고리별 계산에 필요한 필드만 서버로 전송.
 * 관계없는 필드는 '없음' / 0 / '' 로 초기화하여 Java 계산 오염 방지.
 *
 * [카테고리별 사용 필드 — MakeCalc.java 분석 기준]
 * book    : 표지 + 면지? + 본문1 + 본문2? + 제본 + 후가공 + 하드커버?
 * cada    : 표지(coverCheck에 따라) + 본문1 + 제본(cada전용) + 후가공
 * digBook : 표지 + 면지? + 본문1 — 디지털 단가, 제본 별도
 * masBook : 표지 + 면지? + 본문1 — 마스타 단가, 제본 별도
 * pam     : 낱장(표지 계산) + 후가공(오시·미싱·접지 포함) — 본문/제본 없음
 * digPam  : 낱장(표지 계산) — 본문/제본/후가공 없음
 */
export function buildApiSpec(form: EstimateFormData): Record<string, unknown> {
  const cat = form.category;
  const pp  = form.coverPostProcess;
  const hc  = form.hardcover;

  const isBook      = cat === 'book';
  const isCada      = cat === 'cada';
  const isDigBook   = cat === 'digBook';
  const isDigRotary = cat === 'digRotary';
  const isMasBook   = cat === 'masBook';
  const isPam       = cat === 'pam';
  const isDigPam    = cat === 'digPam';

  const isSheet   = isPam || isDigPam;           // 낱장류 — 제본/본문 없음
  const hasMyun   = hasMeunj(form.bookVar);      // 면지 사용 여부
  const hasBon2_  = hasBon2(form.bookVar);       // 본문2 사용 여부
  const isHard    = form.bindVal === '하드커버';

  // ── 공통 ────────────────────────────────────────────────
  const base = {
    category:    cat,
    title:       form.title,
    size:        form.size,
    busu:        form.busu,
    bindVal:     isSheet ? '' : form.bindVal,
    bookVar:     isSheet ? '' : form.bookVar,
    outPut:      form.outPut,
    estCompany:  form.estCompany,
    estAddress:  form.estAddress,
    estDate:     form.estDate,
    estReceiver: form.estReceiver,
    estType:     'est2',   // 날짜·수취인을 spec에서 읽는 모드
  };

  // ── 표지 (모든 카테고리 사용) ────────────────────────────
  const cover = {
    coverCheck:       isCada ? form.coverCheck : false,
    coverPaper:       form.coverPaper,
    coverWeight:      form.coverWeight,
    coverPrintColor:  form.coverPrintColor,
    coverPrintMethod: form.coverPrintMethod,
    coverNalGae:      isSheet ? '없음' : form.coverNalGae,
  };

  // ── 표지 후가공 ──────────────────────────────────────────
  // digPam: 후가공 전체 없음 / 그 외 전체 지원
  const noHu = isDigPam;
  const hu = {
    coatingYn: noHu ? '없음' : (pp?.coatingYn  ?? '없음'),
    coating:   noHu ? '없음' : (pp?.coating    ?? '없음'),
    osi:       noHu ? '없음' : (pp?.osi        ?? '없음'),
    missing:   noHu ? '없음' : (pp?.missing    ?? '없음'),
    epoxy:     noHu ? '없음' : (pp?.epoxy      ?? '없음'),
    bubun:     noHu ? '없음' : (pp?.bubun      ?? '없음'),
    jepCheck:  noHu ? '없음' : (pp?.jepCheck   ?? '없음'),
    jepVal:    noHu ? ''     : (pp?.jepVal     ?? ''),
    park:      noHu ? '없음' : (pp?.park       ?? '없음'),
    parkGaRo:  noHu ? 0      : (pp?.parkGaRo   ? Number(pp.parkGaRo)    : 0),
    parkSeRo:  noHu ? 0      : (pp?.parkSeRo   ? Number(pp.parkSeRo)    : 0),
    hyungAp:   noHu ? '없음' : (pp?.hyungAp    ?? '없음'),
    hyungApGaRo: noHu ? 0 : (pp?.hyungApGaRo ? Number(pp.hyungApGaRo) : 0),
    hyungApSeRo: noHu ? 0 : (pp?.hyungApSeRo ? Number(pp.hyungApSeRo) : 0),
  };

  // ── 면지 (book·digBook·masBook 중 bookVar에 면지 포함 시) ──
  // 빈 문자열 용지명은 Java PrintCost에서 prop 조회 후 null.trim() NPE 발생
  // → 미사용 시에도 유효한 용지 기본값 유지 (bon2Page=0이므로 계산 결과 0)
  const myun = (isBook || isDigBook || isDigRotary || isMasBook) && hasMyun ? {
    myunPaper:      form.myunPaper      || '아트',
    myunWeight:     form.myunWeight     || '100g',
    myunPrintColor: form.myunPrintColor || '인쇄없음',
  } : {
    myunPaper:      form.myunPaper      || '아트',
    myunWeight:     form.myunWeight     || '100g',
    myunPrintColor: '인쇄없음',
  };

  // ── 본문1 (낱장류 제외 모두 사용) ────────────────────────
  const bon1 = !isSheet ? {
    bon1Page:        form.bon1Page,
    bon1Paper:       form.bon1Paper,
    bon1Weight:      form.bon1Weight,
    bon1PrintColor:  form.bon1PrintColor,
    bon1PrintMethod: form.bon1PrintMethod,
  } : {
    bon1Page:        0,
    bon1Paper:       '아트',
    bon1Weight:      '100g',
    bon1PrintColor:  '인쇄없음',
    bon1PrintMethod: '일반인쇄',
  };

  // ── 본문2 (book 중 bookVar에 본문2 포함 시만) ────────────
  // 빈 문자열 용지명은 Java에서 NPE 유발 → 미사용 시에도 기본 유효값 유지
  const bon2 = isBook && hasBon2_ ? {
    bon2Page:        form.bon2Page,
    bon2Paper:       form.bon2Paper       || '아트',
    bon2Weight:      form.bon2Weight      || '100g',
    bon2PrintColor:  form.bon2PrintColor  || '인쇄없음',
    bon2PrintMethod: form.bon2PrintMethod || '일반인쇄',
  } : {
    bon2Page:        0,
    bon2Paper:       form.bon2Paper       || '아트',
    bon2Weight:      form.bon2Weight      || '100g',
    bon2PrintColor:  '인쇄없음',
    bon2PrintMethod: '일반인쇄',
  };

  // ── 하드커버 (book 중 bindVal === '하드커버' 시만) ────────
  const hard = isBook && isHard && hc ? {
    hardDupGae:       hc.hardDupGae,
    kindOfHard:       hc.kindOfHard,
    kindOfSavary:     hc.kindOfSavary,
    saCoating:        hc.saCoating,
    savaryPark:       hc.savaryPark,
    savaryParkGaRo:   hc.savaryParkGaRo ? Number(hc.savaryParkGaRo) : 0,
    savaryParkSeRo:   hc.savaryParkSeRo ? Number(hc.savaryParkSeRo) : 0,
    savaryHyung:      hc.savaryHyung,
    savaryHyungGaRo:  hc.savaryHyungGaRo ? Number(hc.savaryHyungGaRo) : 0,
    savaryHyungSeRo:  hc.savaryHyungSeRo ? Number(hc.savaryHyungSeRo) : 0,
    savaryBubun:      hc.savaryBubun,
    savaryEpoxy:      hc.savaryEpoxy,
    savaryPaper:      hc.savaryPaper,
    savaryWeight:     hc.savaryWeight,
    savaryPrintColor: hc.savaryPrintColor,
    savaryBulColor:   hc.savaryBulColor,
    jiVal:            hc.jiVal,
    chonVal:          hc.chonVal,
    dupGaePaper:      hc.dupGaePaper,
    dupGaeWeight:     hc.dupGaeWeight,
    dupGaePrintColor: hc.dupGaePrintColor,
    dupGaeCoating:    hc.dupGaeCoating,
    dupGaePark:       hc.dupGaePark,
    dupGaeParkGaRo:   hc.dupGaeParkGaRo ? Number(hc.dupGaeParkGaRo) : 0,
    dupGaeParkSeRo:   hc.dupGaeParkSeRo ? Number(hc.dupGaeParkSeRo) : 0,
    dupGaeHyung:      hc.dupGaeHyung,
    dupGaeHyungGaRo:  hc.dupGaeHyungGaRo ? Number(hc.dupGaeHyungGaRo) : 0,
    dupGaeHyungSeRo:  hc.dupGaeHyungSeRo ? Number(hc.dupGaeHyungSeRo) : 0,
    dupGaeBubun:      hc.dupGaeBubun,
    dupGaeEpoxy:      hc.dupGaeEpoxy,
  } : {
    hardDupGae:       '없음',
    kindOfHard:       '',
    kindOfSavary:     '',
    saCoating:        '없음',
    savaryPark:       '없음',
    savaryParkGaRo:   0,
    savaryParkSeRo:   0,
    savaryHyung:      '없음',
    savaryHyungGaRo:  0,
    savaryHyungSeRo:  0,
    savaryBubun:      '없음',
    savaryEpoxy:      '없음',
    savaryPaper:      '',
    savaryWeight:     '',
    savaryPrintColor: '',
    savaryBulColor:   '',
    jiVal:            '',
    chonVal:          '',
    dupGaePaper:      '',
    dupGaeWeight:     '',
    dupGaePrintColor: '',
    dupGaeCoating:    '없음',
    dupGaePark:       '없음',
    dupGaeParkGaRo:   0,
    dupGaeParkSeRo:   0,
    dupGaeHyung:      '없음',
    dupGaeHyungGaRo:  0,
    dupGaeHyungSeRo:  0,
    dupGaeBubun:      '없음',
    dupGaeEpoxy:      '없음',
  };

  return { ...base, ...cover, ...hu, ...myun, ...bon1, ...bon2, ...hard };
}

export const SPEC_ISSUES = [
  { severity: '🔵 정보', field: '인쇄도수 흑백',
    desc: '양면흑백/단면흑백 선택 시 Java 측 계산 로직 확인 필요 (칼라 단가로 계산되는지 별도 로직인지)' },
];
