package com.dryft.core.data.work

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Reschedules the roll-up after reboot (self-healing vs. OEM kills). Injects nothing → plain receiver. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) RollupScheduler.schedule(ctx)
    }
}
