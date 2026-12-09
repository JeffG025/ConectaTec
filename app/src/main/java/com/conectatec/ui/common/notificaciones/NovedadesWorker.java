package com.conectatec.ui.common.notificaciones;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.conectatec.TecConnectApp;
import com.conectatec.data.model.Novedades;
import com.conectatec.data.network.ApiService;
import com.conectatec.ui.common.Sesion;

import androidx.work.WorkManager;
import dagger.hilt.android.EntryPointAccessors;
import retrofit2.Response;

/** Consulta lo nuevo y lo muestra si la app no está a la vista. */
public class NovedadesWorker extends Worker {

    public NovedadesWorker(@NonNull Context contexto, @NonNull WorkerParameters parametros) {
        super(contexto, parametros);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context ctx = getApplicationContext();
        Sesion.Acceso acceso = EntryPointAccessors.fromApplication(ctx, Sesion.Acceso.class);
        // Sin sesión no hay nada que consultar ni que reprogramar
        if (acceso.sessionManager().getJwt() == null) return Result.success();
        try {
            SharedPreferences prefs = ctx.getSharedPreferences("novedades", Context.MODE_PRIVATE);
            long desde = prefs.getLong("desde", 0);
            ApiService api = acceso.apiService();
            // La primera vez solo se fija el punto de partida: no se avisa de lo anterior
            Response<Novedades> r = api.novedades(desde == 0 ? System.currentTimeMillis() : desde).execute();
            if (r.isSuccessful() && r.body() != null) {
                Novedades datos = r.body();
                if (desde != 0 && !TecConnectApp.enPrimerPlano && datos.novedades != null) {
                    for (Novedades.Novedad n : datos.novedades) Notificaciones.mostrar(ctx, n);
                }
                prefs.edit().putLong("desde", datos.ahora).apply();
            }
        } catch (Exception ignorada) {
            // Sin red: se reintenta en la siguiente vuelta
        }
        if (acceso.sessionManager().getJwt() != null) {
            Constraints red = new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
            WorkManager.getInstance(ctx).enqueueUniqueWork("novedades-cadena",
                    ExistingWorkPolicy.APPEND_OR_REPLACE, Notificaciones.siguiente(red));
        }
        return Result.success();
    }
}
