package uk.gov.justice.digital.hmpps.digitalcanteenapi.controller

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
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaapiclient.generated.GetPrisonProductsResponse
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.medusaapiclient.generated.ProductDetails
import uk.gov.justice.digital.hmpps.digitalcanteenapi.service.MedusaProductService

@Tag(
  name = "Prison product controller",
  description = "Prison product operations",
)
@RestController
@Validated
@PreAuthorize("hasRole('ROLE_PIN_PHONE_CREDIT_API')")
@RequestMapping(value = ["/api"], produces = [MediaType.APPLICATION_JSON_VALUE])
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
  ): GetPrisonProductsResponse = medusaProductService.getPrisonScopedProducts(prisonId, limit, offset, category)

  @Operation(summary = "Get the product details for given product ID")
  @ApiResponses(
    value = [
      ApiResponse(responseCode = "200", description = "Prison product details successfully returned"),
      ApiResponse(responseCode = "404", description = "Prison not configured"),
      ApiResponse(responseCode = "500", description = "Internal server error"),
    ],
  )
  @GetMapping("/products/{productId}", produces = [MediaType.APPLICATION_JSON_VALUE])
  fun getProductDetails(
    @PathVariable productId: String,
    @RequestParam prisonId: String,
  ): ProductDetails = medusaProductService.getProductDetails(productId, prisonId)
}
