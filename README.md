# OpenPrintQuote Public Repository

이 디렉터리는 공개용 `Standalone` 계산 엔진 리포지토리 구조를 나타냅니다.

## 목적
- `quote-engine` 계산 로직을 공개
- 단일 사용자 또는 로컬 실행용으로 최소한의 코드만 제공
- SaaS 전용 API/멀티테넌시 코드는 포함하지 않음

## 포함 대상
- `quote-engine` 모듈
- standalone 실행 예제
- 로컬 실행/컴파일 예제
- 공개용 라이선스와 문서

## 제외 대상
- `quote-api`
- `quote-pricing`
- `quote-ai`
- SaaS 전용 tenant 분기/인증/멀티테넌시 코드
- SaaS 운영 로직

## 구현 방안
1. `quote-engine` 모듈을 public repo로 분리
2. standalone 실행기 `quote-standalone`를 제공
3. 라이선스는 `Apache-2.0` 등 허용적 라이선스를 추천
4. public repo는 `quote-engine` 변경 시 새 버전 공개

## Standalone 실행 예제
1. public repo에서 빌드:
   ```bash
   mvn -pl quote-standalone -am package
   ```
2. standalone jar 실행:
   ```bash
   java -jar quote-standalone/target/quote-standalone-0.1.0-jar-with-dependencies.jar
   ```
3. JSON 견적 스펙 파일을 사용할 때:
   ```bash
   java -jar quote-standalone/target/quote-standalone-0.1.0-jar-with-dependencies.jar quote-standalone/sample-spec.json
   ```

이 실행 예제는 `quote-engine`을 직접 호출하는 최소한의 런타임 래퍼입니다. 실제 단가를 반영하려면 `PriceCatalog` 구현체를 교체하고, `legacySpec` JSON을 SaaS API가 기대하는 입력 형태로 준비하면 됩니다.

## Docker Compose 실행 예제
1. 이미지를 빌드하고 컨테이너를 실행하려면:
   ```bash
   docker compose -f docker-compose.standalone.yml up --build
   ```
2. 컨테이너가 올라간 뒤에는 sample spec 파일을 읽어 실행됩니다.

## 라이선스
이 공개 공개 리포지토리(public)는 `Apache-2.0` 라이선스를 따릅니다. SaaS 전용 private repo는 별도 라이선스(예: AGPL)를 유지할 수 있습니다.
