package github.lukesovell.exchangeRate

import github.lukesovell.config.ExchangeRateApiConfig
import github.lukesovell.payments.constant.USD_CURRENCY_DESC
import org.http4k.client.OkHttp
import org.http4k.contract.openapi.OpenAPIJackson.auto
import org.http4k.core.Body
import org.http4k.core.HttpHandler
import org.http4k.core.Method
import org.http4k.core.Request
import org.http4k.core.Uri
import org.http4k.core.then
import org.http4k.filter.ClientFilters.SetBaseUriFrom
import java.math.BigDecimal
import java.math.RoundingMode

class ExchangeRateServiceImpl(
    config: ExchangeRateApiConfig,
    http: HttpHandler = OkHttp()
) : ExchangeRateService {

    private val http = SetBaseUriFrom(Uri.of(config.url)).then(http)
    private val responseLens = Body.auto<ExchangeRateResponse>().toLens()


    override fun convert(amount: BigDecimal, currency: String, date: String): BigDecimal {
        if (currency == USD_CURRENCY_DESC) {
            return amount
        }

        val exchangeRate = getExchangeRateForDate(currency, date)
        return (amount * exchangeRate).setScale(2, RoundingMode.HALF_UP)
    }

    private fun getExchangeRateForDate(currency: String, date: String): BigDecimal {
        val response = http(
            Request(Method.GET, "")
                .query("filter", "country_currency_desc:eq:$currency,record_date:lt:$date")
                .query("sort", "-record_date")
        )

        val responseDto =
            if (response.status.successful) responseLens(response)
            else error("Exchange Rate API call failed with status ${response.status}")

        val latestRate = responseDto.data.firstOrNull()
            ?: throw IllegalStateException("No exchange rate found for $currency before $date")

        return latestRate.exchangeRate
    }
}