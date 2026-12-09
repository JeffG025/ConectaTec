package com.conectatec.ui.common.notificaciones;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.conectatec.R;
import com.conectatec.data.model.Novedades;
import com.conectatec.ui.splash.SplashActivity;

import java.util.concurrent.TimeUnit;

/**
 * Notificaciones locales (sin Firebase): una tarea en segundo plano consulta /api/novedades y muestra lo nuevo.
 * Android no permite consultar con más frecuencia en segundo plano: puede tardar unos minutos.
 */
public final class Notificaciones {

    static final String CANAL = "novedades";
    private static final String CADENA = "novedades-cadena";
    private static final String PERIODICA = "novedades-periodica";
    static final long ESPERA_MINUTOS = 2;

    private Notificaciones() {}

    /** Pide el permiso en Android 13+ y deja programada la consulta. Llamar desde onCreate. */
    public static void activar(AppCompatActivity actividad) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(actividad,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            actividad.registerForActivityResult(new ActivityResultContracts.RequestPermission(), ok -> { })
                    .launch(Manifest.permission.POST_NOTIFICATIONS);
        }
        programar(actividad);
    }

    /** Una consulta cada ~2 min encadenada y otra periódica de respaldo cada 15 min. */
    public static void programar(Context ctx) {
        WorkManager wm = WorkManager.getInstance(ctx.getApplicationContext());
        Constraints red = new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
        wm.enqueueUniqueWork(CADENA, ExistingWorkPolicy.KEEP, siguiente(red));
        wm.enqueueUniquePeriodicWork(PERIODICA, ExistingPeriodicWorkPolicy.KEEP,
                new PeriodicWorkRequest.Builder(NovedadesWorker.class, 15, TimeUnit.MINUTES)
                        .setConstraints(red).build());
    }

    static OneTimeWorkRequest siguiente(Constraints red) {
        return new OneTimeWorkRequest.Builder(NovedadesWorker.class)
                .setInitialDelay(ESPERA_MINUTOS, TimeUnit.MINUTES).setConstraints(red).build();
    }

    /** Al cerrar sesión: se detiene todo y se olvida la última consulta. */
    public static void cancelar(Context ctx) {
        WorkManager wm = WorkManager.getInstance(ctx.getApplicationContext());
        wm.cancelUniqueWork(CADENA);
        wm.cancelUniqueWork(PERIODICA);
        ctx.getApplicationContext().getSharedPreferences("novedades", Context.MODE_PRIVATE).edit().clear().apply();
    }

    static void mostrar(Context ctx, Novedades.Novedad n) {
        NotificationManager nm = ctx.getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CANAL) == null) {
            nm.createNotificationChannel(new NotificationChannel(CANAL, "Novedades", NotificationManager.IMPORTANCE_DEFAULT));
        }
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(ctx,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        PendingIntent abrir = PendingIntent.getActivity(ctx, 0, new Intent(ctx, SplashActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, CANAL)
                .setSmallIcon(R.drawable.ic_chat)
                .setContentTitle(n.titulo)
                .setContentText(n.texto)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(n.texto))
                .setContentIntent(abrir)
                .setAutoCancel(true);
        NotificationManagerCompat.from(ctx).notify(n.id.hashCode(), b.build());
    }
}
