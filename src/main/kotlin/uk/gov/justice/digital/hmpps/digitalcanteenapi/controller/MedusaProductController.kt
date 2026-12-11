package uk.gov.justice.digital.hmpps.digitalcanteenapi.controller

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import uk.gov.justice.digital.hmpps.digitalcanteenapi.service.MedusaProductService
import java.math.BigDecimal

@Tag(
  name = "Prisoner payment controller",
  description = "Prisoner finance and payment operations",
)
@RestController
@Validated
@PreAuthorize("hasRole('ROLE_PIN_PHONE_CREDIT_API')")
@RequestMapping(value = ["/api"], produces = [MediaType.APPLICATION_JSON_VALUE])
@Tag(
  name = "Canteen Order",
  description = "Canteen medusa endpoints for order operations",
)
class MedusaProductController(
  private val medusaProductService: MedusaProductService,
) {

  @Operation(summary = "Get the products corresponding to prison")
  @ApiResponses(
    value = [
      ApiResponse(responseCode = "200", description = "Prison products successfully returned"),
      ApiResponse(responseCode = "404", description = "Prison not configured"),
      ApiResponse(responseCode = "500", description = "Internal server error"),
    ],
  )
  @GetMapping("/prison-products/{prisonId}", produces = [MediaType.APPLICATION_JSON_VALUE])
  fun getPrisonProducts(
    @PathVariable prisonId: String,
    @RequestParam(required = false) limit: Int?,
    @RequestParam(required = false) offset: Int?,
    @RequestParam(required = false) category: String?,
  ): PrisonProductsResponse = medusaProductService.getPrisonScopedProducts(prisonId, limit, offset, category)

  data class PrisonProductsResponse(
    val products: List<PrisonProduct>,
    val categories: List<ProductCategory>,
    val count: Int,
    val limit: Int,
    val offset: Int,
    @JsonProperty("prison")
    val prisonId: String,
  )

  data class ProductCategory(
    val name: String,
    val count: Int,
  )

  data class PrisonProduct(
    val id: String,
    val title: String,
    val subtitle: String?,
    val description: String?,
    val thumbnail: String?,
    val selectionCategory: String,
    val variantId: String?,
    val sku: String?,
    val price: BigDecimal?,
    val currencyCode: String,
    val isPrisonPrice: Boolean,
    val priceListId: String?,
  )
}