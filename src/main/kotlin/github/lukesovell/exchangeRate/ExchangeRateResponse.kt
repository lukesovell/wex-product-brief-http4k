package github.lukesovell.exchangeRate

import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.LocalDate

data class ExchangeRateResponse(
    val data: List<ExchangeRate>
)

data class ExchangeRate(
    @JsonProperty("country_currency_desc") val countryCurrencyDesc: String,
    @JsonProperty("exchange_rate") val exchangeRate: BigDecimal,
    @JsonProperty("record_date") val recordDate: LocalDate
)