import Link from 'next/link';

const SAMPLE_POSTS: Record<number, { title: string; content: string; createdDate: string }> = {
  1: {
    title: '홈페이지 개편 안내',
    createdDate: '2024-12-01',
    content: `안녕하십니까, OpenPrintQuote 데모입니다.\n\n저희 홈페이지가 새롭게 개편되었습니다.\n더 편리하고 빠른 자동견적 서비스를 제공해 드리겠습니다.\n\n감사합니다.`,
  },
  2: {
    title: '연말 휴무 공지 (12/31~1/1)',
    createdDate: '2024-11-28',
    content: `연말 연시 휴무 일정을 공지합니다.\n\n- 휴무: 2024년 12월 31일 ~ 2025년 1월 1일\n- 정상 업무: 2025년 1월 2일(목)부터\n\n문의: 000-0000-0000 (예시)`,
  },
  3: {
    title: '인쇄 단가 개정 안내',
    createdDate: '2024-11-15',
    content: `원자재 가격 변동으로 인해 일부 단가가 조정되었습니다.\n자세한 내용은 자동견적 시스템을 통해 확인하시기 바랍니다.`,
  },
  4: {
    title: '디지털 인쇄 신규 장비 도입',
    createdDate: '2024-10-20',
    content: `최신 디지털 인쇄 장비 도입으로 소량 고품질 인쇄 서비스가 더욱 향상되었습니다.\n1부~100부까지 빠르고 선명한 인쇄가 가능합니다.`,
  },
};

export function generateStaticParams() {
  return Object.keys(SAMPLE_POSTS).map((id) => ({ id }));
}

export default async function BoardDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const post = SAMPLE_POSTS[Number(id)];

  if (!post) {
    return (
      <div className="max-w-2xl mx-auto px-4 py-20 text-center">
        <p className="text-gray-500 mb-4">게시글을 찾을 수 없습니다.</p>
        <Link href="/board" className="text-blue-600 hover:underline">← 목록으로</Link>
      </div>
    );
  }

  return (
    <div className="max-w-2xl mx-auto px-4 py-10">
      <div className="bg-white rounded-xl shadow p-8">
        <div className="border-b pb-4 mb-6">
          <h1 className="text-xl font-bold text-gray-800 mb-2">{post.title}</h1>
          <p className="text-sm text-gray-400">{post.createdDate}</p>
        </div>
        <div className="text-gray-700 text-sm leading-7 whitespace-pre-line">
          {post.content}
        </div>
      </div>

      <div className="mt-6">
        <Link
          href="/board"
          className="text-sm text-gray-500 hover:text-blue-600 border border-gray-300 px-4 py-2 rounded-lg hover:border-blue-400 transition"
        >
          ← 목록으로
        </Link>
      </div>
    </div>
  );
}
