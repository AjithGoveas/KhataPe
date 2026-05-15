package dev.ajithgoveas.khatape.data.worker

import android.content.Context

import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters


import dev.ajithgoveas.khatape.data.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


class SettleTransactionWorker (
    appContext: Context,
    params: WorkerParameters,
    private val transactionRepository: TransactionRepository
) : CoroutineWorker(appContext, params) {

    companion object {
        const val KEY_TRANSACTION_ID = "transaction_id"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val txnId = inputData.getLong(KEY_TRANSACTION_ID, -1L)
        if (txnId <= 0L) return@withContext Result.failure()

        try {
            transactionRepository.settleTransaction(txnId)
            return@withContext Result.success()
        } catch (e: Exception) {
            return@withContext Result.retry()
        }
    }
}

