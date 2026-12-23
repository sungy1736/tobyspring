package tobyspring.hellospring.payment;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tobyspring.hellospring.earate.WebApiExRateProvider;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PaymentServiceTest {

    @Test
    @DisplayName("prepare 메소드가 요구사항 3가지를 잘 충족했는지 검증")
    void prepare() throws IOException {
        PaymentService paymentService = new PaymentService(new WebApiExRateProvider());
        // 테스트 실패요소 2가지
        // 1. 검증메서드 통과x
        // 2. Exception 던져졌을 때
        Payment payment = paymentService.prepare(1L, "USD", BigDecimal.TEN);

        // 검증대상
        // 환율정보 가져온다
        Assertions.assertThat(payment.getExRate()).isNotNull();
        // 원화환산금액 계산 ( 원화 = 환율 * 외환금액 )
        Assertions.assertThat(payment.getConvertedAmount())
                .isEqualTo(payment.getExRate().multiply(payment.getForeignCurrencyAmount()));
        // 원화환산금액 유효시간 계산
        // 검증시간이 그 이후인지
        Assertions.assertThat(payment.getValidUntil()).isAfter(LocalDateTime.now());
        // 검증시간이 30분전인지
        Assertions.assertThat(payment.getValidUntil()).isBefore(LocalDateTime.now().plusMinutes(30));
    }
}