package uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.repositories

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SubscriptionsPaymentsRepository : JpaRepository<SubscriptionsPaymentsRepository, UUID>
