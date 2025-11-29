package github.lukesovell.payments.routes

import github.lukesovell.payments.constant.USD_CURRENCY_DESC
import github.lukesovell.payments.service.CreatePaymentDto
import github.lukesovell.payments.service.PaymentDto
import github.lukesovell.payments.service.PaymentService
import kotlinx.coroutines.runBlocking
import org.http4k.contract.openapi.OpenAPIJackson.auto
import org.http4k.core.Body
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Response
import org.http4k.core.Status.Companion.CREATED
import org.http4k.core.Status.Companion.OK
import org.http4k.core.with
import org.http4k.routing.bind
import org.http4k.routing.path
import org.http4k.routing.routes

val paymentDtoLens = Body.auto<PaymentDto>().toLens()
val createPaymentDtoLens = Body.auto<CreatePaymentDto>().toLens()

fun paymentRoutes(service: PaymentService) = routes(
    "/payments/{id}" bind GET to { request ->
        val id = request.path("id")!!
        val currency = request.query("currency") ?: USD_CURRENCY_DESC
        val paymentDto = runBlocking { service.getByIdInCurrency(id, currency) }
        Response(OK).with(paymentDtoLens of paymentDto)
    },

    "/payments" bind POST to { request ->
        val payment = createPaymentDtoLens(request)
        val createdPayment = service.createPayment(payment)
        Response(CREATED).with(paymentDtoLens of createdPayment)
    }
)