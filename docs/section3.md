# 섹션 3. 오브젝트와 의존관계

[← 목차로](../README.md)

## 강의 목록
- [x] 11. 오브젝트와 의존관계
- [x] 12. 관심사의 분리
- [x] 13. 상속을 통한 확장
- [x] 14. 클래스의 분리
- [x] 15. 인터페이스 도입
- [x] 16. 관계설정 책임의 분리
- [x] 17. 오브젝트 팩토리
- [x] 18. 원칙과 패턴
- [x] 19. 스프링 컨테이너와 의존관계 주입
- [x] 20. 구성정보를 가져오는 다른 방법
- [x] 21. 싱글톤 레지스트리
- [x] 22. DI와 디자인 패턴 (1)
- [x] 23. DI와 디자인 패턴 (2)
- [ ] 24. 의존성 역전 원칙(DIP)

## 리팩터링 흐름 한눈에 보기

```
[1] prepare() 하나에 모든 코드
 → [2] 메소드 추출 (관심사의 분리)
 → [3] 추상 클래스 + 상속 (템플릿 메소드 패턴)
 → [4] 별도 클래스로 분리 (구체 클래스에 의존)
 → [5] 인터페이스 도입 (ExRateProvider)
 → [6] 생성자 주입 + 관계설정을 Client로 이동
 → [7] ObjectFactory (오브젝트 생성·관계설정 전담)
 → [8] @Configuration + @Bean → 스프링 컨테이너
 → [9] 데코레이터 (CachedExRateProvider)
```

---

## 11~12. 오브젝트와 의존관계 / 관심사의 분리
- **의존관계**: A가 B를 사용하면 A는 B에 의존한다. B가 바뀌면 A가 영향을 받는다.
- **관심사의 분리(SoC)**: 변경 이유가 다른 코드는 분리한다.
  - 환율 가져오는 방법(API, 고정값…)과 금액 계산 로직은 **바뀌는 이유와 시점이 다르다**
- 첫 단계: 환율 조회 코드를 `getExRate()` 메소드로 추출

## 13. 상속을 통한 확장
```java
abstract class PaymentService {
    public Payment prepare(...) {
        BigDecimal exRate = getExRate(currency);   // 하위 클래스에 위임
        ...
    }
    abstract BigDecimal getExRate(String currency) throws IOException;
}

class WebApiExRatePaymentService extends PaymentService { ... }
class SimpleExChangePaymentService extends PaymentService { ... }
```
- **템플릿 메소드 패턴**: 변하지 않는 흐름은 상위 클래스, 변하는 부분은 하위 클래스가 구현
- **팩토리 메소드 패턴**과도 연결: 하위 클래스가 필요한 것을 만들어 줌
- 한계
  - 상속은 **강한 결합**: 상위 클래스가 바뀌면 하위 클래스 모두 영향
  - 자바는 단일 상속만 가능 → 다른 관심사를 또 확장하려면 클래스 폭발

## 14. 클래스의 분리
- 상속 대신 환율 조회를 별도 클래스(`WebApiExRateProvider`, `SimpleExChangeProvider`)로 분리
- 하지만 `PaymentService`가 **구체 클래스를 직접 `new`** → 환율 제공 방식을 바꾸려면 `PaymentService` 코드를 수정해야 함

## 15. 인터페이스 도입
```java
public interface ExRateProvider {
    BigDecimal getExRate(String currency) throws IOException;
}
```
- 두 구현체가 같은 인터페이스를 구현 → 메소드 이름이 통일됨
- 그래도 `PaymentService` 안에서 `new WebApiExRateProvider()`를 하는 한 여전히 구체 클래스에 의존

## 16. 관계설정 책임의 분리
```java
public class PaymentService {
    private final ExRateProvider exRateProvider;

    public PaymentService(ExRateProvider exRateProvider) {   // 생성자로 주입받음
        this.exRateProvider = exRateProvider;
    }
}
```
- "어떤 구현체를 쓸지" 결정하는 책임을 `PaymentService` 밖(`Client`)으로 이동
- `PaymentService`는 이제 **인터페이스에만 의존** → 구현체를 바꿔도 코드 수정 없음

## 17. 오브젝트 팩토리
```java
public class ObjectFactory {
    public PaymentService paymentService() {
        return new PaymentService(exRateProvider());
    }
    public ExRateProvider exRateProvider() {
        return new WebApiExRateProvider();
    }
}
```
- **오브젝트를 만들고 관계를 맺어주는 책임**만 따로 가진 클래스
- `Client`는 팩토리에서 완성된 `PaymentService`를 받아 사용만 한다

## 18. 원칙과 패턴
- **개방 폐쇄 원칙(OCP)**: 확장에는 열려 있고, 변경에는 닫혀 있어야 한다
  - 새 환율 제공 방식 추가(확장) 시 `PaymentService` 수정 불필요(변경에 닫힘)
- **높은 응집도, 낮은 결합도**
  - 응집도: 하나의 모듈이 하나의 책임에 집중
  - 결합도: 다른 오브젝트와의 관계가 느슨할수록 좋음 (인터페이스를 통한 연결)
- **전략 패턴**: 알고리즘(전략)을 인터페이스로 분리해 갈아끼울 수 있게 함
  - `ExRateProvider`가 전략, `PaymentService`가 컨텍스트
  - JDK 예: `Collections.sort(list, Comparator)` → [Sort.java](../src/main/java/tobyspring/hellospring/Sort.java)
    ```java
    Collections.sort(scores, (o1, o2) -> o1.length() - o2.length());
    ```
- **제어의 역전(IoC)**: 오브젝트가 사용할 의존 오브젝트를 스스로 선택·생성하지 않고, 외부(팩토리/컨테이너)가 결정

## 19. 스프링 컨테이너와 의존관계 주입
```java
@Configuration
public class ObjectFactory {
    @Bean
    public PaymentService paymentService() {
        return new PaymentService(exRateProvider());
    }

    @Bean
    public ExRateProvider exRateProvider() {
        return new WebApiExRateProvider();
    }
}
```
```java
BeanFactory beanFactory = new AnnotationConfigApplicationContext(ObjectFactory.class);
PaymentService paymentService = beanFactory.getBean(PaymentService.class);
```
- `@Configuration`: 구성정보(빈 정의)를 담은 클래스
- `@Bean`: 메소드가 반환하는 오브젝트를 스프링 빈으로 등록
- **스프링 컨테이너(BeanFactory / ApplicationContext)** 가 `ObjectFactory`의 역할을 대신 수행
- **의존관계 주입(DI)**: 컨테이너가 런타임에 의존 오브젝트를 생성자 등으로 넣어줌

## 20. 구성정보를 가져오는 다른 방법
- `@Configuration` + `@Bean` 외에 **`@Component` + `@ComponentScan`** 으로 빈 자동 등록 가능
- 클래스에 `@Component`(또는 `@Service`, `@Repository` 등)를 붙이면 스캔 대상이 됨
- 생성자가 하나면 컨테이너가 알아서 생성자 주입

## 21. 싱글톤 레지스트리
- 스프링 컨테이너는 기본적으로 빈을 **싱글톤**으로 관리 → `getBean()`을 여러 번 해도 같은 오브젝트
- `@Configuration` 클래스는 프록시(CGLIB)로 만들어져, `@Bean` 메소드를 여러 번 호출해도 같은 인스턴스를 돌려줌
- 주의: 싱글톤 빈은 여러 스레드가 공유 → **상태(인스턴스 변수)를 변경하지 않도록 무상태로** 설계

## 22~23. DI와 디자인 패턴 — 데코레이터
환율을 매번 API로 조회하지 않고 일정 시간 캐시하고 싶다 → `PaymentService`, `WebApiExRateProvider` 수정 없이 기능 추가

```java
public class CachedExRateProvider implements ExRateProvider {
    private final ExRateProvider target;      // 실제 환율 제공자 (위임 대상)
    private BigDecimal cachedExRate;
    private LocalDateTime cacheExpiryTime;

    public CachedExRateProvider(ExRateProvider target) { this.target = target; }

    @Override
    public BigDecimal getExRate(String currency) throws IOException {
        if (cachedExRate == null || cacheExpiryTime.isBefore(LocalDateTime.now())) {
            cachedExRate = this.target.getExRate(currency);
            cacheExpiryTime = LocalDateTime.now().plusSeconds(3);
            System.out.println("Cache Updated");
        }
        return cachedExRate;
    }
}
```
```java
@Bean
public PaymentService paymentService() {
    return new PaymentService(cachedExRateProvider());
}
@Bean
public ExRateProvider cachedExRateProvider() {
    return new CachedExRateProvider(exRateProvider());
}
@Bean
public ExRateProvider exRateProvider() {
    return new WebApiExRateProvider();
}
```
```
PaymentService → CachedExRateProvider → WebApiExRateProvider
                 (데코레이터)            (실제 구현)
```
- **데코레이터 패턴**: 같은 인터페이스를 구현하고, 내부에 타깃을 갖고 위임하면서 **부가기능**을 덧붙임
- 구성정보(`ObjectFactory`)만 바꿔서 기능 추가 → DI의 장점이자 OCP 실현
- `Client` 실행 결과: 1초 뒤 호출은 캐시 사용, 3초가 지난 호출에서 `Cache Updated` 출력

## 24. 의존성 역전 원칙(DIP)
- [ ] 강의 수강 후 정리
- 키워드: 상위 모듈은 하위 모듈에 의존하면 안 되고 둘 다 추상화에 의존 / 추상화는 세부사항에 의존하지 않음 / 인터페이스 소유권, Separated Interface 패턴
