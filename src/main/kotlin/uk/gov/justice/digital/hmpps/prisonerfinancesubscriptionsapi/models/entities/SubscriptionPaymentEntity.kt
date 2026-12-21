package uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.enums.PostingType
import java.time.Instant
import java.util.UUID

@Entity
@Table(
  name = "subscription_payments",
)
class SubscriptionPaymentEntity(

  @Id
  @Column(name = "subscription_payment_id", nullable = false, unique = true)
  var id: UUID = UUID.randomUUID(),

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "subscription_id", nullable = false)
  var subscription: SubscriptionEntity,

  @Column(name = "transaction_id", nullable = false, unique = true)
  var transactionId: UUID,

  // the posting for the prisoner subAccount
  @Enumerated(EnumType.STRING)
  @Column(name = "posting_type", nullable = false, unique = false)
  var prisonerPostingType: PostingType,

  @Column(name = "amount", nullable = false, unique = false)
  var amount: Long,

  @Column(name = "timestamp", nullable = false, unique = false)
  var timestamp: Instant,

  @Column(name = "created_by", nullable = false, unique = false)
  var createdBy: String,

  @Column(name = "idempotency_key", nullable = true, unique = true)
  var idempotencyKey: UUID?,
)
