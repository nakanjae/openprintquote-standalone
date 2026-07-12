import Link from 'next/link';

function Section({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <div className="bg-white rounded-xl shadow p-8 mb-8">
      <h2 className="text-xl font-bold text-gray-800 mb-4">{title}</h2>
      <div className="text-gray-700 text-sm leading-7 space-y-4">{children}</div>
    </div>
  );
}

function Code({ children }: { children: string }) {
  return (
    <pre className="bg-gray-900 text-gray-100 text-xs rounded-lg p-4 overflow-x-auto whitespace-pre-wrap break-words">
      <code>{children}</code>
    </pre>
  );
}

function Note({ children }: { children: React.ReactNode }) {
  return (
    <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 text-sm text-blue-900">
      {children}
    </div>
  );
}

export default function GuidePage() {
  return (
    <div className="max-w-3xl mx-auto px-4 py-12">
      <div className="mb-8">
        <h1 className="text-2xl font-bold text-gray-800 mb-2">견적엔진 사용법</h1>
        <p className="text-sm text-gray-500">
          이 데모(<code className="bg-gray-100 px-1 rounded">quote-web</code> +{' '}
          <code className="bg-gray-100 px-1 rounded">quote-standalone</code>)를 내려받아 직접
          실행하는 방법입니다.
        </p>
      </div>

      <Section title="빨리 써보기 — 엔진 + 웹클라이언트 한 번에">
        <p>
          인쇄업계 관계자가 순정 엔진(라이브러리/CLI)만으로는 바로 써보기 어렵다는 문제를
          해결하기 위해, 엔진에 얇은 REST 계약을 씌운 <code>quote-standalone</code> 서버 모드와
          그것을 호출하는 웹 폼(<code>quote-web</code>)을 함께 묶어뒀습니다. DB·구글시트·테넌트
          없이 완전히 자립 실행됩니다.
        </p>
        <Code>{`git clone https://github.com/yjpress/openprintquote-engine.git\ncd openprintquote-engine\ndocker compose -f docker-compose.standalone.yml up --build`}</Code>
        <p>브라우저에서 http://localhost:3000 을 열면 바로 견적 폼을 테스트할 수 있습니다.</p>
        <Note>
          <strong>기본 단가는 예시 단가표입니다.</strong> 특정 회원사의 실제 영업비밀이 아니라,
          자가호스팅을 처음 시작하는 회원사가 그대로 복사해서 자기 단가로 고쳐 쓰라고 제공하는
          참고용 기준표입니다. 그래서 설정 없이 위 명령 한 줄만 실행해도 그럴듯한 견적이 바로
          나옵니다.
        </Note>
      </Section>

      <Section title="자기 단가로 바꾸기">
        <p>
          지금은 <strong>DB 없이 TSV 파일만으로 계산</strong>합니다 — 컨테이너가 켜질 때 TSV
          3개를 한 번 메모리로 읽어들이고, 이후 요청마다 그 메모리에서 가격을 찾습니다. 그래서
          파일을 고쳐도 자동으로 반영되지 않고, <strong>재시작해야 반영</strong>됩니다.
        </p>
        <ol className="list-decimal list-inside space-y-3">
          <li>
            TSV 폴더를 내 위치로 복사한다
            <Code>{`cp -r seed/template ~/my-prices`}</Code>
          </li>
          <li>
            <code>danga.tsv</code> / <code>danga_paper.tsv</code> / <code>danga_bind.tsv</code>를
            엑셀이나 구글시트로 연다(탭으로 구분된 표라 더블클릭하면 바로 표처럼 열립니다). 각
            파일의 <strong>마지막 숫자 칼럼(단가)만</strong> 자기 단가로 고칩니다 — 앞쪽 칼럼
            (category/name/weight/type/way)은 코드가 참조하는 키값이라 건드리면 안 됩니다.
          </li>
          <li>
            저장할 때 파일명·확장자(<code>danga.tsv</code> 등)를 그대로 유지합니다 — 엑셀의
            &ldquo;다른 이름으로 저장&rdquo; 기본값이 <code>.txt</code>로 바뀌는 경우가 있으니
            <code>.tsv</code>인지 확인하세요.
          </li>
          <li>
            그 폴더를 가리켜서 재실행합니다:
            <Code>{`OPQ_PRICE_HOST_DIR=~/my-prices docker compose -f docker-compose.standalone.yml up --build`}</Code>
            (기본값은 <code>./seed/template</code>이라 이 환경변수를 안 주면 예시 단가표 그대로
            동작합니다 — 저장소 안의 원본 파일은 건드릴 필요 없습니다.)
          </li>
        </ol>
        <Note>
          <strong>향후 발전 방향</strong>: SaaS(멀티테넌트) 운영에서는 회원사별로 구글시트에서
          단가를 조정하면 자동으로 각자의 DB 단가표에 반영되는 구조입니다. 자가호스팅 쪽에도
          DB+구글시트 자동 동기화를 붙이면 &ldquo;파일 고치고 재시작&rdquo; 없이 더
          편해지겠지만, 이 저장소에는 아직 포함돼 있지 않습니다 — 필요하면 각자 추가해야 하는
          별도 작업입니다.
        </Note>
      </Section>

      <Section title="포트가 이미 쓰이고 있다는 오류가 뜨면">
        <Code>{`Error response from daemon: ... Bind for 0.0.0.0:8080 failed: port is already allocated`}</Code>
        <p>
          8080(엔진) 또는 3000(웹)을 다른 프로그램이 이미 쓰고 있는 경우입니다.{' '}
          <code>OPQ_ENGINE_PORT</code>/<code>OPQ_WEB_PORT</code> 환경변수로 다른 포트를 지정해서
          다시 실행하면 됩니다:
        </p>
        <Code>{`OPQ_ENGINE_PORT=8081 OPQ_WEB_PORT=3001 docker compose -f docker-compose.standalone.yml up --build`}</Code>
        <p>이 경우 브라우저는 http://localhost:3001(지정한 웹 포트)로 엽니다.</p>
      </Section>

      <Section title="quote-standalone 단독 실행 (CLI / 서버)">
        <Code>{`# 저장소 루트에서 빌드\nmvn -pl quote-standalone -am package\n\n# 인자 없이 실행하면 HTTP 서버로 뜬다 (기본 포트 8080, PORT 환경변수로 변경 가능)\njava -jar quote-standalone/target/quote-standalone-0.1.0-jar-with-dependencies.jar\n\n# JSON 스펙 파일 경로를 주면 1회성 CLI 계산으로 동작한다\njava -jar quote-standalone/target/quote-standalone-0.1.0-jar-with-dependencies.jar quote-standalone/sample-spec.json`}</Code>
        <p>
          서버 모드는 SaaS quote-api의 <code>POST /api/v1/quotes</code> 응답 계약과 동일한
          형식(allTotal/est/spec/specClass/msg)을 따릅니다. 실제 단가를 반영하려면{' '}
          <code>OPQ_PRICE_DIR</code> 환경변수로 TSV 디렉터리를 가리키면 됩니다 — 키가 없으면
          자동으로 예시 값으로 대체됩니다.
        </p>
      </Section>

      <Section title="quote-web 단독 실행">
        <Code>{`cd quote-web\ncp env.example .env.local   # NEXT_PUBLIC_API_BASE를 quote-standalone 서버 주소로 설정\nnpm install\nnpm run dev`}</Code>
      </Section>

      <Section title="라이선스">
        <p>
          이 저장소는 <strong>Apache-2.0</strong> 라이선스를 따릅니다 — 자유롭게 가져다 쓰고,
          고치고, 비공개로 개조해서 사용해도 됩니다. 원본 저작권 고지만 유지하면 됩니다.
        </p>
      </Section>

      <p className="text-center text-sm">
        <Link href="/" className="text-blue-600 hover:underline">
          ← 홈으로
        </Link>
      </p>
    </div>
  );
}
