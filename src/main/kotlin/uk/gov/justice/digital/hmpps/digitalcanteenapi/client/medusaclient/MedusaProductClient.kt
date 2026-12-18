package uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaclient

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.HttpStatusCode
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaapiclient.generated.GetPrisonProductsResponse
import uk.gov.justice.digital.hmpps.digitalcanteenapi.config.UpstreamException

@Component
class MedusaProductClient(
  @Qualifier("medusaInternalWebClient") private val medusaInternalClient: WebClient,
) {

  companion object {
    val logger: Logger = LoggerFactory.getLogger(MedusaProductClient::class.java)
    private const val GET_PRISON_SCOPED_PRODUCTS_URI = "/internal/canteen/products/{prisonId}/prison-products"
  }

  fun getPrisonScopedProducts(
    prisonId: String,
    limit: Int? = null,
    offset: Int? = null,
    category: String? = null,
  ): GetPrisonProductsResponse = medusaInternalClient
    .get()
    .uri {
      it.path(GET_PRISON_SCOPED_PRODUCTS_URI)
        .apply {
          limit?.let { v -> queryParam("limit", v) }
          offset?.let { v -> queryParam("offset", v) }
          category?.let { v -> queryParam("category", v) }
        }
        .build(prisonId)
    }
    .retrieve()
    .onStatus(HttpStatusCode::isError) { response ->
      response
        .bodyToMono(String::class.java)
        .map { body ->
          UpstreamException(
            "Failed to fetch products. Status=${response.statusCode()}, Body=$body",
          )
        }
    }
    .bodyToMono(GetPrisonProductsResponse::class.java)
    .block()
    ?: throw UpstreamException(
      "Medusa returned an empty response when fetching products",
    )
}
