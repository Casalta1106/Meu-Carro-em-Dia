package br.com.carroemdia;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

/** Mostra o aviso de manutenção e rearma o alarme (também após reiniciar o celular). */
public class AvisoReceiver extends BroadcastReceiver {
    static final String CANAL = "manutencao";
    static final String PREFS = "aviso";
    static final long SEMANA = 7L * 24 * 3600 * 1000;

    @Override public void onReceive(Context ctx, Intent intent) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long quando = p.getLong("quando", 0);
        if (quando == 0) return;
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            if (quando < System.currentTimeMillis()) quando = System.currentTimeMillis() + 60000;
            agendar(ctx, quando);
            return;
        }
        mostrar(ctx, p.getString("titulo", "Meu Carro em Dia"), p.getString("texto", ""));
        long prox = System.currentTimeMillis() + SEMANA;
        p.edit().putLong("quando", prox).apply();
        agendar(ctx, prox);
    }

    static PendingIntent pi(Context ctx) {
        Intent i = new Intent(ctx, AvisoReceiver.class);
        return PendingIntent.getBroadcast(ctx, 1, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void agendar(Context ctx, long quando) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.set(AlarmManager.RTC_WAKEUP, quando, pi(ctx));
    }

    static void cancelar(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(pi(ctx));
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply();
    }

    static void mostrar(Context ctx, String titulo, String texto) {
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(CANAL, "Manutenção do carro", NotificationManager.IMPORTANCE_DEFAULT));
            b = new Notification.Builder(ctx, CANAL);
        } else {
            b = new Notification.Builder(ctx);
        }
        Intent abrir = new Intent(ctx, MainActivity.class);
        PendingIntent pa = PendingIntent.getActivity(ctx, 2, abrir, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        b.setSmallIcon(android.R.drawable.ic_dialog_info)
         .setContentTitle(titulo)
         .setContentText(texto)
         .setStyle(new Notification.BigTextStyle().bigText(texto))
         .setContentIntent(pa)
         .setAutoCancel(true);
        try { nm.notify(1, b.build()); } catch (SecurityException e) { /* sem permissão de notificação */ }
    }
}
