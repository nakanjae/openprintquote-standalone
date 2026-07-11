import Link from 'next/link';

// 실제 운영 시 DB 또는 API에서 가져옴. 현재는 목업 데이터.
const SAMPLE_POSTS = [
  { id: 1, title: '홈페이지 개편 안내', createdDate: '2024-12-01' },
  { id: 2, title: '연말 휴무 공지 (12/31~1/1)', createdDate: '2024-11-28' },
  { id: 3, title: '인쇄 단가 개정 안내', createdDate: '2024-11-15' },
  { id: 4, title: '디지털 인쇄 신규 장비 도입', createdDate: '2024-10-20' },
];

export default function BoardPage() {
  return (
    <div className="max-w-3xl mx-auto px-4 py-10">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-800">공지사항</h1>
      </div>

      <div className="bg-white rounded-xl shadow overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 border-b">
            <tr>
              <th className="px-4 py-3 text-left text-gray-600 font-medium w-12">번호</th>
              <th className="px-4 py-3 text-left text-gray-600 font-medium">제목</th>
              <th className="px-4 py-3 text-right text-gray-600 font-medium w-28">날짜</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-100">
            {SAMPLE_POSTS.map((post) => (
              <tr key={post.id} className="hover:bg-gray-50 transition">
                <td className="px-4 py-3 text-gray-400">{post.id}</td>
                <td className="px-4 py-3">
                  <Link
                    href={`/board/${post.id}`}
                    className="text-gray-800 hover:text-blue-600 hover:underline"
                  >
                    {post.title}
                  </Link>
                </td>
                <td className="px-4 py-3 text-right text-gray-400">{post.createdDate}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="mt-6 text-center">
        <Link href="/" className="text-sm text-gray-500 hover:text-blue-600">
          ← 홈으로
        </Link>
      </div>
    </div>
  );
}
