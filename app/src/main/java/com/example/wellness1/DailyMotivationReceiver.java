package com.example.wellness1;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import java.util.Calendar;

public class DailyMotivationReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "daily_motivation_channel";
    public static final int NOTIFICATION_ID = 8001;
    public static final int ALARM_REQUEST_CODE = 1001;

    // List of daily encouraging motivational quotes for healthy eating and wellness
    private static final String[] MOTIVATIONAL_QUOTES = {
            "בוקר טוב! ☀️ התחל את היום עם ארוחה מזינה ואנרגיה חיובית! 🥗💪",
            "יום חדש, הזדמנות חדשה להזין את הגוף שלך באוכל בריא ואיכותי! 🍏✨",
            "כל בחירה בריאה שאתה עושה היום מקדמת אותך ליעדים שלך! 🎯🥦",
            "הגוף שלך הוא הבית שלך – תן לו את המזון הטוב ביותר! 🥑🥑",
            "בוקר טוב! שתייה של כוס מים בבוקר היא הצעד הראשון ליום רענן! 💧🌱",
            "תזונה נכונה היא לא דיאטה, היא אורח חיים של אהבה עצמית! ❤️🥗",
            "זכור: התקדמות קטנה בכל יום מובילה לתוצאות גדולות! 🏃‍♂️🍌",
            "בוקר טוב! תכנן את הארוחות שלך היום והרגש בשיא האנרגיה! 🌟🍳",
            "בריאות היא השקעה, לא הוצאה. שיהיה לך יום נפלא ובריא! 🍇💪",
            "אתה חזק, ממוקד ומסוגל להגיע לכל היעדים התזונתיים שלך היום! 🚀🥗"
    };

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            scheduleDaily8AmAlarm(context);
            return;
        }

        // Send daily notification
        showMotivationalNotification(context);

        // Reschedule alarm for 8:00 AM the next day
        scheduleDaily8AmAlarm(context);
    }

    public static void scheduleDaily8AmAlarm(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, DailyMotivationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 8);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // If 8:00 AM today has already passed, schedule for 8:00 AM tomorrow
        if (Calendar.getInstance().after(calendar)) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            } else {
                alarmManager.setInexactRepeating(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        AlarmManager.INTERVAL_DAY,
                        pendingIntent
                );
            }
        } catch (SecurityException ignored) {
            // Fallback for strict alarm permissions on newer devices
            alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }
    }

    private void showMotivationalNotification(Context context) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "הודעות מוטיבציה יומיות",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("הודעות עידוד ומוטיבציה לתחילת היום לאורח חיים בריא");
            notificationManager.createNotificationChannel(channel);
        }

        // Select a different quote every day based on the day of the year
        Calendar calendar = Calendar.getInstance();
        int dayOfYear = calendar.get(Calendar.DAY_OF_YEAR);
        String quote = MOTIVATIONAL_QUOTES[dayOfYear % MOTIVATIONAL_QUOTES.length];

        Intent openIntent = new Intent(context, MenuActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("🌿 בוקר טוב! מוטיבציה יומית")
                .setContentText(quote)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(quote))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }
}
