package uk.gov.justice.digital.hmpps.digitalcanteenapi.service

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaapiclient.generated.GetPrisonProductsResponse
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaclient.MedusaProductClient

class MedusaProductServiceTest {

  private val medusaProductClient: MedusaProductClient = mock()
  private val service = MedusaProductService(medusaProductClient)

  @Test
  fun `getPrisonScopedProducts - returns response from client`() {
    val response = productsResponse()
    whenever(medusaProductClient.getPrisonScopedProducts(PRISON_ID, null, null, null)).thenReturn(response)

    val result = service.getPrisonScopedProducts(PRISON_ID)

    assertThat(result).isEqualTo(response)
    verify(medusaProductClient).getPrisonScopedProducts(PRISON_ID, null, null, null)
  }

  @Test
  fun `getPrisonScopedProducts - passes limit, offset and category to client`() {
    val response = productsResponse(category = "FRUIT", limit = 10, offset = 20)
    whenever(medusaProductClient.getPrisonScopedProducts(PRISON_ID, 10, 20, "FRUIT")).thenReturn(response)

    val result = service.getPrisonScopedProducts(PRISON_ID, limit = 10, offset = 20, category = "FRUIT")

    assertThat(result).isEqualTo(response)
    verify(medusaProductClient).getPrisonScopedProducts(PRISON_ID, 10, 20, "FRUIT")
  }

  private fun productsResponse(
    category: String? = null,
    limit: Int = 50,
    offset: Int = 0,
  ) = GetPrisonProductsResponse(
    prison = PRISON_ID,
    regionId = "reg_01",
    salesChannelId = "sc_01",
    category = category,
    categories = emptyList(),
    count = 0,
    limit = limit,
    offset = offset,
    products = emptyList(),
  )

  companion object {
    private const val PRISON_ID = "MDI"
  }
}
