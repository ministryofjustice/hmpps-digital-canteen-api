package uk.gov.justice.digital.hmpps.digitalcanteenapi.integration.client

import com.github.tomakehurst.wiremock.client.WireMock.absent
import com.github.tomakehurst.wiremock.client.WireMock.equalTo
import com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.web.reactive.function.client.WebClient
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaclient.MedusaProductClient
import uk.gov.justice.digital.hmpps.digitalcanteenapi.config.UpstreamException
import uk.gov.justice.digital.hmpps.digitalcanteenapi.integration.wiremock.MedusaMockServer

class MedusaProductClientTest {
  private lateinit var client: MedusaProductClient

  @BeforeEach
  fun resetMocks() {
    server.resetAll()
    val webClient = WebClient.create("http://localhost:${server.port()}")
    client = MedusaProductClient(webClient)
  }

  @Test
  fun `getPrisonScopedProducts - successfully retrieves products for a prison`() {
    server.stubGetPrisonScopedProducts(PRISON_ID)

    val result = client.getPrisonScopedProducts(PRISON_ID)

    assertThat(result).isNotNull
    assertThat(result.products).hasSize(1)
    assertThat(result.products.get(0).title).isEqualTo("Banana")
  }

  @Test
  fun `getPrisonScopedProducts - does not send query params when none provided`() {
    server.stubGetPrisonScopedProducts(PRISON_ID)

    client.getPrisonScopedProducts(PRISON_ID)

    server.verify(
      getRequestedFor(urlPathEqualTo(productsPath(PRISON_ID)))
        .withQueryParam("limit", absent())
        .withQueryParam("offset", absent())
        .withQueryParam("category", absent()),
    )
  }

  @Test
  fun `getPrisonScopedProducts - sends limit, offset and category as query params`() {
    server.stubGetPrisonScopedProducts(PRISON_ID)

    client.getPrisonScopedProducts(PRISON_ID, limit = 10, offset = 20, category = "fruit")

    server.verify(
      getRequestedFor(urlPathEqualTo(productsPath(PRISON_ID)))
        .withQueryParam("limit", equalTo("10"))
        .withQueryParam("offset", equalTo("20"))
        .withQueryParam("category", equalTo("fruit")),
    )
  }

  @Test
  fun `getPrisonScopedProducts - only sends the query params that are provided`() {
    server.stubGetPrisonScopedProducts(PRISON_ID)

    client.getPrisonScopedProducts(PRISON_ID, category = "fruit")

    server.verify(
      getRequestedFor(urlPathEqualTo(productsPath(PRISON_ID)))
        .withQueryParam("category", equalTo("fruit"))
        .withQueryParam("limit", absent())
        .withQueryParam("offset", absent()),
    )
  }

  @Test
  fun `getPrisonScopedProducts - throws UpstreamException when Medusa returns an error`() {
    server.stubProductsError(
      status = 500,
      body = "Internal error",
      url = "/internal/canteen/products/$PRISON_ID/prison-products",
    )

    assertThatThrownBy { client.getPrisonScopedProducts(PRISON_ID) }
      .isInstanceOf(UpstreamException::class.java)
      .hasMessageContaining("Failed to fetch products")
      .hasMessageContaining("500")
      .hasMessageContaining("Internal error")
  }

  @Test
  fun `getPrisonScopedProducts - throws UpstreamException when Medusa returns a 404`() {
    server.stubProductsError(
      status = 404,
      body = "Prison not found",
      url = "/internal/canteen/products/$PRISON_ID/prison-products",
    )

    assertThatThrownBy { client.getPrisonScopedProducts(PRISON_ID) }
      .isInstanceOf(UpstreamException::class.java)
      .hasMessageContaining("404")
      .hasMessageContaining("Prison not found")
  }

  @Test
  fun `getProductDetails - returns product details`() {
    server.stubGetProductDetails(PRODUCT_ID)
    val result = client.getProductDetails(PRODUCT_ID, PRISON_ID)

    assertThat(result).isNotNull
    assertThat(result.id).isEqualTo(PRODUCT_ID)
    assertThat(result.title).isEqualTo("12pk Mini Cookie Creams")
    assertThat(result.nutrition).isNotNull
  }

  @Test
  fun `getProductDetails - throws UpstreamException when Medusa returns an error`() {
    server.stubProductsError(status = 500, body = "Internal error", url = "/internal/canteen/products/$PRODUCT_ID")

    assertThatThrownBy { client.getProductDetails(PRODUCT_ID, PRISON_ID) }
      .isInstanceOf(UpstreamException::class.java)
      .hasMessageContaining("Failed to fetch product details")
      .hasMessageContaining("500")
      .hasMessageContaining("Internal error")
  }

  @Test
  fun `getProductDetails -throws UpstreamException when product not found`() {
    server.stubProductsError(status = 404, body = "Product not found", url = "/internal/canteen/products/$PRODUCT_ID")
    assertThatThrownBy { client.getProductDetails(PRODUCT_ID, PRISON_ID) }
      .isInstanceOf(UpstreamException::class.java)
      .hasMessageContaining("404")
      .hasMessageContaining("Product not found")
  }

  @Test
  fun `getProductDetails - throws UpstreamException when when prison not found`() {
    server.stubProductsError(status = 404, body = "Prison not found", url = "/internal/canteen/products/$PRODUCT_ID")

    assertThatThrownBy { client.getProductDetails(PRODUCT_ID, PRISON_ID) }
      .isInstanceOf(UpstreamException::class.java)
      .hasMessageContaining("404")
      .hasMessageContaining("Prison not found")
  }

  companion object {
    private const val PRISON_ID = "MDI"
    private const val PRODUCT_ID = "prod_01MAEQ72K4QXBJWECZNV5FDTZ7"

    private fun productsPath(prisonId: String) = "/internal/canteen/products/$prisonId/prison-products"

    @JvmField
    internal val server = MedusaMockServer()

    @BeforeAll
    @JvmStatic
    fun startMocks() {
      server.start()
    }

    @AfterAll
    @JvmStatic
    fun stopMocks() {
      server.stop()
    }
  }
}
