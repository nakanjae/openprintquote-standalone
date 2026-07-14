# OpenPrintQuote Public Repository

이 디렉터리는 공개용 `Standalone` 계산 엔진 리포지토리 구조를 나타냅니다.

## 목적
- `quote-engine` 계산 로직을 공개
- 단일 사용자 또는 로컬 실행용으로 최소한의 코드만 제공
- SaaS 전용 API/멀티테넌시 코드는 포함하지 않음

## 포함 대상
- `quote-engine` 모듈 — 순정 계산 엔진
- `quote-standalone` — 엔진을 CLI 또는 초경량 HTTP 서버로 실행하는 래퍼
- `quote-web` — `quote-standalone`을 바라보는 데모 웹클라이언트(Next.js, apps/print의 경량 포크)
- 공개용 라이선스와 문서

## 제외 대상
- `quote-api`
- `quote-pricing`
- `quote-ai`
- SaaS 전용 tenant 분기/인증/멀티테넌시 코드
- SaaS 운영 로직

## 빨리 써보기 — 엔진 + 웹클라이언트 한 번에

인쇄업계 관계자가 순정 엔진(라이브러리/CLI)만으로는 바로 써보기 어렵다는 문제를 해결하기 위해,
엔진에 얇은 REST 계약을 씌운 `quote-standalone` 서버 모드와 그것을 호출하는 웹 폼(`quote-web`)을
함께 묶어뒀습니다. DB·구글시트·테넌트 없이 완전히 자립 실행됩니다.

```bash
docker compose -f docker-compose.standalone.yml up --build
```

브라우저에서 http://localhost:3000 을 열면 바로 견적 폼을 테스트할 수 있습니다.

**기본 단가는 `seed/template/*.tsv`에 담긴 예시 단가표입니다** — 특정 회원사의 실제 영업비밀이
아니라, 자가호스팅을 처음 시작하는 회원사가 그대로 복사해서 자기 단가로 고쳐 쓰라고 제공하는
참고용 기준표입니다. 그래서 아무 설정 없이 위 명령 한 줄만 실행해도 자릿수·비율이 그럴듯한
견적이 바로 나옵니다(TSV에 없는 키만 결정적 placeholder로 보충 — 계산이 막히지 않게 하는
안전장치일 뿐).

### 자기 단가로 바꾸기

지금은 **DB 없이 TSV 파일만으로 계산**합니다 — 컨테이너가 켜질 때 TSV 3개를 한 번 메모리로
읽어들이고, 이후 요청마다 그 메모리에서 가격을 찾습니다. 그래서 파일을 고쳐도 자동으로
반영되지 않고, **재시작해야 반영**됩니다.

1. TSV 폴더를 내 위치로 복사한다
   ```bash
   cp -r seed/template ~/my-prices
   ```
2. `danga.tsv` / `danga_paper.tsv` / `danga_bind.tsv`를 엑셀이나 구글시트로 연다(탭으로
   구분된 표라 더블클릭하면 바로 표처럼 열린다). 각 파일의 **마지막 숫자 칼럼(단가)만** 자기
   단가로 고친다 — 앞쪽 칼럼(category/name/weight/type/way)은 코드가 참조하는 키값이라
   건드리면 안 된다.
3. 저장할 때 파일명·확장자(`danga.tsv` 등)를 그대로 유지한다 — 엑셀의 "다른 이름으로 저장"
   기본값이 `.txt`로 바뀌는 경우가 있으니 `.tsv`인지 확인한다.
4. 그 폴더를 가리켜서 재실행한다:
   ```bash
   OPQ_PRICE_HOST_DIR=~/my-prices docker compose -f docker-compose.standalone.yml up --build
   ```
   (기본값은 `./seed/template`이라 이 환경변수를 안 주면 예시 단가표 그대로 동작한다 —
   저장소 안의 원본 파일은 건드릴 필요 없다.)

> **향후 발전 방향**: SaaS(멀티테넌트) 운영에서는 회원사별로 구글시트에서 단가를 조정하면
> 자동으로 각자의 DB 단가표에 반영되는 구조입니다(`quote-pricing`, private repo). 자가호스팅
> 쪽에도 DB+구글시트 자동 동기화를 붙이면 "파일 고치고 재시작" 없이 더 편해지겠지만, 이
> 저장소에는 아직 포함돼 있지 않습니다 — 필요하면 각자 추가해야 하는 별도 작업입니다.

### 포트가 이미 쓰이고 있다는 오류가 뜨면

```
Error response from daemon: ... Bind for 0.0.0.0:8080 failed: port is already allocated
```

8080(엔진) 또는 3000(웹)을 다른 프로그램이 이미 쓰고 있는 경우입니다. `OPQ_ENGINE_PORT`/
`OPQ_WEB_PORT` 환경변수로 다른 포트를 지정해서 다시 실행하면 됩니다:

```bash
OPQ_ENGINE_PORT=8081 OPQ_WEB_PORT=3001 docker compose -f docker-compose.standalone.yml up --build
```

이 경우 브라우저는 `http://localhost:3001`(지정한 웹 포트)로 엽니다.

## quote-standalone 단독 실행 (CLI / 서버)

```bash
# public repo에서 빌드
mvn -pl quote-standalone -am package

# 인자 없이 실행하면 HTTP 서버로 뜬다 (기본 포트 8080, PORT 환경변수로 변경 가능)
java -jar quote-standalone/target/quote-standalone-0.1.0-jar-with-dependencies.jar

# JSON 스펙 파일 경로를 주면 1회성 CLI 계산으로 동작한다(기존 동작 그대로)
java -jar quote-standalone/target/quote-standalone-0.1.0-jar-with-dependencies.jar quote-standalone/sample-spec.json
```

서버 모드는 private quote-api의 `POST /api/v1/quotes` 응답 계약(CalcData: `allTotal`/`est`/`spec`/`specClass`/`msg`)을
그대로 따릅니다 — `quote-web`이 두 백엔드 중 아무거나(`NEXT_PUBLIC_API_BASE`만 바꿔서) 바라볼 수 있는 이유입니다.
실제 단가를 반영하려면 `OPQ_PRICE_DIR` 환경변수로 `danga.tsv`/`danga_paper.tsv`/`danga_bind.tsv`가 있는
디렉터리를 가리키면 됩니다(형식은 `seed/template/*.tsv`와 동일). 키가 없으면 자동으로 placeholder 값으로 대체됩니다.

## 내 웹클라이언트를 새로 만들 때 — GET /api/v1/catalog로 폼 값 물어보기

`quote-web`을 쓰지 않고 자기만의 프론트엔드(다른 프레임워크, 모바일 앱 등)를 새로 만드는
경우에도 "이 서버가 어떤 값을 받는지" 프론트 소스 코드를 읽어가며 알아낼 필요가 없습니다.
`quote-standalone`이 뜨면 `GET /api/v1/catalog`가 이 서버 인스턴스가 실제로 인식하는
카테고리·규격·제본·용지·후가공 값을 그대로 JSON으로 내려줍니다 — 이게 원본(source of
truth)이고, `quote-web`도 자체 하드코딩 대신 이 값을 받아서 씁니다.

```bash
curl http://localhost:8080/api/v1/catalog
```
(인증 불필요, CORS 허용됨 — 브라우저에서 직접 fetch해도 된다)

### 절차

1. **카탈로그 조회**: 앱 시작 시 한 번 위 엔드포인트를 호출한다.
2. **카테고리 선택지 렌더링**: 응답의 `categoryLabels`(예: `{"book": "옵셋 서적·카달로그", ...}`)로
   카테고리 선택 UI를 만든다. 키(`book`/`cada`/`digBook`/`masBook`/`pam`/`digPam`)가 이후
   요청의 `category` 필드 값이 된다.
3. **카테고리별 하위 옵션 렌더링**: 카테고리를 고르면 `sizeOptions[category]` /
   `bindOptions[category]` / `bookVarOptions[category]`로 그 카테고리에서만 유효한
   규격·제본·구성 선택지를 채운다(예: `pam`은 `bindOptions`가 빈 배열 — 제본 UI 자체를
   숨겨야 한다는 뜻).
4. **용지 선택지 렌더링**: `coverPaperOptions` / `bon1PaperOptions` / `savaryPaperOptions`는
   `{display, value}` 쌍의 배열이다 — 화면엔 `display`(예: "아트지")를 보여주고, 실제
   제출값은 `value`(예: "아트")를 쓴다.
5. **평량(무게) 선택지 연동**: 용지를 고르면 그 `value`로 `paperWeightMap[value]`를 조회해
   평량 드롭다운(예: `["100g","120g", ...]`)을 채운다 — 용지마다 지원 평량이 다르므로 반드시
   용지 선택 이후에 갱신한다.
6. **나머지 고정 선택지**: `colorOptions`/`colorOptionsPam`/`colorOptionsMyun`(인쇄도수),
   `coatingOptions`/`coatingTypeOptions`(코팅), `jepOptions`(접지 후가공), `parkOptions`(박),
   `printMethodOptions`(인쇄방법), `hardcoverKindOptions`/`savaryKindOptions`/
   `savaryColorOptions`/`savaryPrintColorOptions`(하드커버 전용)는 카테고리와 무관하게 고정된
   배열이므로 그대로 드롭다운에 채운다.
7. **기본값 프리필(선택)**: `defaultCoverPost`/`defaultHardcover`는 후가공/하드커버 섹션을
   처음 펼칠 때 폼에 채워 넣기 좋은 "전부 비활성(없음)" 기본값 세트다 — 그대로 초기값으로
   써도 되고 무시해도 된다.
8. **제출**: 사용자가 고른 값들을 실제 필드명에 맞춰 조립해 `POST /api/v1/quotes`로 보낸다.
   가장 단순한 요청 형태는 `quote-standalone/sample-spec.json`을 참고한다(`category`/`size`/
   `bindVal`/`coverPaper`/`coverWeight`/`bon1Paper` 등 필드명이 그대로 쓰인다). 카탈로그가
   "어떤 값이 유효한가"를 알려주고, sample-spec.json이 "그 값을 어느 필드 이름으로 보내야
   하는가"의 최소 예시 역할을 한다.

### 카탈로그 키 → 폼 필드 매핑 요약

| 카탈로그 키 | 값 형태 | 제출 필드 |
|---|---|---|
| `categoryLabels` | `{code: label}` | `category` |
| `sizeOptions[category]` | `string[]` | `size` |
| `bindOptions[category]` | `string[]` (빈 배열 = 제본 UI 없음) | `bindVal` |
| `bookVarOptions[category]` | `string[]` | `bookVar` |
| `coverPaperOptions` | `{display, value}[]` | `coverPaper` (value 제출) |
| `bon1PaperOptions` | `{display, value}[]` | `bon1Paper`/`bon2Paper` (value 제출) |
| `paperWeightMap[paperValue]` | `string[]` | `coverWeight`/`bon1Weight`/`myunWeight` 등 |
| `colorOptions` / `colorOptionsPam` | `string[]` | `coverPrintColor`/`bon1PrintColor`(pam 계열은 `colorOptionsPam`) |
| `colorOptionsMyun` | `string[]` | `myunPrintColor` |
| `printMethodOptions` | `string[]` | `coverPrintMethod`/`bon1PrintMethod` |
| `coatingOptions` / `coatingTypeOptions` | `string[]` | 표지 후가공 `coating` 계열 |
| `jepOptions` | `string[]` | `jepVal` |
| `parkOptions` | `string[]` | `park`/`savaryPark`/`dupGaePark` |
| `savaryPaperOptions`/`savaryColorOptions`/`savaryPrintColorOptions` | 배열 | 하드커버 인쇄사바리 필드 |
| `hardcoverKindOptions` | `string[]` | `kindOfHard` |
| `savaryKindOptions` | `string[]` | `kindOfSavary` |
| `defaultCoverPost`/`defaultHardcover` | 객체 | 각 필드의 초기값 |

### 옵션 자체를 자기 회사 사양으로 바꾸고 싶다면

`quote-standalone/src/main/resources/catalog.json`을 직접 편집하고 서버를 재시작하면 이
엔드포인트 응답이 바뀝니다. 단, 값의 형식(특히 용지·후가공의 `value`)은 자기 단가표
(`danga.tsv`/`danga_paper.tsv`/`danga_bind.tsv`)에 실제로 등록된 키와 일치해야 계산에서
인식됩니다 — 카탈로그 값과 단가표 키가 어긋나면 화면엔 보이는데 계산이 막히는 값 불일치가
생길 수 있습니다.

## quote-web 단독 실행

```bash
cd quote-web
cp env.example .env.local   # NEXT_PUBLIC_API_BASE를 quote-standalone 서버 주소로 설정
npm install
npm run dev
```

## 라이선스
이 공개 리포지토리(public)는 `Apache-2.0` 라이선스를 따릅니다. SaaS 전용 private repo는 별도 라이선스(예: AGPL)를 유지할 수 있습니다.
