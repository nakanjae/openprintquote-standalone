export type Category = 'book' | 'cada' | 'digBook' | 'masBook' | 'pam' | 'digPam';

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

export const DEFAULT_HARDCOVER: HardcoverOptions = {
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

export const SAVARY_PAPER_OPTIONS: PaperOption[] = [
  { display: '아트지', value: '아트' },
  { display: '스노우', value: '스노우' },
  { display: '랑데뷰', value: '랑데뷰' },
  { display: '몽블랑', value: '몽블랑' },
];

export const SAVARY_COLOR_OPTIONS = ['청색','백색','크림색','황색','밤색','남색','진곤색','흑색','쥐색','주홍색'];

export const CATEGORY_LABELS: Record<Category, string> = {
  book: '옵셋 서적·카달로그',
  cada: '카다로그',
  digBook: '디지탈 서적',
  masBook: '마스타 서적',
  pam: '옵셋 포스터·팜플렛',
  digPam: '디지탈 낱장',
};

export const SIZE_OPTIONS: Record<string, string[]> = {
  book: ['A4', 'A5', 'B4', 'B5'],
  cada: ['A4', 'A5', 'B4', 'B5'],
  digBook: ['A4', 'A5', 'B4', 'B5'],
  masBook: ['A4', 'A5', 'B4', 'B5'],
  pam: ['국16절(A5)', '국8절(A4)', '국3절', '국2절(A2)', '국전지(A1)', '4*6 4절(B3)'],
  digPam: ['A3', 'A4', 'A5', 'B4', 'B5'],
};

export const BIND_OPTIONS: Record<string, string[]> = {
  book: ['무선(좌철)', '무선(상철)', '하드커버'],
  cada: ['중철(좌철)', '중철(상철)', '무선(좌철)', '무선(상철)', '하드커버'],
  digBook: ['중철(좌철)', '무선(좌철)'],
  masBook: ['무선(좌철)'],
  pam: [],
  digPam: [],
};

export const BOOK_VAR_OPTIONS: Record<string, string[]> = {
  book: ['표지+본문', '표지+면지+본문', '표지+본문1+본문2', '표지+면지+본문1+본문2'],
  cada: ['표지+본문', '표지+면지+본문'],
  digBook: ['표지+본문'], // digitalTotal()이 면지·본문2를 무조건 미지원 처리 — 옵션 자체를 안 준다
  masBook: ['표지+면지+본문', '표지+면지+본문+간지'],
  pam: [],
  digPam: [],
};

export interface PaperOption {
  display: string;
  value: string;
}

export const COVER_PAPER_OPTIONS: PaperOption[] = [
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

export const BON1_PAPER_OPTIONS: PaperOption[] = [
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

// 종이값(value) → 중량 목록 매핑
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

export const PAPER_WEIGHT_MAP: Record<string, string[]> = {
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
export const COLOR_OPTIONS        = ['양면8도(4/4)', '단면4도'] as const;
export const COLOR_OPTIONS_PAM    = ['양면8도(4/4)', '단면4도', '양면흑백', '단면흑백'] as const;
export const COLOR_OPTIONS_MYUN   = ['인쇄없음', '양면8도(4/4)', '단면4도'] as const;
// 하드커버 사바리(인쇄사바리)·덮개 인쇄도수 — 별도 제한 옵션
export const SAVARY_PRINT_COLOR_OPTIONS = ['단면4도', '단면1도'] as const;

// 인쇄방법
export const PRINT_METHOD_OPTIONS = ['일반인쇄', 'UV인쇄'] as const;

export const COATING_OPTIONS = ['없음', '유광코팅', '무광코팅', 'UV코팅', '에폭시'];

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

export const DEFAULT_COVER_POST: CoverPostProcess = {
  coating: '없음', coatingYn: '없음',
  osi: '없음', missing: '없음', epoxy: '없음', bubun: '없음',
  jepCheck: '없음', jepVal: '(4p)2단 접지',
  park: '없음', parkGaRo: '', parkSeRo: '',
  hyungAp: '없음', hyungApGaRo: '', hyungApSeRo: '',
};

export const PARK_OPTIONS = ['금박', '은박', '청박', '먹박'] as const;

export const COATING_TYPE_OPTIONS = [
  '단면유광', '양면유광', '단면무광', '양면무광', '단면UV', '양면UV',
] as const;

export const JEP_OPTIONS = [
  '(4p)2단 접지', '(6p)3단 접지', '(6p)3단 N접지',
  '(8p)4단 대문접지', '(8p)4단 병풍접지', '(8p)십자접지',
  '(10p)5단 감아접지', '(10p)5단 병풍접지', '(12p)6단 감아접지',
  '(12p)6단 병풍접지', '(14p)7단 병풍접지', '(16p)8단 병풍접지',
] as const;
