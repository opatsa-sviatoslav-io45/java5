package ua.kpi.comsys.polyglot.kotlin

import ua.kpi.comsys.polyglot.java.JavaRateRepository

/**
 * Extension-функція репозиторію, доступна з Java через {@code RateExtensionsKt.formattedHeader(repo)}.
 *
 * @return форматований заголовок модуля
 * @author Sviatoslav Opatsa
 */
fun JavaRateRepository.formattedHeader(): String =
    "[PROVIDER: ${JavaRateRepository.MODULE_CODE}]"