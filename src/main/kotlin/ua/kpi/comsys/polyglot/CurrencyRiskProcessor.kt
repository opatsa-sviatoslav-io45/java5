package ua.kpi.comsys.polyglot.kotlin

import java.math.BigDecimal
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.future.future
import kotlinx.coroutines.plus
import ua.kpi.comsys.polyglot.java.ConversionRequest
import ua.kpi.comsys.polyglot.java.JavaRateRepository

/**
 * Сервіс паралельної обробки валютних запитів поверх віртуальних потоків Java 25.
 *
 * @param repository репозиторій курсів та комісій
 * @author Sviatoslav Opatsa
 */
class CurrencyRiskProcessor(
    private val repository: JavaRateRepository
) {
    private val loomDispatcher: CoroutineDispatcher =
        Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()
    private val serviceScope: CoroutineScope =
        CoroutineScope(SupervisorJob()) + loomDispatcher

    /**
     * Паралельно обчислює підсумкові суми для списку запитів.
     *
     * @param requests список запитів конвертації
     * @param fallbackRate резервний курс при відсутності курсу в репозиторії
     * @param clientTier рівень клієнта
     * @return список підсумкових сум
     */
    suspend fun processBatchConversions(
        requests: List<ConversionRequest>,
        fallbackRate: BigDecimal,
        clientTier: String = "STANDARD"
    ): List<BigDecimal> = coroutineScope {
        require(fallbackRate.compareTo(BigDecimal.ZERO) > 0) {
            "fallbackRate must be positive"
        }

        val policy = repository.getFeePolicy(clientTier)
        val feeMultiplier = calculateFeeMultiplier(policy.feePercent())

        requests.map { req ->
            async(loomDispatcher) {
                val rawRate: BigDecimal? = repository.findExchangeRate(
                    req.sourceCurrency(),
                    req.targetCurrency()
                )
                val effectiveRate: BigDecimal = rawRate ?: fallbackRate
                req.amount().multiply(effectiveRate).multiply(feeMultiplier)
            }
        }.awaitAll()
    }

    /**
     * Java-friendly асинхронний фасад, що повертає {@link CompletableFuture}.
     *
     * @param requests список запитів конвертації
     * @param fallbackRate резервний курс за замовчуванням
     * @param clientTier рівень клієнта за замовчуванням
     * @throws IllegalArgumentException при некоректному {@code fallbackRate}
     * @return майбутнє значення зі списком підсумкових сум
     */
    @JvmOverloads
    @Throws(IllegalArgumentException::class)
    fun convertBatchAsync(
        requests: List<ConversionRequest>,
        fallbackRate: BigDecimal = BigDecimal.ONE,
        clientTier: String = "STANDARD"
    ): CompletableFuture<List<BigDecimal>> {
        require(fallbackRate.compareTo(BigDecimal.ZERO) > 0) {
            "fallbackRate must be positive"
        }
        return serviceScope.future(loomDispatcher) {
            processBatchConversions(requests, fallbackRate, clientTier)
        }
    }

    companion object {
        /**
         * Обчислює множник комісії `1 + feePercent` та доступний з Java як статичний метод.
         *
         * @param feePercent частка комісії
         * @return множник комісії
         */
        @JvmStatic
        fun calculateFeeMultiplier(feePercent: BigDecimal): BigDecimal =
            BigDecimal.ONE.add(feePercent)
    }
}