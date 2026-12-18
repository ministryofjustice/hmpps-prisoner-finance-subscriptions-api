package uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.clients

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClientResponseException
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.clients.generalledger.AccountControllerApi
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.clients.generalledger.SubAccountControllerApi
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.clients.generalledger.TransactionControllerApi
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.config.CustomException
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.generalledger.AccountResponse
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.generalledger.CreateTransactionRequest
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.generalledger.PagedResponseSearchTransactionResponse
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.generalledger.SubAccountBalanceResponse
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.generalledger.SubAccountResponse
import uk.gov.justice.digital.hmpps.prisonerfinancesubscriptionsapi.models.generalledger.TransactionResponse
import java.util.UUID

@Component
class GeneralLedgerApiClient(
  private val accountApi: AccountControllerApi,
  private val subAccountApi: SubAccountControllerApi,
  private val transactionApi: TransactionControllerApi,
) {

  private fun <T> handleExceptions(
    block: () -> T,
    message400: String = "Bad Request from General Ledger",
    message404: String = "Not found",
    message502: String = "Bad Gateway - General Ledger Unreachable or throwing an error",
    message500: String = "Unexpected Error",
  ): T {
    try {
      return block()
    } catch (e: WebClientResponseException) {
      when {
        e.statusCode == HttpStatus.BAD_REQUEST && e.responseBodyAsString.contains("Page requested is out of range") ->
          throw CustomException(message = "Page requested is out of range", status = HttpStatus.BAD_REQUEST)

        e.statusCode == HttpStatus.BAD_REQUEST -> throw CustomException(message400, HttpStatus.BAD_REQUEST, e)

        e.statusCode == HttpStatus.NOT_FOUND -> throw CustomException(message404, HttpStatus.NOT_FOUND, e)

        e.statusCode == HttpStatus.INTERNAL_SERVER_ERROR -> throw CustomException(message502, HttpStatus.BAD_GATEWAY, e)

        else -> throw CustomException(message500, HttpStatus.INTERNAL_SERVER_ERROR, e)
      }
    }
  }

  private companion object {
    private val log = LoggerFactory.getLogger(this::class.java)
  }

  // GET /accounts?reference={reference}
  fun findAccountByReference(reference: String): AccountResponse? = accountApi.getAccounts(reference)
    .block()
    ?.firstOrNull()

  // GET /sub-accounts/{accountId}/balance
  fun findSubAccountBalanceByAccountId(accountId: UUID): SubAccountBalanceResponse? {
    val response = handleExceptions(
      block = {
        subAccountApi.getSubAccountBalance(accountId)
          .block()
      },
    )
    return response ?: throw IllegalStateException("Received null response when finding sub-account balance for $accountId")
  }

  // GET /sub-accounts?reference={subRef}&accountReference={parentRef}
  fun findSubAccount(parentReference: String, subAccountReference: String): SubAccountResponse? = subAccountApi.findSubAccounts(subAccountReference, parentReference)
    .block()
    ?.firstOrNull()

  // POST /transactions
  fun postTransaction(request: CreateTransactionRequest, idempotencyKey: UUID): UUID {
    log.info("Posting transaction. NOMIS transactionId: ${request.legacyTransactionId}. NOMIS entrySequence ${request.entrySequence}. Key: $idempotencyKey")

    val response = handleExceptions(
      {
        transactionApi.postTransaction(idempotencyKey, request)
          .block()
      },
    )

    return response?.id
      ?: throw IllegalStateException("New GL API returned null body for transaction ${request.reference}")
  }

  // GET /transactions/transactionUUID
  fun getTransaction(transactionUUID: UUID): TransactionResponse? = transactionApi.getTransactionById(transactionUUID).block()

  // POST /transactions/search
  fun searchTransactions(glTransactionUUIDs: List<UUID>, pageNumber: Int, pageSize: Int): PagedResponseSearchTransactionResponse {
    var response = handleExceptions(
      { transactionApi.searchTransactions(glTransactionUUIDs, pageNumber = pageNumber, pageSize = pageSize).block() },
    )

    return response
      ?: throw IllegalStateException("GL Api returned null body for search transactions $response")
  }
}
