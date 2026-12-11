package ua.kpi.comsys.polyglot.java;

import java.math.BigDecimal;

/**
 * Політика комісій за конвертацію валют.
 *
 * @param feePercent частка комісії
 * @param isVip ознака VIP-клієнта
 * @author Sviatoslav Opatsa
 */
public record RateFeePolicy(BigDecimal feePercent, boolean isVip) {
}