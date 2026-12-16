package tobyspring.hellospring;

import java.io.IOException;
import java.math.BigDecimal;

public class Client {

    public static void main(String[] args) throws IOException {

        // 상속을 통한 확장
        PaymentService paymentService = new WebApiExRatePaymentService();
        //  PaymentService paymentService = new SimpleExChangePaymentService();
        Payment payment = paymentService.prepare(100L, "USD", BigDecimal.valueOf(50.7));
        System.out.println(payment);
    }
}
