package com.urunkarpm.pingpin.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.PowerManager
import android.provider.AlarmClock
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import com.urunkarpm.pingpin.AlarmActivity
import com.urunkarpm.pingpin.MainActivity
import com.urunkarpm.pingpin.R
import com.urunkarpm.pingpin.data.local.entity.OfficeConfigEntity
import com.urunkarpm.pingpin.receiver.AlarmReceiver
import java.util.Calendar
import com.urunkarpm.pingpin.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationService(private val context: Context) {

    companion object {
        private const val TAG = "NotificationService"

        const val ATTENDANCE_CHANNEL_ID = "attendance_channel"
        const val ALARM_CHANNEL_ID = "alarm_channel_v4"

        const val CHECK_IN_ALARM_ID = 101
        const val CHECK_OUT_ALARM_ID = 102
        const val CHECK_IN_SNOOZE_ID = 103
        const val CHECK_OUT_SNOOZE_ID = 104
        const val EVE_WFO_REMINDER_ID = 105
        const val MAKEUP_WFO_ALARM_ID = 201

        const val PREFS_NAME = "pingpin_native_alarm_prefs"

        fun parseTime(timeStr: String): Pair<Int, Int>? {
            val parts = timeStr.trim().split(":")
            if (parts.size < 2) return null
            return try {
                val hour = parts[0].toInt()
                val minute = parts[1].toInt()
                if (hour in 0..23 && minute in 0..59) Pair(hour, minute) else null
            } catch (_: Exception) {
                null
            }
        }

        fun getNextOccurrence(hour: Int, minute: Int, workingDaysMask: Int, baseTimeMillis: Long = System.currentTimeMillis()): Calendar {
            val cal = Calendar.getInstance().apply { timeInMillis = baseTimeMillis }
            cal.set(Calendar.HOUR_OF_DAY, hour)
            cal.set(Calendar.MINUTE, minute)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)

            // If target time is already past or equal to base time, move to next day
            if (cal.timeInMillis <= baseTimeMillis) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }

            // Guard: if no working days are configured, skip the loop to avoid scheduling on random days
            if (workingDaysMask == 0) {
                Log.w(TAG, "workingDaysMask is 0 — no working days configured. Alarm will not be scheduled.")
                return cal
            }

            var safetyLimit = 0
            while (!WorkingDays.isWorkingDay(cal, workingDaysMask) && safetyLimit < 14) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
                safetyLimit++
            }

            if (safetyLimit >= 14) {
                Log.e(TAG, "getNextOccurrence: no valid working day found in 14 days for mask=$workingDaysMask")
            }

            return cal
        }

        fun getNextWfoEveOccurrence(
            wfoDaysMask: Int,
            workingDaysMask: Int,
            baseTimeMillis: Long = System.currentTimeMillis()
        ): Calendar? {
            if (workingDaysMask == 0 || wfoDaysMask == 0) return null

            var safetyLimit = 0
            val targetCal = Calendar.getInstance().apply { timeInMillis = baseTimeMillis }

            while (safetyLimit < 14) {
                val candidateWfoDay = (targetCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }

                if (WorkingDays.isWorkingDay(candidateWfoDay, workingDaysMask) && WorkingDays.isWfoDay(candidateWfoDay, wfoDaysMask)) {
                    val eve8Pm = (targetCal.clone() as Calendar).apply {
                        set(Calendar.HOUR_OF_DAY, 20)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    if (eve8Pm.timeInMillis > baseTimeMillis) {
                        return eve8Pm
                    }
                }
                targetCal.add(Calendar.DAY_OF_YEAR, 1)
                safetyLimit++
            }
            return null
        }

        fun resolveCheckOutBaseTime(
            prefs: SharedPreferences,
            hour: Int,
            minute: Int,
            nowMillis: Long = System.currentTimeMillis()
        ): Pair<Long, Boolean> {
            val lastLeaveDate = prefs.getString("lastLeaveDate", null)
            val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(nowMillis))
            val isLeaveToday = lastLeaveDate == todayStr
            val baseTimeMillis = if (isLeaveToday) {
                Calendar.getInstance().apply {
                    timeInMillis = nowMillis
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            } else {
                nowMillis
            }
            return baseTimeMillis to isLeaveToday
        }

        fun getAlarmPreferences(context: Context): SharedPreferences {
            return try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    val dpContext = context.createDeviceProtectedStorageContext()
                    if (!dpContext.moveSharedPreferencesFrom(context, PREFS_NAME)) {
                        Log.d(TAG, "Device protected shared preferences migration not required or already done.")
                    }
                    dpContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                } else {
                    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Falling back to standard preferences: ${e.message}")
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            }
        }
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val alarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    init {
        createNotificationChannels()
    }

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun isIgnoringBatteryOptimizations(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: true
        } else {
            true
        }
    }


    fun canUseFullScreenIntent(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            notificationManager.canUseFullScreenIntent()
        } else {
            true
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attendanceChannel = NotificationChannel(
                ATTENDANCE_CHANNEL_ID,
                "Attendance Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for attendance marking and reminders"
                enableVibration(true)
            }

            val beepSoundUri = android.net.Uri.parse("android.resource://" + context.packageName + "/" + R.raw.beep)
            val alarmChannel = NotificationChannel(
                ALARM_CHANNEL_ID,
                "Check-In & Check-Out Clock Alarms",
                NotificationManager.IMPORTANCE_MAX
            ).apply {
                description = "Daily check-in and check-out alarms"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 500, 500)
                setBypassDnd(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                setSound(
                    beepSoundUri,
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
            }

            notificationManager.createNotificationChannel(attendanceChannel)
            notificationManager.createNotificationChannel(alarmChannel)
        }
    }

    fun saveNativeAlarmConfig(
        checkInTime: String,
        checkOutTime: String,
        workingDaysMask: Int,
        wfoDaysMask: Int = 31,
        portalUrl: String,
        enabled: Boolean = true
    ) {
        val prefs: SharedPreferences = getAlarmPreferences(context)
        prefs.edit()
            .putString("checkInTime", checkInTime)
            .putString("checkOutTime", checkOutTime)
            .putInt("workingDaysMask", workingDaysMask)
            .putInt("wfoDaysMask", wfoDaysMask)
            .putString("portalUrl", portalUrl)
            .putBoolean("enabled", enabled)
            .apply()
    }

    fun scheduleAlarmsFromConfig(config: OfficeConfigEntity) {
        saveNativeAlarmConfig(
            checkInTime = config.checkInTime,
            checkOutTime = config.checkOutTime,
            workingDaysMask = config.workingDaysMask,
            wfoDaysMask = config.wfoDaysMask,
            portalUrl = config.portalUrl,
            enabled = true
        )
        scheduleCheckInAlarm(config.checkInTime, config.workingDaysMask, config.portalUrl)
        scheduleCheckOutAlarm(config.checkOutTime, config.workingDaysMask, config.portalUrl)
        scheduleEveWfoReminder(config.wfoDaysMask, config.workingDaysMask)
    }

    fun scheduleCheckInAlarm(checkInTimeStr: String, workingDaysMask: Int, portalUrl: String) {
        if (workingDaysMask == 0) {
            cancelAlarm(CHECK_IN_ALARM_ID)
            cancelAlarm(CHECK_IN_SNOOZE_ID)
            Log.w(TAG, "scheduleCheckInAlarm: workingDaysMask is 0, cancelled check-in alarm.")
            return
        }
        val (hour, minute) = parseTime(checkInTimeStr) ?: return
        val targetTime = getNextOccurrence(hour, minute, workingDaysMask)

        setExactAlarm(
            alarmId = CHECK_IN_ALARM_ID,
            timeInMillis = targetTime.timeInMillis,
            title = "CHECK-IN ALARM",
            portalUrl = portalUrl
        )
        Log.d(TAG, "Check-in alarm scheduled for $targetTime")
    }

    fun scheduleCheckOutAlarm(checkOutTimeStr: String, workingDaysMask: Int, portalUrl: String) {
        if (workingDaysMask == 0) {
            cancelCheckOutAlarm()
            Log.w(TAG, "scheduleCheckOutAlarm: workingDaysMask is 0, cancelled check-out alarm.")
            return
        }
        val (hour, minute) = parseTime(checkOutTimeStr) ?: return
        val prefs = getAlarmPreferences(context)
        val (baseTimeMillis, isLeaveToday) = resolveCheckOutBaseTime(prefs, hour, minute)

        val targetTime = getNextOccurrence(hour, minute, workingDaysMask, baseTimeMillis = baseTimeMillis)

        setExactAlarm(
            alarmId = CHECK_OUT_ALARM_ID,
            timeInMillis = targetTime.timeInMillis,
            title = "CHECK-OUT ALARM",
            portalUrl = portalUrl
        )
        Log.d(TAG, "Check-out alarm scheduled for $targetTime (isLeaveToday=$isLeaveToday)")
    }

    fun skipTodayCheckOutAlarm() {
        val prefs = getAlarmPreferences(context)
        val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
        prefs.edit().putString("lastLeaveDate", todayStr).apply()

        cancelCheckOutAlarm()

        val checkOutTimeStr = prefs.getString("checkOutTime", null)
        val workingDaysMask = prefs.getInt("workingDaysMask", 0x1F)
        val portalUrl = prefs.getString("portalUrl", "") ?: ""

        if (!checkOutTimeStr.isNullOrEmpty()) {
            scheduleCheckOutAlarm(checkOutTimeStr, workingDaysMask, portalUrl)
        }
        Log.d(TAG, "skipTodayCheckOutAlarm: Marked $todayStr as leave and updated check-out alarm schedule.")
    }

    fun scheduleEveWfoReminder(wfoDaysMask: Int, workingDaysMask: Int) {
        val targetTime = getNextWfoEveOccurrence(wfoDaysMask, workingDaysMask)
        if (targetTime == null) {
            cancelAlarm(EVE_WFO_REMINDER_ID)
            return
        }

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarmId", EVE_WFO_REMINDER_ID)
            putExtra("title", "EVE WFO REMINDER")
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            EVE_WFO_REMINDER_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, targetTime.timeInMillis, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, targetTime.timeInMillis, pendingIntent)
            }
            Log.d(TAG, "Eve WFO 8 PM reminder scheduled for ${targetTime.time}")
        } catch (e: Exception) {
            Log.e(TAG, "Error scheduling Eve WFO reminder: ${e.message}", e)
        }
    }

    fun scheduleMakeupAlarm(targetDateYyyyMmDd: String, alarmId: Int = MAKEUP_WFO_ALARM_ID, portalUrl: String = "") {
        val parts = targetDateYyyyMmDd.split("-")
        if (parts.size < 3) return
        val year = parts[0].toIntOrNull() ?: return
        val month = (parts[1].toIntOrNull() ?: return) - 1
        val day = parts[2].toIntOrNull() ?: return

        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (cal.timeInMillis <= System.currentTimeMillis()) {
            Log.w(TAG, "Makeup alarm time is in the past: $targetDateYyyyMmDd 07:00")
            return
        }

        setExactAlarm(
            alarmId = alarmId,
            timeInMillis = cal.timeInMillis,
            title = "PLANNED OFFICE DAY TODAY",
            portalUrl = portalUrl
        )
        Log.d(TAG, "Makeup 7 AM alarm scheduled for $targetDateYyyyMmDd 07:00 AM (ID=$alarmId)")
    }

    fun snoozeAlarm(alarmId: Int, durationMins: Int = 10, portalUrl: String = "") {
        // Dismiss the active notification and stop ringing without cancelling tomorrow's recurring alarm.
        notificationManager.cancel(alarmId)
        AlarmSoundService.stopAlarmSound(context)
        val isCheckOut = alarmId == CHECK_OUT_ALARM_ID || alarmId == CHECK_OUT_SNOOZE_ID
        val snoozeId = if (isCheckOut) CHECK_OUT_SNOOZE_ID else CHECK_IN_SNOOZE_ID
        val snoozeTime = System.currentTimeMillis() + (durationMins * 60 * 1000L)

        setExactAlarm(
            alarmId = snoozeId,
            timeInMillis = snoozeTime,
            title = if (isCheckOut) "SNOOZED CHECK-OUT ALARM" else "SNOOZED CHECK-IN ALARM",
            portalUrl = portalUrl
        )
    }

    fun cancelAlarm(alarmId: Int) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
        notificationManager.cancel(alarmId)
        AlarmSoundService.stopAlarmSound(context)
    }

    fun cancelCheckOutAlarm() {
        cancelAlarm(CHECK_OUT_ALARM_ID)
        cancelAlarm(CHECK_OUT_SNOOZE_ID)
    }

    private fun setExactAlarm(
        alarmId: Int,
        timeInMillis: Long,
        title: String,
        portalUrl: String
    ) {
        val isCheckOut = alarmId == CHECK_OUT_ALARM_ID || alarmId == CHECK_OUT_SNOOZE_ID || title.contains("CHECK-OUT", ignoreCase = true)
        val actionType = if (isCheckOut) "CHECK_OUT" else "CHECK_IN"

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarmId", alarmId)
            putExtra("actionType", actionType)
            putExtra("title", title)
            putExtra("portalUrl", portalUrl)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // ponytail: Native platform intent to open system clock app from Quick Settings alarm tile
        val showIntent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val showPendingIntent = PendingIntent.getActivity(
            context,
            alarmId,
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !canScheduleExactAlarms()) {
                Log.w(TAG, "Exact alarm permission missing. Falling back to allowWhileIdle.")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
                }
                return
            }

            val clockInfo = AlarmManager.AlarmClockInfo(timeInMillis, showPendingIntent)
            alarmManager.setAlarmClock(clockInfo, pendingIntent)
            Log.d(TAG, "Exact clock alarm set successfully for ID $alarmId at $timeInMillis")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException setting alarm clock: ${e.message}", e)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
            }
        }
    }

    fun showAttendanceSuccessNotification() {
        val builder = NotificationCompat.Builder(context, ATTENDANCE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setColor(android.graphics.Color.parseColor("#10B981"))
            .setContentTitle("Attendance Marked Successfully")
            .setContentText("Your attendance has been recorded for today.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        notificationManager.notify(1, builder.build())
    }

    fun showEveWfoNotification() {
        val builder = NotificationCompat.Builder(context, ATTENDANCE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setColor(android.graphics.Color.parseColor("#3B82F6"))
            .setContentTitle("Work From Office Tomorrow 🏢")
            .setContentText("Tomorrow is a scheduled WFO day. Remind yourself to check in!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        notificationManager.notify(EVE_WFO_REMINDER_ID, builder.build())
    }

    fun dismissNotification(alarmId: Int) {
        notificationManager.cancel(alarmId)
    }

    fun verifyAndRescheduleAlarmsIfNeeded() {
        val prefs: SharedPreferences = getAlarmPreferences(context)
        val enabled = prefs.getBoolean("enabled", true)
        val checkInTime = prefs.getString("checkInTime", null)
        val checkOutTime = prefs.getString("checkOutTime", null)
        val workingDaysMask = prefs.getInt("workingDaysMask", 0x1F)
        val wfoDaysMask = prefs.getInt("wfoDaysMask", 0x1F)
        val portalUrl = prefs.getString("portalUrl", "") ?: ""

        if (!enabled) {
            Log.d(TAG, "verifyAndRescheduleAlarmsIfNeeded: Alarms disabled in preferences.")
            return
        }

        if (checkInTime.isNullOrEmpty() || checkOutTime.isNullOrEmpty()) {
            // Self-heal: Fetch configuration from persistent Room database
            try {
                CoroutineScope(Dispatchers.IO).launch {
                    val db = AppDatabase.getInstance(context)
                    val config = db.officeConfigDao().getConfig()
                    if (config != null) {
                        scheduleAlarmsFromConfig(config)
                        Log.d(TAG, "verifyAndRescheduleAlarmsIfNeeded: Self-healed alarms from Room database.")
                    } else {
                        Log.d(TAG, "verifyAndRescheduleAlarmsIfNeeded: No saved config yet (pre-onboarding); skipping default schedule.")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "verifyAndRescheduleAlarmsIfNeeded: Error querying DB fallback: ${e.message}", e)
            }
            return
        }

        scheduleCheckInAlarm(checkInTime, workingDaysMask, portalUrl)
        scheduleCheckOutAlarm(checkOutTime, workingDaysMask, portalUrl)
        scheduleEveWfoReminder(wfoDaysMask, workingDaysMask)
        Log.d(TAG, "verifyAndRescheduleAlarmsIfNeeded: Alarms re-verified and scheduled.")
    }

    fun getFormattedNextAlarmTime(isCheckIn: Boolean): String {
        val prefs = getAlarmPreferences(context)
        if (!prefs.getBoolean("enabled", true)) return "Disabled"
        val timeStr = prefs.getString(if (isCheckIn) "checkInTime" else "checkOutTime", null) ?: return "Not configured"
        val workingDaysMask = prefs.getInt("workingDaysMask", 0x1F)
        if (workingDaysMask == 0) return "No working days"
        val (hour, minute) = parseTime(timeStr) ?: return "Invalid time"
        val baseTimeMillis = if (isCheckIn) {
            System.currentTimeMillis()
        } else {
            resolveCheckOutBaseTime(prefs, hour, minute).first
        }
        val nextCal = getNextOccurrence(hour, minute, workingDaysMask, baseTimeMillis = baseTimeMillis)
        val sdf = java.text.SimpleDateFormat("EEE, hh:mm a", java.util.Locale.getDefault())
        return sdf.format(nextCal.time)
    }

    /**
     * Fires a test alarm exactly [delaySeconds] seconds from now.
     * Bypasses working-day filtering — fires unconditionally regardless of day or schedule.
     * Used from Settings to verify the full alarm → AlarmReceiver → AlarmActivity pipeline.
     */
    fun fireTestAlarm(delaySeconds: Int = 5) {
        val prefs = getAlarmPreferences(context)
        val savedPortalUrl = prefs.getString("portalUrl", "") ?: ""
        val testAlarmId = 999
        val triggerAt = System.currentTimeMillis() + (delaySeconds * 1_000L)
        setExactAlarm(
            alarmId = testAlarmId,
            timeInMillis = triggerAt,
            title = "TEST ALARM",
            portalUrl = savedPortalUrl
        )
        Log.d(TAG, "Test alarm scheduled to fire in ${delaySeconds}s (at $triggerAt) with portalUrl='$savedPortalUrl'")
    }
}
