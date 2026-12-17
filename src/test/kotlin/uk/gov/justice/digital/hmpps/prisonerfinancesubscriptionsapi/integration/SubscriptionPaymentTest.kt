package uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.integration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.test.web.reactive.server.expectBody
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.config.ROLE_PRISONER_FINANCE__SUBSCRIPTIONS__RW
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.integration.helpers.IntegrationTestHelpers.Companion.setIdempotencyKey
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.integration.wiremock.GeneralLedgerApiExtension
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.integration.wiremock.GeneralLedgerApiExtension.Companion.generalLedgerApi
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.integration.wiremock.HmppsAuthApiExtension
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.entities.SubAccountRef
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.enums.SubscriptionPaymentSchedule
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.generalledger.SubAccountResponse
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.request.CreateSubscriptionPaymentRequest
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.request.CreateSubscriptionRequest
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.response.CreateSubscriptionPaymentResponse
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.response.SubscriptionResponse
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@ExtendWith(GeneralLedgerApiExtension::class, HmppsAuthApiExtension::class)
class SubscriptionPaymentTest : IntegrationTestBase() {
  @BeforeEach
  fun setup() {
    integrationTestHelpers.clearDatabase()
  }

  @Nested
  inner class PaySubscription {
    val prisonNumber = "AD12345"
    val prisonId = "LEI"

    val createSubscriptionRequest = CreateSubscriptionRequest(
      legacyPaymentProfileId = 123456789,
      amount = 50,
      paymentSchedule = SubscriptionPaymentSchedule.MONDAY,
      startDate = LocalDate.now(),
      endDate = null,
      subscriptionType = "TELE",
      reference = "REF",
      createdBy = "USER",
      createdAt = Instant.now(),
      prisonId = prisonId,
      prisonNumber = prisonNumber,
      subAccountRef = SubAccountRef.SPENDS,
    )
    val subscriptionCreationidempotencyKey = UUID.randomUUID()

    lateinit var createdSubscriptionResponse: SubscriptionResponse

    @BeforeEach
    fun setup() {
      createdSubscriptionResponse = webTestClient.post().uri("/subscriptions")
        .headers(setAuthorisation(roles = listOf(ROLE_PRISONER_FINANCE__SUBSCRIPTIONS__RW)))
        .headers(setIdempotencyKey(subscriptionCreationidempotencyKey))
        .bodyValue(createSubscriptionRequest)
        .exchange()
        .expectStatus()
        .isCreated
        .expectBody<SubscriptionResponse>()
        .returnResult()
        .responseBody!!
    }

    val legacyTransactionId = 123456789L
    val prisonSubAccountReference = "2505:TELE"
    val glUUID = UUID.randomUUID()
    fun setupStubs() {
      val prisonerUUID = UUID.randomUUID()
      val prisonerSubAccountUUID = UUID.randomUUID()

      val prisonUUID = UUID.randomUUID()
      val prisonSubAccountUUID = UUID.randomUUID()

      generalLedgerApi.stubGetAccount(
        reference = prisonNumber,
        returnUuid = prisonerUUID,
        subAccounts = listOf(
          SubAccountResponse(
            id = prisonerSubAccountUUID,
            reference = "SPENDS",
            parentAccountId = prisonerUUID,
            createdBy = "",
            createdAt = Instant.now(),
          ),
        ),
      )

      generalLedgerApi.stubGetAccount(
        reference = prisonId,
        returnUuid = prisonUUID,
        subAccounts = listOf(
          SubAccountResponse(
            id = prisonSubAccountUUID,
            reference = prisonSubAccountReference,
            parentAccountId = prisonUUID,
            createdBy = "",
            createdAt = Instant.now(),
          ),
        ),
      )

      generalLedgerApi.stubPostTransaction(
        debtorSubAccountUuid = prisonerSubAccountUUID.toString(),
        creditorSubAccountUuid = prisonSubAccountUUID.toString(),
        returnUUID = glUUID,
        postings = emptyList(),
        amount = 50,
        legacyTransactionId = legacyTransactionId.toString(),
      )
    }

    @Test
    fun `Should return 200 ok when sent a valid payment`() {
      val idempotencyKey = UUID.randomUUID()
      val createSubscriptionPaymentRequest = CreateSubscriptionPaymentRequest(
        amount = 50,
        legacyTransactionId = legacyTransactionId,
        createdAt = Instant.now(),
        createdBy = "TEST_USER",
        description = "Payment for subscription",
        entrySequence = 1,
        isReversal = false,
        prisonSubAccountReference = prisonSubAccountReference,
      )

      val body = webTestClient.post().uri("/subscriptions/${createdSubscriptionResponse.id}/pay")
        .headers(setAuthorisation(roles = listOf(ROLE_PRISONER_FINANCE__SUBSCRIPTIONS__RW)))
        .headers(setIdempotencyKey(idempotencyKey))
        .bodyValue(createSubscriptionPaymentRequest)
        .exchange()
        .expectStatus()
        .isOk
        .expectBody<CreateSubscriptionPaymentResponse>()
        .returnResult()
        .responseBody!!

      assertThat(body.transactionId).isEqualTo(glUUID)
    }
  }
}
