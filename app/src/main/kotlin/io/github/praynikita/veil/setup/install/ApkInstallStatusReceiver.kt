package io.github.praynikita.veil.setup.install

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.widget.Toast
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class ApkInstallFailure(
    val packageName: String?,
    val message: String
)

object ApkInstallResults {
    const val ACTION_INSTALL_STATUS = "io.github.praynikita.veil.action.APK_INSTALL_STATUS"

    private val _failures = MutableSharedFlow<ApkInstallFailure>(extraBufferCapacity = 16)
    val failures = _failures.asSharedFlow()

    fun publishFailure(failure: ApkInstallFailure) {
        _failures.tryEmit(failure)
    }
}

class ApkInstallStatusReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val packageName = intent.getStringExtra(PackageInstaller.EXTRA_PACKAGE_NAME)
        val statusMessage = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)

        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmIntent = confirmationIntent(intent)
                if (confirmIntent == null) {
                    reportFailure(context, packageName, "PackageInstaller did not provide a confirmation screen.")
                    return
                }
                confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(confirmIntent) }
                    .onFailure { throwable ->
                        reportFailure(
                            context,
                            packageName,
                            "Could not open the installer confirmation: ${throwable.message ?: throwable}"
                        )
                    }
            }

            PackageInstaller.STATUS_SUCCESS -> Unit

            else -> {
                val message = statusMessage?.takeIf { it.isNotBlank() }
                    ?: "PackageInstaller failed with status $status."
                reportFailure(context, packageName, message)
            }
        }
    }

    private fun confirmationIntent(intent: Intent): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_INTENT)
        }
    }

    private fun reportFailure(context: Context, packageName: String?, message: String) {
        ApkInstallResults.publishFailure(ApkInstallFailure(packageName, message))
        Toast.makeText(context.applicationContext, message, Toast.LENGTH_LONG).show()
    }
}
