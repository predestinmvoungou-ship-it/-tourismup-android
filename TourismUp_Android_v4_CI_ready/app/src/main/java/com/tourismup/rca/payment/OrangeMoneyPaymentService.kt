package com.tourismup.rca.payment

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.tourismup.rca.BuildConfig
import com.tourismup.rca.data.remote.PaymentInitResponse
import com.tourismup.rca.data.remote.PaymentRequest
import com.tourismup.rca.data.remote.PaymentStatusResponse
import com.tourismup.rca.data.remote.TourismUpApiService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrangeMoneyPaymentService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val apiService: TourismUpApiService
) {

    companion object {
        const val ORANGE_MONEY_USSD_CODE = "#144#"
        const val MERCHANT_CODE_PREFIX = "OMP"
    }

    /**
     * Initie un paiement Orange Money via l'API backend
     * Retourne l'URL de paiement ou lance USSD en fallback
     */
    suspend fun initiatePayment(
        amount: Int,
        orderId: String,
        description: String
    ): PaymentResult {
        return withContext(Dispatchers.IO) {
            try {
                val request = PaymentRequest(
                    amount = amount,
                    orderId = orderId,
                    returnUrl = "tourismup://payment/callback?order=$orderId",
                    cancelUrl = "tourismup://payment/cancel?order=$orderId",
                    notificationUrl = "${BuildConfig.API_BASE_URL}webhooks/orange-money"
                )

                val response = apiService.initiateOrangeMoneyPayment(request)

                if (response.isSuccessful) {
                    response.body()?.let { initResponse ->
                        PaymentResult.Success(
                            paymentUrl = initResponse.paymentUrl,
                            paymentToken = initResponse.paymentToken,
                            reference = initResponse.reference
                        )
                    } ?: PaymentResult.Error("Réponse vide du serveur")
                } else {
                    // Fallback USSD si API indisponible
                    PaymentResult.UssdFallback(
                        ussdCode = generateUSSDCode(amount, orderId)
                    )
                }
            } catch (e: Exception) {
                // Fallback USSD en cas d'erreur réseau
                PaymentResult.UssdFallback(
                    ussdCode = generateUSSDCode(amount, orderId)
                )
            }
        }
    }

    /**
     * Vérifie le statut d'un paiement
     */
    suspend fun checkPaymentStatus(reference: String): PaymentStatusResponse? {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.checkPaymentStatus(reference)
                if (response.isSuccessful) response.body() else null
            } catch (e: Exception) {
                null
            }
        }
    }

    /**
     * Lance l'application Orange Money ou USSD
     */
    fun launchPayment(paymentResult: PaymentResult) {
        when (paymentResult) {
            is PaymentResult.Success -> {
                // Ouvrir URL de paiement dans navigateur ou WebView
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(paymentResult.paymentUrl))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
            is PaymentResult.UssdFallback -> {
                // Lancer USSD
                val intent = Intent(Intent.ACTION_DIAL)
                intent.data = Uri.parse("tel:${paymentResult.ussdCode}")
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
            is PaymentResult.Error -> {
                // Gérer erreur
            }
        }
    }

    /**
     * Génère un code USSD pour paiement direct
     * Format: #144*1*1*MONTANT*CODE_MERCHANT#
     */
    // CORRECTION : Uri.encode() convertit '#' et '*' en '%23'/'%2A', ce qui casse
    // le code USSD une fois inséré dans une URI tel: (le composeur attend les
    // caractères littéraux '#' et '*', pas leur forme encodée en pourcentage).
    // Uri.parse("tel:...") n'a pas besoin que la partie USSD soit pré-encodée.
    private fun generateUSSDCode(amount: Int, orderId: String): String {
        val merchantCode = BuildConfig.ORANGE_MONEY_MERCHANT_KEY
        return "$ORANGE_MONEY_USSD_CODE*1*1*$amount*$merchantCode*$orderId#"
    }

    sealed class PaymentResult {
        data class Success(
            val paymentUrl: String,
            val paymentToken: String,
            val reference: String
        ) : PaymentResult()

        data class UssdFallback(
            val ussdCode: String
        ) : PaymentResult()

        data class Error(
            val message: String
        ) : PaymentResult()
    }
}
