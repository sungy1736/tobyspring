# tobyspring

인프런 **[토비의 스프링 6 - 이해와 원리](https://www.inflearn.com/course/토비의-스프링6-이해와-원리)** 강의를 들으며 정리한 학습 저장소입니다.

- 프로젝트: `hellospring` (Spring Boot 4.2.0, Java 17, Gradle)
- 예제 도메인: 외화 결제 준비(`PaymentService`) — 환율을 가져와 원화 환산 금액을 계산

## 섹션별 정리

| 섹션 | 제목 | 강의 | 진행 | 정리 |
|---|---|---|---|---|
| 1 | 강의 소개 | 1 ~ 4 | ✅ | [section1.md](docs/section1.md) |
| 2 | 스프링 개발 시작하기 | 5 ~ 10 | ✅ | [section2.md](docs/section2.md) |
| 3 | 오브젝트와 의존관계 | 11 ~ 24 | ✅ | [section3.md](docs/section3.md) |
| 4 | 테스트 | 25 ~ 33 | ⬜ | [section4.md](docs/section4.md) |
| 5 | 템플릿 | 34 ~ 44 | ⬜ | [section5.md](docs/section5.md) |
| 6 | 예외 | 45 ~ 48 | ⬜ | [section6.md](docs/section6.md) |
| 7 | 서비스 추상화 | 49 ~ 57 | ⬜ | [section7.md](docs/section7.md) |
| 8 | 스프링 학습 방법 | 58 | ⬜ | [section8.md](docs/section8.md) |

✅ 완료 · 🔄 진행 중 · ⬜ 예정

## 현재 코드 구조

```
src/main/java/tobyspring/hellospring
├── Client.java                     # 실행 진입점 (스프링 컨테이너 생성 후 PaymentService 사용)
├── ObjectFactory.java              # @Configuration 구성정보 — 모듈 간 오브젝트 조립
├── Sort.java                       # 전략 패턴 예제 (Comparator)
│
├── payment/                        # 상위 모듈: 결제 비즈니스 로직
│   ├── PaymentService.java         # 결제 준비 로직
│   ├── Payment.java                # 결제 정보 객체
│   └── ExRateProvider.java         # 환율 제공 인터페이스 (사용하는 쪽이 소유)
│
└── earate/                         # 하위 모듈: 환율 조회 구현
    ├── WebApiExRateProvider.java   # 외부 API(open.er-api.com)로 환율 조회
    ├── SimpleExChangeProvider.java # 고정 환율(USD=1000) 제공
    ├── CachedExRateProvider.java   # 환율 캐시 데코레이터
    └── ExRateData.java             # API 응답 매핑 record
```

### 의존 방향 (DIP 적용)

```
           ObjectFactory (조립)
            │            │
            ▼            ▼
       payment  ◀─────  earate
 (PaymentService,      (WebApiExRateProvider,
  ExRateProvider)       CachedExRateProvider ...)
```
- `payment`는 `earate`를 모른다. `earate`가 `payment`의 `ExRateProvider` 인터페이스를 구현한다.
- 자세한 내용: [섹션 3 - 24. 의존성 역전 원칙(DIP)](docs/section3.md#24-의존성-역전-원칙dip)
