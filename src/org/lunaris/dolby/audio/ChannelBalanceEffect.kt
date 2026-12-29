/*
 * SPDX-FileCopyrightText: 2026 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.audio

import android.media.AudioSystem
import org.lunaris.dolby.DolbyConstants

/**
 * Left/right stereo channel balance using AudioFlinger's master balance
 * (-1.0 = full left, 0.0 = center, +1.0 = full right).
 *
 * This is a stateless platform mixer control instead of a session-0
 * DynamicsProcessing AudioEffect: global effects are owned by a single
 * AudioEffect client per UUID, so multiple DolbyRepository instances would
 * lose control and report the option as unsupported.
 */
class ChannelBalanceEffect {

    fun setBalance(balance: Int) {
        val clamped = balance.coerceIn(-100, 100)
        val masterBalance = clamped / 100f
        try {
            val status = AudioSystem.setMasterBalance(masterBalance)
            if (status != 0) {
                DolbyConstants.dlog(TAG, "Failed to apply channel balance: status=$status")
            }
        } catch (e: Exception) {
            DolbyConstants.dlog(TAG, "Failed to apply channel balance: ${e.message}")
        }
    }

    companion object {
        private const val TAG = "ChannelBalanceEffect"
    }
}
