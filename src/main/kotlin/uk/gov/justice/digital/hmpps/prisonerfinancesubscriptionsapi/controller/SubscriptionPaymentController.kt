package uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.controller

import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.request.CreateSubscriptionPaymentRequest

@Tag(name = "Subscription Payments")
@RestController
class SubscriptionPaymentController {

  @PostMapping("/subscriptions/{subscriptionId}/pay")
  fun paySubscription(
    @PathVariable subscriptionId: String,
    @Valid @RequestBody request: CreateSubscriptionPaymentRequest,
  ): ResponseEntity<Void> = ResponseEntity.ok().build()
}
