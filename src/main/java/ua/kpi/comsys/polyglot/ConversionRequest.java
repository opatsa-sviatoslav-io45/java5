package ua.kpi.comsys.polyglot.java;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Незмінний запит на конвертацію валюти.
 *
 * @param sourceCurrency код вихідної валюти
 * @param targetCurrency код цільової валюти
 * @param amount сума конвертації (має бути строго додатньою)
 * @author Sviatoslav Opatsa
 */
public record ConversionRequest(String sourceCurrency, String targetCurrency, BigDecimal amount) {

    /**
     * Компактний конструктор із валідацією вхідних параметрів.
     *
     * @throws NullPointerException якщо {@code sourceCurrency} або {@code targetCurrency} дорівнює {@code null}
     * @throws IllegalArgumentException якщо {@code amount} дорівнює {@code null} або менший/рівний нулю
     */
    public ConversionRequest {
        Objects.requireNonNull(sourceCurrency, "Source currency required");
        Objects.requireNonNull(targetCurrency, "Target currency required");
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}