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

자기 단가로 바꾸려면:

1. `seed/template/*.tsv` 세 파일을 복사해 자기 단가로 고친다
2. `OPQ_PRICE_HOST_DIR` 환경변수로 그 디렉터리를 가리켜서 실행한다(기본값은 `./seed/template`이라
   따로 지정 안 하면 예시 단가표 그대로 동작 — 저장소 파일 자체는 바꿀 필요 없다):
   ```bash
   OPQ_PRICE_HOST_DIR=/path/to/my-prices docker compose -f docker-compose.standalone.yml up --build
   ```

> SaaS(멀티테넌트) 운영에서는 회원사별로 구글시트에서 단가를 조정하면 자동으로 각자의 DB
> 단가표에 반영되는 구조입니다(`quote-pricing`, private repo). 자가호스팅에서는 이 예시
> 단가표를 자기 DB/TSV로 복사해 직접 수정하는 방식으로 갈음합니다.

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

## quote-web 단독 실행

```bash
cd quote-web
cp env.example .env.local   # NEXT_PUBLIC_API_BASE를 quote-standalone 서버 주소로 설정
npm install
npm run dev
```

## 라이선스
이 공개 리포지토리(public)는 `Apache-2.0` 라이선스를 따릅니다. SaaS 전용 private repo는 별도 라이선스(예: AGPL)를 유지할 수 있습니다.
