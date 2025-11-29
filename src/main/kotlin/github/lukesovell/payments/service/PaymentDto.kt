package github.lukesovell.payments.service


data class PaymentDto(
    val id: String,
    val description: String,
    val transactionDate: Long,
    val purchaseAmount: String,
    val currency: String
)

data class CreatePaymentDto(
    val description: String,
    val transactionDate: Long,
    val purchaseAmount: String
)