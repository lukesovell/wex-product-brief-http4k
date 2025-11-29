package github.lukesovell

import com.sksamuel.hoplite.ConfigLoaderBuilder
import com.sksamuel.hoplite.addResourceSource
import github.lukesovell.config.AppConfig
import github.lukesovell.config.configModule
import github.lukesovell.config.JacksonMessage
import github.lukesovell.config.jacksonMessageLens
import github.lukesovell.payments.di.paymentModule
import org.http4k.contract.contract
import org.http4k.contract.openapi.ApiInfo
import org.http4k.contract.openapi.v3.OpenApi3
import org.http4k.core.HttpHandler
import org.http4k.core.Method.GET
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.then
import org.http4k.core.with
import org.http4k.filter.DebuggingFilters.PrintRequest
import org.http4k.lens.Query
import org.http4k.lens.int
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.security.ApiKeySecurity
import org.http4k.server.Undertow
import org.http4k.server.asServer
import org.koin.core.context.startKoin

val app: HttpHandler = routes(
    "/ping" bind GET to {
        Response(OK).body("pong")
    },

    "/formats/json/jackson" bind GET to {
        Response(OK).with(jacksonMessageLens of JacksonMessage("Barry", "Hello there!"))
    },

    "/testing/kotest" bind GET to {request ->
        Response(OK).body("Echo '${request.bodyString()}'")
    },

    "/contract/api/v1" bind contract {
        renderer = OpenApi3(ApiInfo("Application API", "v1.0"))
    
        // Return Swagger API definition under /contract/api/v1/swagger.json
        descriptionPath = "/swagger.json"
    
        // You can use security filter tio protect routes
        security = ApiKeySecurity(Query.int().required("api"), { it == 42 }) // Allow only requests with &api=42
    
        // Add contract routes
        routes += ExampleContractRoute()
    }
)

fun main() {
    val appConfig = loadAppConfig() // Hoplite

    startKoin {
        modules(configModule(appConfig), paymentModule)
    }

    val printingApp: HttpHandler = PrintRequest().then(app)
    val server = printingApp.asServer(Undertow(appConfig.server.port)).start()

    println("Server started on " + server.port())
}

fun loadAppConfig(): AppConfig {
    return ConfigLoaderBuilder.default()
        .addResourceSource("/application.yaml")
        .build()
        .loadConfigOrThrow<AppConfig>()
}
