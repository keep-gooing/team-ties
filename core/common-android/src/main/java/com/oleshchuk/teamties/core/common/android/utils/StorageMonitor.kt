package com.oleshchuk.teamties.core.common.android.utils

import android.content.Context
import com.oleshchuk.teamties.core.essentials.logger.Logger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility for monitoring available disk space.
 */
@Singleton
class StorageMonitor @Inject constructor(
    private val logger: Logger
) {

    /**
     * Check available space and log a warning if it's below the threshold.
     */
    fun checkStorage(context: Context) {
        val usableSpace = context.filesDir.usableSpace
        val usableSpaceMb = usableSpace / (1024 * 1024)
        
        if (usableSpaceMb < MIN_STORAGE_MB) {
            logger.d("CRITICAL: Low storage space! Only $usableSpaceMb MB available. This may cause app crashes and system instability.")
        } else {
            logger.d("Storage check: $usableSpaceMb MB available.")
        }
    }

    private companion object {
        const val MIN_STORAGE_MB = 200
    }
}
