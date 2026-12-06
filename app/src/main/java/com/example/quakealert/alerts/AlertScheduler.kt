package com.example.quakealert.alerts

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object AlertScheduler {

    private const val WORK_NAME = "quake_checks"

    fun startChecks(context: Context) {
        val rules = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<QuakeCheckWorker>(15, TimeUnit.MINUTES)
            .setConstraints(rules)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun stopChecks(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    fun checkNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<QuakeCheckWorker>().build()
        WorkManager.getInstance(context).enqueue(request)
    }
}