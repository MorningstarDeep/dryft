package com.dryft.core.data.usage

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings

/** PACKAGE_USAGE_STATS is a special-access permission granted in system Settings, not a dialog. */
object UsageAccess {

    // ponytail: unsafeCheckOpNoThrow is the canonical Usage-Access check (2026); its deprecation flag
    // has no adopted replacement. checkOpNoThrow is the genuinely-deprecated pre-Q fallback.
    @Suppress("DEPRECATION")
    fun isGranted(ctx: Context): Boolean {
        val aom = ctx.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            aom.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        } else {
            aom.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun settingsIntent() = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
}
