package uk.gov.justice.digital.hmpps.digitalcanteenapi.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.http.ResponseEntity
import reactor.core.publisher.Mono
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.prisonersearchclient.PrisonerSearchClient
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.prisonfinance.PrisonFinanceClient
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.prisonfinance.generated.Account
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.prisonfinance.generated.AddHoldTransaction
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.prisonfinance.generated.HoldDetails
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.prisonfinance.generated.ReleaseHoldAndCreateTransaction
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.prisonfinance.generated.ReleaseHoldTransaction
import uk.gov.justice.digital.hmpps.digitalcanteenapi.client.prisonfinance.generated.Transaction
import uk.gov.justice.digital.hmpps.digitalcanteenapi.integration.HOLD_NUMBER
import uk.gov.justice.digital.hmpps.digitalcanteenapi.integration.OFFENDER_BOOKING_ID
import uk.gov.justice.digital.hmpps.digitalcanteenapi.integration.PRISONER_NUMBER
import uk.gov.justice.digital.hmpps.digitalcanteenapi.integration.PRISON_ID
import uk.gov.justice.digital.hmpps.digitalcanteenapi.integration.TestFixture
import java.math.BigDecimal

class PrisonFinanceServiceTest {

  private val prisonFinanceClient: PrisonFinanceClient = mock()
  private val prisonerSearchClient: PrisonerSearchClient = mock()
  private val service = PrisonFinanceService(prisonerSearchClient, prisonFinanceClient)

  @Test
  fun `getPrisonerBalance builds request correctly and calls client`() {
    // Given
    val prisoner = TestFixture.Prisoner()
    val account = Account(
      spends = BigDecimal.valueOf(1000),
      cash = BigDecimal.valueOf(0),
      savings = BigDecimal.valueOf(0),
      damageObligations = BigDecimal.valueOf(0),
      currency = "GBP",
    )

    whenever(prisonerSearchClient.getPrisoner(PRISONER_NUMBER))
      .thenReturn(Mono.just(prisoner))
    whenever(prisonFinanceClient.getPrisonerBalance(OFFENDER_BOOKING_ID))
      .thenReturn(Mono.just(account))

    // When
    val result = service.getPrisonerBalance(PRISONER_NUMBER).block()!!

    // Then
    verify(prisonerSearchClient).getPrisoner(PRISONER_NUMBER)
    verify(prisonFinanceClient).getPrisonerBalance(OFFENDER_BOOKING_ID)

    assertNotNull(result)
    assertEquals(100000, result.spendsPence)
    assertEquals(0, result.cashPence)
    assertEquals(0, result.savingsPence)
    assertEquals(0, result.damageObligationsPence)
    assertEquals("GBP", result.currency)
  }

  @Test
  fun `addHold builds request correctly and calls client`() {
    // Given
    val prisonId = PRISON_ID
    val offenderNo = PRISONER_NUMBER
    // val clientRequest = AddHoldClientRequest(amount = 10.5)

    val expectedResponse = HoldDetails(holdNumber = 123)
    whenever(prisonFinanceClient.addHold(any(), any(), any()))
      .thenReturn(expectedResponse)

    // When
    val result = service.addHold(prisonId, offenderNo, 1050)

    // Then
    val captor = argumentCaptor<AddHoldTransaction>()

    verify(prisonFinanceClient).addHold(
      eq(prisonId),
      eq(offenderNo),
      captor.capture(),
    )

    val request = captor.firstValue

    // Static fields
    assertEquals("HOLD", request.description)
    assertEquals(1050, request.amount)
    assertEquals(offenderNo, request.clientName)

    // Generated fields
    assertTrue(request.clientTransactionId.length > "CLIENT-".length)
    assertTrue(request.clientUniqueReference.length > "CLIENT-".length)

    // Response passthrough
    assertEquals(expectedResponse, result)
  }

  @Test
  fun `releaseHold builds request correctly and calls client`() {
    // Given
    val prisonId = PRISON_ID
    val offenderNo = PRISONER_NUMBER
    val holdNumber = HOLD_NUMBER

    val expectedResponse = ResponseEntity.noContent().build<Void>()
    whenever(prisonFinanceClient.releaseHold(any(), any(), any(), any()))
      .thenReturn(expectedResponse)

    // When
    val result = service.releaseHold(prisonId, offenderNo, holdNumber)

    // Then
    val captor = argumentCaptor<ReleaseHoldTransaction>()

    verify(prisonFinanceClient).releaseHold(
      eq(prisonId),
      eq(offenderNo),
      eq(holdNumber),
      captor.capture(),
    )

    val request = captor.firstValue

    // Static fields
    assertEquals("Remove HOLD", request.description)
    assertEquals(offenderNo, request.clientName)

    // Response passthrough
    assertEquals(expectedResponse, result)
  }

  @Test
  fun `releaseHoldCreateTransaction builds request correctly and calls client`() {
    // Given
    val prisonId = PRISON_ID
    val offenderNo = PRISONER_NUMBER
    val holdNumber = HOLD_NUMBER
    val clientRequest = ReleaseHoldAndCreateTransaction(
      type = ReleaseHoldAndCreateTransaction.Type.PHONE,
      createDescription = "Pin phone credit",
      clientTransactionId = "test-transaction-id",
      removeClientUniqueReference = "test-remove-ref",
      createClientUniqueReference = "test-create-ref",
    )

    val expectedResponse = Transaction(id = "111-1")
    whenever(prisonFinanceClient.releaseHoldCreateTransaction(any(), any(), any(), any()))
      .thenReturn(expectedResponse)

    // When
    val result = service.releaseHoldAndCreateTransaction(prisonId, offenderNo, holdNumber, clientRequest.type)

    // Then
    val captor = argumentCaptor<ReleaseHoldAndCreateTransaction>()

    verify(prisonFinanceClient).releaseHoldCreateTransaction(
      eq(prisonId),
      eq(offenderNo),
      eq(holdNumber),
      captor.capture(),
    )

    val request = captor.firstValue

    // Static fields
    assertEquals("Remove HOLD", request.removeDescription)
    assertEquals(request.type, request.type)
    assertEquals("HOLD for PHONE", request.createDescription)
    assertEquals(offenderNo, request.clientName)

    // Response passthrough
    assertEquals(expectedResponse, result)
  }
}
