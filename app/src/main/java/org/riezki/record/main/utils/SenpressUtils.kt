package org.riezki.record.main.utils

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import android.text.TextUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object SenpressUtils {
    @SuppressLint("ConstantLocale")
    private val SIMPLE_DATE_FORMAT = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    const val LINK_UPDATE_APK = "https://signage.sentuhdigital.id/testing/SenpressUpdate.apk"

    fun getDayOfWeekName(calendar: Calendar): String {
        val dayOfWeekFormat = SimpleDateFormat(
            "EEEE",
            Locale.getDefault()
        )

        return dayOfWeekFormat.format(calendar.time)
    }

    fun getMonthName(calendar: Calendar): String {
        val monthFormat = SimpleDateFormat(
            "MMM",
            Locale.getDefault()
        )
        return monthFormat.format(calendar.time)
    }

    fun isAccessibilityServiceEnabled(context: Context, serviceClass: Class<out AccessibilityService>): Boolean {
        val expectedComponentName = "${context.packageName}/${serviceClass.name}"
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        val accessibilityEnabled = Settings.Secure.getInt(
            context.contentResolver,
            Settings.Secure.ACCESSIBILITY_ENABLED,
            0
        ) == 1

        if (accessibilityEnabled && !TextUtils.isEmpty(enabledServices)) {
            val colonSplitter = TextUtils.SimpleStringSplitter(':')
            colonSplitter.setString(enabledServices)
            while (colonSplitter.hasNext()) {
                val componentName = colonSplitter.next()
                if (componentName.equals(expectedComponentName, ignoreCase = true)) {
                    return true
                }
            }
        }
        return false
    }

    fun getCurrentTime(timeMillies: Long): String {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timeMillies
        return SIMPLE_DATE_FORMAT.format(calendar.time)
    }

    fun isAccessibilityServiceEnable(context: Context, serviceClass: Class<*>): Boolean {
        val serviceId = "${context.packageName}/${serviceClass.name}"
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        val accessibilityEnabled = Settings.Secure.getInt(
            context.contentResolver,
            Settings.Secure.ACCESSIBILITY_ENABLED, 0
        ) == 1

        return accessibilityEnabled && enabledServices?.split(":")?.any { it.equals(serviceId, ignoreCase = true) } == true
    }
}