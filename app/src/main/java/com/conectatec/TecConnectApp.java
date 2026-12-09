package com.conectatec;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.conectatec.ui.common.ThemePreferenceManager;

import dagger.hilt.android.HiltAndroidApp;

@HiltAndroidApp
public class TecConnectApp extends Application {

    /** Verdadero mientras alguna pantalla de la app está visible; las notificaciones no se muestran entonces. */
    public static volatile boolean enPrimerPlano;
    private int visibles;

    @Override
    public void onCreate() {
        super.onCreate();
        ThemePreferenceManager.applyTheme(this);
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override public void onActivityStarted(@NonNull Activity a) { enPrimerPlano = ++visibles > 0; }
            @Override public void onActivityStopped(@NonNull Activity a) { enPrimerPlano = --visibles > 0; }
            @Override public void onActivityCreated(@NonNull Activity a, @Nullable Bundle b) { }
            @Override public void onActivityResumed(@NonNull Activity a) { }
            @Override public void onActivityPaused(@NonNull Activity a) { }
            @Override public void onActivitySaveInstanceState(@NonNull Activity a, @NonNull Bundle b) { }
            @Override public void onActivityDestroyed(@NonNull Activity a) { }
        });
    }
}
