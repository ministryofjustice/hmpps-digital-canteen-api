package uk.gov.justice.digital.hmpps.digitalcanteenapi.service

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaapiclient.generated.CancelDraftOrderRequest
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaapiclient.generated.CreateDraftOrderRequest
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaapiclient.generated.CreateDraftOrderResponse
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaapiclient.generated.GetDraftOrderResponse
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaclient.MedusaOrderClient
import kotlin.String

@Service
class MedusaOrderService(
  private val medusaOrderClient: MedusaOrderClient,
) {

  companion object {
    private val log: Logger = LoggerFactory.getLogger("MedusaOrderService")
  }

  fun createDraftOrder(createDraftOrderRequest: CreateDraftOrderRequest, cartId: String): CreateDraftOrderResponse {
    // todo: payment calls tbc

    return medusaOrderClient.createDraftOrder(createDraftOrderRequest, cartId)
  }

  fun getDraftOrder(orderId: String): GetDraftOrderResponse = medusaOrderClient.getDraftOrder(orderId)

  fun cancelOrder(cancelDraftOrderRequest: CancelDraftOrderRequest): ResponseEntity<Map<String, String>> {
    // todo: payment calls tbc

    return medusaOrderClient.cancelOrder(cancelDraftOrderRequest)
  }
}
