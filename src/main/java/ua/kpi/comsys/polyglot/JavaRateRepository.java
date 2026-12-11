package ua.kpi.comsys.polyglot.java;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Репозиторій валютних курсів та комісійних політик.
 *
 * @author Sviatoslav Opatsa
 */
public class JavaRateRepository {

    public static final String MODULE_CODE = "FX-RISK-25";

    private final Map<String, BigDecimal> rates = Map.of(
            "USD:UAH", new BigDecimal("41.45"),
            "EUR:UAH", new BigDecimal("44.80")
    );

    /**
     * Повертає курс валют або {@code null}, якщо пара не знайдена.
     *
     * @param from вихідна валюта
     * @param to цільова валюта
     * @return курс або {@code null}
     */
    public @Nullable BigDecimal findExchangeRate(String from, String to) {
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(150L, 251L));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted during rate lookup", e);
        }
        return rates.get(from.trim().toUpperCase() + ":" + to.trim().toUpperCase());
    }

    /**
     * Повертає гарантовано не-null політику комісії.
     *
     * @param clientTier рівень клієнта
     * @return політика комісії
     */
    public @NonNull RateFeePolicy getFeePolicy(String clientTier) {
        return new RateFeePolicy(new BigDecimal("0.01"), "VIP".equalsIgnoreCase(clientTier));
    }
}