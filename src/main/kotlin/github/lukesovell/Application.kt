package github.lukesovell

import com.sksamuel.hoplite.ConfigLoaderBuilder
import com.sksamuel.hoplite.addResourceSource
import github.lukesovell.config.AppConfig
import github.lukesovell.config.configModule
import github.lukesovell.config.configureDatabases
import github.lukesovell.payments.di.paymentModule
import github.lukesovell.payments.routes.paymentRoutes
import github.lukesovell.payments.service.PaymentService
import org.http4k.core.Method.GET
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.then
import org.http4k.filter.DebuggingFilters.PrintRequest
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.server.Undertow
import org.http4k.server.asServer
import org.koin.core.Koin
import org.koin.core.context.startKoin

fun debugRoutes() = routes(
    "/ping" bind GET to {
        Response(OK).body("pong")
    }
)

fun getApplicationRoutes(koin: Koin) = routes(
    debugRoutes(),
    paymentRoutes(koin.get<PaymentService>())
)

fun main() {
    val appConfig = loadAppConfig()

    configureDatabases(appConfig.database)

    val koin = startKoin {
        modules(configModule(appConfig), paymentModule)
    }.koin

    val server = PrintRequest()
        .then(getApplicationRoutes(koin))
        .asServer(Undertow(appConfig.server.port))
        .start()

    println("Server started on " + server.port())
}

fun loadAppConfig(): AppConfig {
    return ConfigLoaderBuilder.default()
        .addResourceSource("/application.yaml")
        .build()
        .loadConfigOrThrow<AppConfig>()
}
