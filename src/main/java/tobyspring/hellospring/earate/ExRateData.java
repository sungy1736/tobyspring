package tobyspring.hellospring.earate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExRateData(String result, Map<String, BigDecimal> rates) {
    // record : 기존 클래스 구성하던 요소에서
    // 생성자, getter, toString/equals/hashCode 자동 생성해줌.
    // 해당 메서드 호출가능 상태
}
