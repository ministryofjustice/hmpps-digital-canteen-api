package uk.gov.justice.digital.hmpps.digitalcanteenapi.service

import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.createproduct.generated.ProductBatchRequest
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaclient.MedusaProductIngestionClient
import uk.gov.justice.digital.hmpps.digitalcanteenapi.model.MedusaProduct
import uk.gov.justice.digital.hmpps.digitalcanteenapi.model.importlpl.BatchProductsRequest
import uk.gov.justice.digital.hmpps.digitalcanteenapi.model.importlpl.CreatePriceListDto
import uk.gov.justice.digital.hmpps.digitalcanteenapi.model.importlpl.SalesChannelProduct

@Service
class MedusaProductIngestionService(
  private val medusaProductIngestionClient: MedusaProductIngestionClient,
) {

  fun batchProducts(request: ProductBatchRequest) = medusaProductIngestionClient.batchProducts(request)

  fun getRegions(prisonId: String) = medusaProductIngestionClient.getRegions(prisonId)

  fun getSalesChannel(prisonId: String) = medusaProductIngestionClient.getSalesChannel(prisonId)

  fun findPriceList(prisonCode: String) = medusaProductIngestionClient.findPriceList(prisonCode)

  fun deletePriceList(priceListId: String) = medusaProductIngestionClient.deletePriceList(priceListId)

  fun updateSalesChannelProducts(salesChannelId: String, request: BatchProductsRequest) = medusaProductIngestionClient.updateSalesChannelProducts(salesChannelId, request)

  fun createPriceList(priceList: CreatePriceListDto, prisonId: String) = medusaProductIngestionClient.createPriceList(priceList, prisonId)

  fun getAllProducts(): List<MedusaProduct> {
    var products = mutableListOf<MedusaProduct>()
    var offset = 0
    val limit = 250
    while (true) {
      val response = medusaProductIngestionClient.getProducts(limit, offset)
      products += response.products
      if (response.products.size < limit) {
        break
      }
      offset += limit
    }
    return products
  }

  fun getSalesChannelProductIds(
    salesChannelId: String,
  ): Set<String> {
    var productIds = mutableListOf<SalesChannelProduct>()
    var offset = 0
    val limit = 250

    while (true) {
      val response = medusaProductIngestionClient.getSalesChannelProductIds(salesChannelId, limit, offset)
      productIds += response.products

      if (response.products.size < limit) {
        break
      }
      offset += limit
    }

    return productIds.map { it.id }.toSet()
  }
}
