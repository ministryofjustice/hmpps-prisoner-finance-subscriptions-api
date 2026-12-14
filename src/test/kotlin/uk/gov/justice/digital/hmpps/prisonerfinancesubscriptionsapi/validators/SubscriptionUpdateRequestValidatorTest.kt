package uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.validators

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.request.UpdateSubscriptionRequest
import java.time.LocalDate

class SubscriptionUpdateRequestValidatorTest {

  val updatedBy = "UPDATED_USER"

  private val validator = SubscriptionUpdateRequestValidator()

  @Test
  fun `should return true when valid request provided`() {
    val updateSubscriptionRequest = UpdateSubscriptionRequest(
      startDate = LocalDate.now(),
      endDate = LocalDate.now().plusDays(30),
      updatedBy = updatedBy,
    )
    val ok = validator.isValid(updateSubscriptionRequest, null)
    assertThat(ok).isTrue()
  }

  @ParameterizedTest
  @CsvSource(
    "yesterday, 1, true",
    "today, 0, true",
    "last month, 30, false",
  )
  fun `should return false if the end date is in the past`(description: String, daysAgo: Long, expected: Boolean) {
    val updateSubscriptionRequest = UpdateSubscriptionRequest(
      startDate = LocalDate.now().minusDays(60),
      endDate = LocalDate.now().minusDays(daysAgo),
      updatedBy = updatedBy,
    )
    val ok = validator.isValid(updateSubscriptionRequest, null)
    assertThat(ok).isEqualTo(expected)
  }

  @Test
  fun `should return false if the start date is after the end date`() {
    val updateSubscriptionRequest = UpdateSubscriptionRequest(
      startDate = LocalDate.now().plusDays(30),
      endDate = LocalDate.now().plusDays(10),
      updatedBy = updatedBy,
    )

    val ok = validator.isValid(updateSubscriptionRequest, null)
    assertThat(ok).isFalse()
  }
}
