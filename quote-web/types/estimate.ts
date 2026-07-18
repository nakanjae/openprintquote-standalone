import type { Catalog } from '@/lib/api';

export type Category = 'book' | 'cada' | 'digBook' | 'masBook' | 'pam' | 'digPam' | 'digRotary';

export interface EstimateFormData {
  category: Category;
  title: string;
  busu: number;
  size: string;
  bindVal: string;
  outPut: string;
  bookVar: string;
  estDate: string;
  estReceiver: string;
  estCompany: string;
  estAddress: string;
  // 표지
  coverPaper: string;
  coverWeight: string;
  coverPrintColor: string;
  coverPrintMethod: string;       // '일반인쇄' | 'UV인쇄'
  coverNalGae: string;            // '없음' | '있음'
  coverCheck: boolean;            // cada: 표지·본문 동일 여부
  coverPostProcess?: CoverPostProcess;
  // 면지 (bookVar에 '면지' 포함 시)
  myunPaper: string;
  myunWeight: string;
  myunPrintColor: string;
  // 본문1
  bon1Paper: string;
  bon1Weight: string;
  bon1PrintColor: string;
  bon1PrintMethod: string;        // '일반인쇄' | 'UV인쇄'
  bon1Page: number;
  // 본문2 (bookVar에 '본문2' 포함 시)
  bon2Paper: string;
  bon2Weight: string;
  bon2PrintColor: string;
  bon2PrintMethod: string;        // '일반인쇄' | 'UV인쇄'
  bon2Page: number;
  // 하드커버
  hardcover?: HardcoverOptions;
}

/** bookVar 값이 면지 포함 구성인지 여부 */
export function hasMeunj(bookVar: string): boolean {
  return bookVar.includes('면지');
}

/** bookVar 값이 본문2 포함 구성인지 여부 */
export function hasBon2(bookVar: string): boolean {
  return bookVar.includes('본문2');
}

// ─── 하드커버 옵션 (Java Spec 필드명·값 일치) ─────────────────

export interface HardcoverOptions {
  hardDupGae: '없음' | '있음';
  kindOfHard: string;
  kindOfSavary: '인쇄사바리' | '지사바리' | '천사바리';
  // 인쇄사바리
  savaryPaper: string;
  savaryWeight: string;
  savaryPrintColor: string;
  savaryBulColor: string;
  // 지/천사바리 색상
  jiVal: string;
  chonVal: string;
  // 후가공 — Java: string '없음'/'있음' 또는 종류값
  saCoating: string;          // '없음' | '유광코팅' | '무광코팅'
  savaryPark: string;         // '없음' | '금박' | '은박' | '청박' | '먹박'
  savaryParkGaRo: string;
  savaryParkSeRo: string;
  savaryHyung: string;        // '없음' | '있음'
  savaryHyungGaRo: string;
  savaryHyungSeRo: string;
  savaryBubun: string;        // '없음' | '있음'
  savaryEpoxy: string;        // '없음' | '있음'
  // 덮개(재킷) 자체 표지 (hardDupGae='있음'일 때만 사용 — 일반 coverPaper와는 별개)
  dupGaePaper: string;
  dupGaeWeight: string;
  dupGaePrintColor: string;
  // 덮개 후가공 — Java: string '없음'/'있음' 또는 종류값
  dupGaeCoating: string;       // '없음' | '유광코팅' | '무광코팅'
  dupGaePark: string;          // '없음' | '금박' | '은박' | '청박' | '먹박'
  dupGaeParkGaRo: string;
  dupGaeParkSeRo: string;
  dupGaeHyung: string;         // '없음' | '있음'
  dupGaeHyungGaRo: string;
  dupGaeHyungSeRo: string;
  dupGaeBubun: string;         // '없음' | '있음'
  dupGaeEpoxy: string;         // '없음' | '있음'
}

// ─── 표지 후가공 (Java Spec 필드값과 일치) ────────────────────────

export interface CoverPostProcess {
  coating: string;      // '없음' | '단면유광' | '양면유광' | ...
  coatingYn: string;    // '없음' | '있음'
  osi: string;          // '없음' | '있음'
  missing: string;      // '없음' | '있음'
  epoxy: string;        // '없음' | '있음'
  bubun: string;        // '없음' | '있음'
  jepCheck: string;     // '없음' | '있음'
  jepVal: string;
  // 박
  park: string;         // '없음' | '금박' | '은박' | '청박' | '먹박'
  parkGaRo: string;
  parkSeRo: string;
  // 형압
  hyungAp: string;      // '없음' | '있음'
  hyungApGaRo: string;
  hyungApSeRo: string;
}

export interface PaperOption {
  display: string;
  value: string;
}

// ─────────────────────────────────────────────────────────────────
// 아래 값들은 전부 quote-standalone 서버의 GET /api/v1/catalog가 원본(source of truth)이다.
// 이 파일의 값은 (1) 서버 응답이 도착하기 전까지의 초기값, (2) 카탈로그 fetch가 실패했을 때의
// 폴백값으로만 쓰인다 — 하드코딩을 다시 늘리는 게 아니라 "서버가 안 켜져 있어도 데모가 완전히
// 멈추지는 않게" 하는 안전망이다. 실제 값 갱신은 loadCatalogFromServer()가 담당한다.
// ─────────────────────────────────────────────────────────────────

export let CATEGORY_LABELS: Record<Category, string> = {
  book: '옵셋 서적·카달로그',
  cada: '카다로그',
  digBook: '디지탈 서적',
  masBook: '마스타 서적',
  pam: '옵셋 포스터·팜플렛',
  digPam: '디지탈 낱장',
  digRotary: '디지탈 윤전인쇄',
};

export let SIZE_OPTIONS: Record<string, string[]> = {
  book: ['A4', 'A5', 'B4', 'B5'],
  cada: ['A4', 'A5', 'B4', 'B5'],
  digBook: ['A4', 'A5', 'B4', 'B5'],
  masBook: ['A4', 'A5', 'B4', 'B5'],
  pam: ['국16절(A5)', '국8절(A4)', '국3절', '국2절(A2)', '국전지(A1)', '4*6 4절(B3)'],
  digPam: ['A3', 'A4', 'A5', 'B4', 'B5'],
  digRotary: ['A4', 'A5', 'B4', 'B5'],
};

export let BIND_OPTIONS: Record<string, string[]> = {
  book: ['무선(좌철)', '무선(상철)', '하드커버'],
  cada: ['중철(좌철)', '중철(상철)', '무선(좌철)', '무선(상철)', '하드커버'],
  digBook: ['중철(좌철)', '무선(좌철)'],
  masBook: ['무선(좌철)'],
  pam: [],
  digPam: [],
  digRotary: ['중철(좌철)', '무선(좌철)'],
};

export let BOOK_VAR_OPTIONS: Record<string, string[]> = {
  book: ['표지+본문', '표지+면지+본문', '표지+본문1+본문2', '표지+면지+본문1+본문2'],
  cada: ['표지+본문', '표지+면지+본문'],
  digBook: ['표지+본문'],
  masBook: ['표지+면지+본문', '표지+면지+본문+간지'],
  pam: [],
  digPam: [],
  digRotary: ['표지+본문'],
};

export let COVER_PAPER_OPTIONS: PaperOption[] = [
  { display: '아트지', value: '아트' },
  { display: '스노우', value: '스노우' },
  { display: '모조지', value: '백상지' },
  { display: '미색모조지', value: '모조' },
  { display: '뉴플러스미색', value: '뉴플러스미색' },
  { display: '뉴플러스', value: '뉴플러스' },
  { display: '매트', value: '매트' },
  { display: '매트지내추럴', value: '매트지내추럴' },
  { display: '랑데뷰', value: '랑데뷰' },
  { display: '몽블랑', value: '몽블랑' },
  { display: '아르떼', value: '아르떼' },
  { display: '앙상블', value: '앙상블' },
];

export let BON1_PAPER_OPTIONS: PaperOption[] = [...COVER_PAPER_OPTIONS];

export const DIG_ROTARY_PAPER_OPTIONS: PaperOption[] = [
  { display: '뉴플러스',     value: '뉴플러스' },
  { display: '뉴플러스미색', value: '뉴플러스미색' },
  { display: '매트',         value: '매트' },
  { display: '매트지내추럴', value: '매트지내추럴' },
];

const W_ART      = ['100g','120g','150g','180g','200g','250g','300g'];
const W_SNOW     = ['100g','120g','150g','200g','250g','300g'];
const W_BAKSANG  = ['70g','80g','100g','120g','150g','220g','260g'];
const W_MOZO     = ['70g','80g','100g','120g','220g'];
const W_NEWPLUS  = ['70g','80g','100g','120g'];
const W_NEWPLUS_Y = ['70g','80g','100g'];
const W_MAT      = ['70g','80g','90g','100g'];
const W_MAT_N    = ['70g','80g','90g','100g'];
const W_RANGDEBU = ['105g','130g','160g','190g','210g','240g'];
const W_MONGBULRANG = ['90g','100g','130g','160g','190g','210g','240g'];
const W_ARTTE    = ['105g','130g','160g','190g','210g','230g'];
const W_ANGSANG  = ['90g','100g','130g','160g','190g','210g','260g'];

export let PAPER_WEIGHT_MAP: Record<string, string[]> = {
  '아트':         W_ART,
  '스노우':       W_SNOW,
  '백상지':       W_BAKSANG,
  '모조':         W_MOZO,
  '뉴플러스':     W_NEWPLUS,
  '뉴플러스미색': W_NEWPLUS_Y,
  '매트':         W_MAT,
  '매트지내추럴': W_MAT_N,
  '랑데뷰':       W_RANGDEBU,
  '몽블랑':       W_MONGBULRANG,
  '아르떼':       W_ARTTE,
  '앙상블':       W_ANGSANG,
};

export function getWeightsForPaper(paperValue: string): string[] {
  return PAPER_WEIGHT_MAP[paperValue] ?? W_ART;
}

/** 면지 전용: 100g~180g 범위 중량만 반환 */
export function getMyunjWeightsForPaper(paperValue: string): string[] {
  return getWeightsForPaper(paperValue).filter((w) => {
    const g = parseInt(w, 10);
    return g >= 100 && g <= 180;
  });
}

// ─── 인쇄도수 옵션 (Java BkCon 값과 일치) ────────────────────────
export let COLOR_OPTIONS: readonly string[]      = ['양면8도(4/4)', '단면4도'];
export let COLOR_OPTIONS_PAM: readonly string[]  = ['양면8도(4/4)', '단면4도', '양면흑백', '단면흑백'];
export let COLOR_OPTIONS_MYUN: readonly string[] = ['인쇄없음', '양면8도(4/4)', '단면4도'];
// 하드커버 사바리(인쇄사바리)·덮개 인쇄도수 — 별도 제한 옵션
export let SAVARY_PRINT_COLOR_OPTIONS: readonly string[] = ['단면4도', '단면1도'];

// 인쇄방법
export let PRINT_METHOD_OPTIONS: readonly string[] = ['일반인쇄', 'UV인쇄'];

export let COATING_OPTIONS: string[] = ['없음', '유광코팅', '무광코팅', 'UV코팅', '에폭시'];

export const DEFAULT_COVER_POST_FALLBACK: CoverPostProcess = {
  coating: '없음', coatingYn: '없음',
  osi: '없음', missing: '없음', epoxy: '없음', bubun: '없음',
  jepCheck: '없음', jepVal: '(4p)2단 접지',
  park: '없음', parkGaRo: '', parkSeRo: '',
  hyungAp: '없음', hyungApGaRo: '', hyungApSeRo: '',
};
export let DEFAULT_COVER_POST: CoverPostProcess = { ...DEFAULT_COVER_POST_FALLBACK };

export let PARK_OPTIONS: readonly string[] = ['금박', '은박', '청박', '먹박'];

export let COATING_TYPE_OPTIONS: readonly string[] = [
  '단면유광', '양면유광', '단면무광', '양면무광', '단면UV', '양면UV',
];

export let JEP_OPTIONS: readonly string[] = [
  '(4p)2단 접지', '(6p)3단 접지', '(6p)3단 N접지',
  '(8p)4단 대문접지', '(8p)4단 병풍접지', '(8p)십자접지',
  '(10p)5단 감아접지', '(10p)5단 병풍접지', '(12p)6단 감아접지',
  '(12p)6단 병풍접지', '(14p)7단 병풍접지', '(16p)8단 병풍접지',
];

export let SAVARY_PAPER_OPTIONS: PaperOption[] = [
  { display: '아트지', value: '아트' },
  { display: '스노우', value: '스노우' },
  { display: '랑데뷰', value: '랑데뷰' },
  { display: '몽블랑', value: '몽블랑' },
];

export let SAVARY_COLOR_OPTIONS: string[] = ['청색','백색','크림색','황색','밤색','남색','진곤색','흑색','쥐색','주홍색'];

export let HARDCOVER_KIND_OPTIONS: string[] = ['둥근양장+아지노제본', '각양장+아지노제본', '둥근양장+사철제본', '각양장+사철제본'];
export let SAVARY_KIND_OPTIONS: string[] = ['인쇄사바리', '지사바리', '천사바리'];

export const DEFAULT_HARDCOVER_FALLBACK: HardcoverOptions = {
  hardDupGae: '없음',
  kindOfHard: '둥근양장+아지노제본',
  kindOfSavary: '인쇄사바리',
  savaryPaper: '아트',
  savaryWeight: '100g',
  savaryPrintColor: '단면4도',
  savaryBulColor: '',
  jiVal: '청색',
  chonVal: '청색',
  saCoating: '없음',
  savaryPark: '없음',
  savaryParkGaRo: '',
  savaryParkSeRo: '',
  savaryHyung: '없음',
  savaryHyungGaRo: '',
  savaryHyungSeRo: '',
  savaryBubun: '없음',
  savaryEpoxy: '없음',
  dupGaePaper: '아트',
  dupGaeWeight: '100g',
  dupGaePrintColor: '단면4도',
  dupGaeCoating: '없음',
  dupGaePark: '없음',
  dupGaeParkGaRo: '',
  dupGaeParkSeRo: '',
  dupGaeHyung: '없음',
  dupGaeHyungGaRo: '',
  dupGaeHyungSeRo: '',
  dupGaeBubun: '없음',
  dupGaeEpoxy: '없음',
};
export let DEFAULT_HARDCOVER: HardcoverOptions = { ...DEFAULT_HARDCOVER_FALLBACK };

// ─────────────────────────────────────────────────────────────────
// 카탈로그 로더 — 서버(GET /api/catalog, 내부적으로 quote-standalone의
// GET /api/v1/catalog를 프록시)에서 실제 값을 받아 위 export let 값들을 갱신한다.
// ESM의 라이브 바인딩 덕분에, 이 함수가 재할당한 값은 이미
// `import { BIND_OPTIONS } from '@/types/estimate'`로 참조 중인 다른 컴포넌트에도
// 그대로 반영된다 — 단, 컴포넌트가 이 값을 useState 초기값 등으로 이미 "복사"해서 쓴
// 뒤라면 그 복사본은 갱신되지 않으므로, 반드시 이 함수가 끝난 뒤에 폼을 마운트해야 한다
// (EstimatePageContent의 로딩 게이트 참고).
// ─────────────────────────────────────────────────────────────────

let catalogPromise: Promise<void> | null = null;

/** 카탈로그를 서버에서 한 번만 받아온다(중복 호출해도 fetch는 한 번만 나감). */
export function ensureCatalogLoaded(): Promise<void> {
  if (!catalogPromise) {
    catalogPromise = fetch('/api/catalog')
      .then((res) => {
        if (!res.ok) throw new Error(`카탈로그 조회 실패: ${res.status}`);
        return res.json() as Promise<Partial<Catalog>>;
      })
      .then((c) => applyCatalog(c))
      .catch((e) => {
        // 실패해도 위 폴백값으로 계속 동작한다 — 카탈로그 서버 오류가 폼 자체를 막지 않도록.
        console.warn('카탈로그 조회 실패, 기본값으로 계속 진행:', e);
        catalogPromise = null; // 다음 호출에서 재시도 가능하게
      });
  }
  return catalogPromise;
}

function applyCatalog(c: Partial<Catalog>) {
  if (c.categoryLabels) CATEGORY_LABELS = c.categoryLabels as Record<Category, string>;
  if (c.sizeOptions) SIZE_OPTIONS = c.sizeOptions as Record<string, string[]>;
  if (c.bindOptions) BIND_OPTIONS = c.bindOptions as Record<string, string[]>;
  if (c.bookVarOptions) BOOK_VAR_OPTIONS = c.bookVarOptions as Record<string, string[]>;
  if (c.coverPaperOptions) COVER_PAPER_OPTIONS = c.coverPaperOptions as PaperOption[];
  if (c.bon1PaperOptions) BON1_PAPER_OPTIONS = c.bon1PaperOptions as PaperOption[];
  if (c.paperWeightMap) PAPER_WEIGHT_MAP = c.paperWeightMap as Record<string, string[]>;
  if (c.colorOptions) COLOR_OPTIONS = c.colorOptions as string[];
  if (c.colorOptionsPam) COLOR_OPTIONS_PAM = c.colorOptionsPam as string[];
  if (c.colorOptionsMyun) COLOR_OPTIONS_MYUN = c.colorOptionsMyun as string[];
  if (c.savaryPrintColorOptions) SAVARY_PRINT_COLOR_OPTIONS = c.savaryPrintColorOptions as string[];
  if (c.printMethodOptions) PRINT_METHOD_OPTIONS = c.printMethodOptions as string[];
  if (c.coatingOptions) COATING_OPTIONS = c.coatingOptions as string[];
  if (c.coatingTypeOptions) COATING_TYPE_OPTIONS = c.coatingTypeOptions as string[];
  if (c.jepOptions) JEP_OPTIONS = c.jepOptions as string[];
  if (c.parkOptions) PARK_OPTIONS = c.parkOptions as string[];
  if (c.savaryPaperOptions) SAVARY_PAPER_OPTIONS = c.savaryPaperOptions as PaperOption[];
  if (c.savaryColorOptions) SAVARY_COLOR_OPTIONS = c.savaryColorOptions as string[];
  if (c.hardcoverKindOptions) HARDCOVER_KIND_OPTIONS = c.hardcoverKindOptions as string[];
  if (c.savaryKindOptions) SAVARY_KIND_OPTIONS = c.savaryKindOptions as string[];
  if (c.defaultCoverPost) DEFAULT_COVER_POST = c.defaultCoverPost as CoverPostProcess;
  if (c.defaultHardcover) DEFAULT_HARDCOVER = c.defaultHardcover as HardcoverOptions;
}
