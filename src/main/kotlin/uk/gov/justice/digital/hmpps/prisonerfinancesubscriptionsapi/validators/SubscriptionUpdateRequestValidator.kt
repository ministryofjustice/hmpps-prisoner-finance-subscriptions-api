package uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.validators

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.request.UpdateSubscriptionRequest
import java.time.LocalDate

class SubscriptionUpdateRequestValidator : ConstraintValidator<ValidSubscriptionUpdateRequest, UpdateSubscriptionRequest> {

  override fun isValid(request: UpdateSubscriptionRequest?, p1: ConstraintValidatorContext?): Boolean {
    if (request == null) return false

    // yesterday is required because sometimes they are updated close to midnight, and we received them the next day
    val yesterday = LocalDate.now().minusDays(10)
    if (request.endDate != null && request.endDate.isBefore(yesterday)) return false

    if (request.endDate != null && request.endDate.isBefore(request.startDate)) return false

    return true
  }
}
