package ua.kpi.comsys.polyglot;

import java.math.BigDecimal;
import java.util.List;
import ua.kpi.comsys.polyglot.java.ConversionRequest;
import ua.kpi.comsys.polyglot.java.JavaRateRepository;
import ua.kpi.comsys.polyglot.kotlin.CurrencyRiskProcessor;
import ua.kpi.comsys.polyglot.kotlin.RateExtensionsKt;

/**
 * Клієнт на Java 25, що демонструє ABI-сумісність із Kotlin та Java records.
 *
 * @author Sviatoslav Opatsa
 */
public class JavaConsumerDemo {

    public static void main(String[] args) {
        JavaRateRepository repo = new JavaRateRepository();
        String header = RateExtensionsKt.formattedHeader(repo);
        BigDecimal multiplier = CurrencyRiskProcessor.calculateFeeMultiplier(new BigDecimal("0.01"));

        CurrencyRiskProcessor processor = new CurrencyRiskProcessor(repo);
        List<ConversionRequest> batch = List.of(
                new ConversionRequest("USD", "UAH", new BigDecimal("200")),
                new ConversionRequest("CHF", "UAH", new BigDecimal("100"))
        );

        try {
            List<BigDecimal> result = processor.convertBatchAsync(batch).join();
            System.out.println(header + " multiplier=" + multiplier + " result=" + result);
        } catch (IllegalArgumentException ex) {
            System.err.println("Invalid argument: " + ex.getMessage());
        }
    }
}