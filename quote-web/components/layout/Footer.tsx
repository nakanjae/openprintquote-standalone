export default function Footer() {
  return (
    <footer className="bg-gray-800 text-gray-300 mt-16">
      <div className="max-w-7xl mx-auto px-4 py-10 grid grid-cols-1 md:grid-cols-3 gap-8 text-sm">
        <div>
          <h3 className="text-white font-semibold mb-3">OpenPrintQuote Demo</h3>
          <p>예시 주소 000-00 000호</p>
          <p>Tel: 000-0000-0000</p>
          <p>Fax: 000-000-0000</p>
        </div>
        <div>
          <h3 className="text-white font-semibold mb-3">결제 계좌</h3>
          <p>예시은행 : OpenPrintQuote 000-000-000000</p>
        </div>
        <div>
          <h3 className="text-white font-semibold mb-3">바로가기</h3>
          <ul className="space-y-1">
            <li><a href="/estimate?category=book" className="hover:text-white">· 옵셋서적 견적</a></li>
            <li><a href="/estimate?category=digBook" className="hover:text-white">· 디지탈서적 견적</a></li>
            <li><a href="/board" className="hover:text-white">· 공지사항</a></li>
          </ul>
        </div>
      </div>
      <div className="border-t border-gray-700 text-center py-4 text-xs text-gray-500">
        OpenPrintQuote demo web client — Apache-2.0
      </div>
    </footer>
  );
}
