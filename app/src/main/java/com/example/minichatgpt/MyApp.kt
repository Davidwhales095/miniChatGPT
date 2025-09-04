
package com.example.minichatgpt

import android.app.Application
import android.content.Intent
import com.google.android.gms.security.ProviderInstaller
import java.security.Security

class MyApp : Application(), ProviderInstaller.ProviderInstallListener {
    override fun onCreate() {
        super.onCreate()
        try {
            ProviderInstaller.installIfNeededAsync(this, this)
        } catch (_: Throwable) {
            try { Security.insertProviderAt(org.conscrypt.Conscrypt.newProvider(), 1) } catch (_: Throwable) {}
        }
    }
    override fun onProviderInstalled() { /* OK */ }
    override fun onProviderInstallFailed(errorCode: Int, intent: Intent?) {
        try { Security.insertProviderAt(org.conscrypt.Conscrypt.newProvider(), 1) } catch (_: Throwable) {}
    }
}
