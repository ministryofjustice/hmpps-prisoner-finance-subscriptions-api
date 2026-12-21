package uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.controller

import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.enums.ParameterIn
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.request.CreateSubscriptionPaymentRequest
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.response.CreateSubscriptionPaymentResponse
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.services.IdempotencyService
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.services.SubscriptionService
import java.util.UUID

@Tag(name = "Subscription Payments")
@RestController
class SubscriptionPaymentController(
  private val subscriptionService: SubscriptionService,
  private val idempotencyService: IdempotencyService,
) {

  @PostMapping("/subscriptions/{subscriptionId}/pay")
  fun paySubscription(
    @Parameter(
      name = "Idempotency-Key",
      `in` = ParameterIn.HEADER,
      required = true,
      description = "An Idempotency Key to ensure that subscription creation requests are not repeated",
    )
    @RequestHeader(
      "Idempotency-Key",
      required = true,
    )
    idempotencyKey: UUID,
    @PathVariable subscriptionId: String,
    @Valid @RequestBody request: CreateSubscriptionPaymentRequest,
  ): ResponseEntity<CreateSubscriptionPaymentResponse> {
    subscriptionService.paySubscription(subscriptionId, request, idempotencyKey)
    throw NotImplementedError()
  }
}
