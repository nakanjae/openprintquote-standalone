import Link from 'next/link';

const CATEGORIES = [
  {
    href: '/estimate?category=book',
    label: '옵셋서적인쇄',
    desc: '대량 고품질 옵셋인쇄',
    color: 'bg-blue-600',
  },
  {
    href: '/estimate?category=pam',
    label: '옵셋포스터팜플렛인쇄',
    desc: '포스터·팜플렛 인쇄',
    color: 'bg-green-600',
  },
  {
    href: '/estimate?category=cada',
    label: '카다로고인쇄',
    desc: '카다로그·브로슈어',
    color: 'bg-orange-600',
  },
  {
    href: '/estimate?category=digBook',
    label: '디지탈서적인쇄',
    desc: '소량 고품질 (100부 이하)',
    color: 'bg-purple-600',
  },
  {
    href: '/estimate?category=digPam',
    label: '디지탈팜플렛인쇄',
    desc: '소량 낱장·팜플렛 인쇄',
    color: 'bg-pink-600',
  },
  {
    href: '/estimate?category=masBook',
    label: '마스터인쇄',
    desc: '마스터 서적인쇄',
    color: 'bg-teal-600',
  },
];

export default function HomePage() {
  return (
    <div>
      {/* 히어로 배너 */}
      <section className="bg-gradient-to-r from-blue-700 to-blue-900 text-white py-20 px-4 text-center">
        <h1 className="text-4xl font-bold mb-4">OpenPrintQuote</h1>
        <p className="text-2xl mb-2">인쇄 자동견적 시스템</p>
        <p className="text-blue-200 mb-8 max-w-xl mx-auto">
          Digital &amp; Offset 인쇄 · 소량~대량 맞춤제작 · 즉시 자동견적
        </p>
        <Link
          href="/estimate?category=book"
          className="inline-block bg-white text-blue-700 font-semibold px-8 py-3 rounded-full hover:bg-blue-50 transition"
        >
          견적 시작하기
        </Link>
      </section>

      {/* 카테고리 메뉴 */}
      <section className="max-w-5xl mx-auto px-4 py-16">
        <h2 className="text-2xl font-bold text-center text-gray-800 mb-10">
          인쇄 종류 선택
        </h2>
        <div className="grid grid-cols-2 md:grid-cols-3 gap-6">
          {CATEGORIES.map((cat) => (
            <Link
              key={cat.href}
              href={cat.href}
              className="flex flex-col items-center bg-white rounded-xl shadow hover:shadow-md transition p-6 text-center group"
            >
              <div
                className={`${cat.color} text-white w-16 h-16 rounded-full flex items-center justify-center text-2xl mb-4 group-hover:scale-110 transition`}
              >
                🖨
              </div>
              <p className="font-semibold text-gray-800 text-sm">{cat.label}</p>
              <p className="text-xs text-gray-500 mt-1">{cat.desc}</p>
            </Link>
          ))}
        </div>
      </section>

      {/* 소개 배너 */}
      <section className="bg-gray-100 py-12 px-4">
        <div className="max-w-4xl mx-auto grid md:grid-cols-3 gap-6 text-center">
          <div className="bg-white rounded-lg p-6 shadow-sm">
            <p className="text-3xl mb-3">📋</p>
            <h3 className="font-semibold text-gray-800 mb-2">맞춤 자동견적</h3>
            <p className="text-sm text-gray-500">적성분석으로 제품 최적설계 컨설팅</p>
          </div>
          <div className="bg-white rounded-lg p-6 shadow-sm">
            <p className="text-3xl mb-3">⚡</p>
            <h3 className="font-semibold text-gray-800 mb-2">즉시 견적 산출</h3>
            <p className="text-sm text-gray-500">입력 즉시 견적서 자동 발행</p>
          </div>
          <div className="bg-white rounded-lg p-6 shadow-sm">
            <p className="text-3xl mb-3">🏭</p>
            <h3 className="font-semibold text-gray-800 mb-2">직접 생산</h3>
            <p className="text-sm text-gray-500">파주출판단지 생산인프라 최저비용</p>
          </div>
        </div>
      </section>

      {/* 공지사항 링크 */}
      <section className="max-w-4xl mx-auto px-4 py-12">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-lg font-bold text-gray-800">공지사항</h2>
          <Link href="/board" className="text-sm text-blue-600 hover:underline">더보기 →</Link>
        </div>
        <div className="bg-white rounded-lg shadow-sm divide-y">
          <p className="px-4 py-3 text-sm text-gray-500">
            공지사항을 불러오려면{' '}
            <Link href="/board" className="text-blue-600 hover:underline">게시판</Link>을 확인하세요.
          </p>
        </div>
      </section>
    </div>
  );
}
