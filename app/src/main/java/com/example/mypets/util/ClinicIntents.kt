package com.example.mypets.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.mypets.config.ClinicConfig

/**
 * Akcje otwierające inne aplikacje. Każda zwraca false, gdy na telefonie
 * nie ma aplikacji, która obsłuży akcję – ekran pokazuje wtedy komunikat.
 */
object ClinicIntents {

    /**
     * Połączenie jednym kliknięciem. ACTION_DIAL otwiera dialer z wpisanym numerem
     * i nie wymaga uprawnienia CALL_PHONE (bezpieczniejsze niż ACTION_CALL).
     */
    fun dialClinic(context: Context): Boolean =
        start(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:${ClinicConfig.PHONE}")))

    /** Wysłanie e-maila przez aplikację pocztową użytkownika (tylko aplikacje e-mail – "mailto:"). */
    fun sendEmail(context: Context, subject: String, body: String): Boolean {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(ClinicConfig.EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        return start(context, intent)
    }

    /** Nawigacja w Google Maps; gdy brak aplikacji – trasa w przeglądarce. */
    fun navigateToClinic(context: Context): Boolean {
        val lat = ClinicConfig.LATITUDE
        val lng = ClinicConfig.LONGITUDE
        val maps = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$lat,$lng&mode=d"))
            .setPackage("com.google.android.apps.maps")
        if (start(context, maps)) return true
        val web = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lng")
        )
        return start(context, web)
    }

    private fun start(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}
