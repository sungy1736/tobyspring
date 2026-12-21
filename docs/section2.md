# 섹션 2. 스프링 개발 시작하기

[← 목차로](../README.md)

## 강의 목록
- [x] 5. 개발환경 준비
- [x] 6. HelloSpring 프로젝트 생성
- [x] 7. PaymentService 요구사항
- [x] 8. PaymentService 개발 (1)
- [x] 9. PaymentService 개발 (2)
- [x] 10. PaymentService 개발 (3)

## 프로젝트 생성
- start.spring.io에서 생성: Gradle, Java 17, Spring Boot
- 의존성: `spring-boot-starter`, `spring-boot-starter-json`(Jackson)
- 패키지: `tobyspring.hellospring`

## PaymentService 요구사항
해외 직구 결제를 준비하는 서비스.

- 입력: 주문번호(`orderId`), 외국 통화 종류(`currency`), 외국 통화 기준 결제 금액(`foreignCurrencyAmount`)
- 처리
  1. 환율 가져오기 — 외부 API `https://open.er-api.com/v6/latest/{통화}` 호출
  2. 원화 환산 금액 계산 — `외화 금액 × 환율`
  3. 원화 환산 금액의 유효 시간 계산 — 현재 시각 + 30분
- 출력: 위 정보를 담은 `Payment` 객체

## 구현 포인트

### Payment
```java
private Long orderId;
private String currency;
private BigDecimal foreignCurrencyAmount;
private BigDecimal exRate;
private BigDecimal convertedAmount;
private LocalDateTime validUntil;
```
- 금액·환율은 **`BigDecimal`** 사용 → `double`의 부동소수점 오차 방지
- `orderId`는 `Long` — `int`는 양수 기준 약 21억까지만 표현 가능

### API 응답 매핑 — `ExRateData` (record)
```java
@JsonIgnoreProperties(ignoreUnknown = true)
public record ExRateData(String result, Map<String, BigDecimal> rates) {}
```
- `record`: 생성자, 접근자, `toString/equals/hashCode` 자동 생성
- `@JsonIgnoreProperties(ignoreUnknown = true)`: 필요한 필드만 받고 나머지 JSON 속성은 무시

### 환율 조회 흐름
```java
URL url = new URL("https://open.er-api.com/v6/latest/" + currency);
HttpURLConnection connection = (HttpURLConnection) url.openConnection();
BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream()));
String response = br.lines().collect(Collectors.joining());
br.close();

ObjectMapper mapper = new ObjectMapper();
ExRateData data = mapper.readValue(response, ExRateData.class);
BigDecimal exRate = data.rates().get("KRW");
```
- `ObjectMapper.readValue()`로 JSON 문자열 → 자바 객체 변환
- Spring Boot 4부터 Jackson 3 사용 → 패키지가 `tools.jackson.databind` (기존 `com.fasterxml.jackson.databind`)

## 정리
- 처음 버전은 `prepare()` 한 메소드 안에 **환율 조회 + 금액 계산 + 유효시간 계산**이 모두 섞여 있음
- 이 코드가 섹션 3에서 관심사 분리·DI로 개선해 나가는 출발점
