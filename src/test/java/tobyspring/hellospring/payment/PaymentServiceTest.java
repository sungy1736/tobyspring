package tobyspring.hellospring.payment;

import org.assertj.core.api.Assertions;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;

import static java.math.BigDecimal.valueOf;

class PaymentServiceTest {

    @Test
    @DisplayName("prepare 메소드가 요구사항 3가지를 잘 충족했는지 검증")
    void convertedAmount() throws IOException {
        testAmount(valueOf(500), valueOf(5_000));
        testAmount(valueOf(1000), valueOf(10_000));
        testAmount(valueOf(3000), valueOf(30_000));
        // 원화환산금액 유효시간 계산
        // 검증시간이 그 이후인지
        // Assertions.assertThat(payment.getValidUntil()).isAfter(LocalDateTime.now());
        // 검증시간이 30분전인지
        // Assertions.assertThat(payment.getValidUntil()).isBefore(LocalDateTime.now().plusMinutes(30));
    }

    @NonNull
    private static Payment testAmount(BigDecimal exRate, BigDecimal counvertedAmount) throws IOException {
        PaymentService paymentService = new PaymentService(new ExRateProviderStub(valueOf(500)));

        Payment payment = paymentService.prepare(1L, "USD", BigDecimal.TEN);

        // 검증대상
        // 환율정보 가져온다
        Assertions.assertThat(payment.getExRate()).isEqualByComparingTo(exRate);
        // 원화환산금액 계산 ( 원화 = 환율 * 외환금액 )
        Assertions.assertThat(payment.getConvertedAmount()).isEqualByComparingTo(counvertedAmount);
        return payment;
    }
}