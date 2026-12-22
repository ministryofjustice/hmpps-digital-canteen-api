package uk.gov.justice.digital.hmpps.digitalcanteenapi.service

import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaapiclient.generated.GetPrisonProductsResponse
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaapiclient.generated.ProductDetails
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaclient.MedusaProductClient

@Service
class MedusaProductService(
  private val medusaProductClient: MedusaProductClient,
) {

  // :todo will be fleshed out as we progress

  /**
   * Retrieves the products available to a specific prison.
   *
   * Results can be paginated using [limit] and [offset], and optionally filtered by [category].
   *
   * @param prisonId The unique identifier for the prison
   * @param limit The maximum number of products to return. If null, the client's default page size is used
   * @param offset The number of products to skip before results are returned, for pagination. If null, starts from the first product
   * @param category An optional category to filter products by. If null, products from all categories are returned
   *
   * @return A [GetPrisonProductsResponse] containing prison scoped products
   */
  fun getPrisonScopedProducts(
    prisonId: String,
    limit: Int? = null,
    offset: Int? = null,
    category: String? = null,
  ): GetPrisonProductsResponse = medusaProductClient.getPrisonScopedProducts(prisonId, limit, offset, category)

  /**
   * Retrieves the product details and pricing for a given product and prison.
   *
   * @param {string} productId - The unique identifier for the product.
   * @param {string} prisonId - The unique identifier for the prison, used to fetch the product's price from the price list.
   * @returns {object} productDetails The product details, including prison-specific pricing.
   */
  fun getProductDetails(
    productId: String,
    prisonId: String,
  ): ProductDetails = medusaProductClient.getProductDetails(productId, prisonId)
}
