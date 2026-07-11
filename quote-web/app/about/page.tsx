import Link from 'next/link';

export default function AboutPage() {
  return (
    <div className="max-w-3xl mx-auto px-4 py-12">
      {/* 탭 메뉴 */}
      <div className="flex gap-2 mb-8 border-b">
        {['인사말', 'OpenPrintQuote 소개', '찾아오시는 길'].map((tab, i) => (
          <button
            key={tab}
            className={`px-4 py-2 text-sm font-medium border-b-2 -mb-px transition ${
              i === 0 ? 'border-blue-600 text-blue-600' : 'border-transparent text-gray-500 hover:text-gray-700'
            }`}
          >
            {tab}
          </button>
        ))}
      </div>

      {/* 인사말 */}
      <div className="bg-white rounded-xl shadow p-8 mb-8">
        <h2 className="text-xl font-bold text-gray-800 mb-6">대표 인사말</h2>
        <div className="text-gray-700 text-sm leading-8 space-y-4">
          <p>
            OpenPrintQuote 데모 웹클라이언트입니다.
          </p>
          <p>
            이 페이지는 <code>apps/print</code>를 경량 포크한 샘플 UI로, 실제 회사 정보 대신
            예시 텍스트가 채워져 있습니다. 자유롭게 여러분의 정보로 바꿔 쓰세요.
          </p>
          <p>
            자동견적 시스템을 통해 언제든지 즉시 견적을 확인할 수 있습니다.
          </p>
        </div>
      </div>

      {/* 회사 정보 */}
      <div className="bg-white rounded-xl shadow p-8 mb-8" id="contact">
        <h2 className="text-xl font-bold text-gray-800 mb-6">회사 정보 (예시)</h2>
        <dl className="grid grid-cols-1 gap-3 text-sm">
          {[
            ['회사명', 'OpenPrintQuote Demo'],
            ['주소', '예시 주소'],
            ['전화', '000-0000-0000'],
            ['이메일', 'example@example.com'],
            ['업종', '인쇄·출판'],
          ].map(([label, value]) => (
            <div key={label} className="flex gap-4 py-2 border-b border-gray-100">
              <dt className="w-20 text-gray-500 font-medium shrink-0">{label}</dt>
              <dd className="text-gray-800">{value}</dd>
            </div>
          ))}
        </dl>
      </div>

      {/* 찾아오시는 길 */}
      <div className="bg-white rounded-xl shadow p-8">
        <h2 className="text-xl font-bold text-gray-800 mb-4">찾아오시는 길</h2>
        <div className="bg-gray-100 rounded-lg h-48 flex items-center justify-center text-gray-400 text-sm mb-4">
          지도 영역 (Google Maps / Kakao Map 연동 필요)
        </div>
        <p className="text-sm text-gray-600">
          📍 예시 주소
        </p>
      </div>
    </div>
  );
}
