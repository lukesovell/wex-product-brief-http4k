package github.lukesovell.config

import org.koin.dsl.module

data class AppConfig(
    val server: Http4kServerConfig,
    val database: DatabaseConfig,
    val exchangeRates: ExchangeRateApiConfig
)

data class Http4kServerConfig(val port: Int)

data class DatabaseConfig(
    val url: String,
    val user: String,
    val password: String
)

data class ExchangeRateApiConfig(val url: String)

fun configModule(config: AppConfig) = module {
    single { config.database }
    single { config.exchangeRates }
}