package com.conectatec.ui.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;
import androidx.appcompat.app.AppCompatDelegate;

public final class ThemePreferenceManager {

    private static final String PREFS_NAME = "tecconnect_prefs";
    private static final String KEY_THEME  = "app_theme_mode";
    private static final String KEY_REDUCIR_ANIMACIONES = "reducir_animaciones";

    private ThemePreferenceManager() {}

    public static void applyTheme(Context context) {
        int mode = prefs(context).getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    public static void setThemeMode(Context context, int mode) {
        prefs(context).edit().putInt(KEY_THEME, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    public static int getCurrentMode(Context context) {
        return prefs(context).getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    // Interruptor "Reducir animaciones" de Perfil (UX-E3)
    public static void setReducirAnimaciones(Context context, boolean reducir) {
        prefs(context).edit().putBoolean(KEY_REDUCIR_ANIMACIONES, reducir).apply();
    }

    // Si Android tiene "Quitar animaciones" activado, la preferencia queda forzada (UX-E3)
    public static boolean animacionesDesactivadasEnSistema(Context context) {
        float escala = Settings.Global.getFloat(context.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        return escala == 0f;
    }

    public static boolean animacionesReducidas(Context context) {
        return animacionesDesactivadasEnSistema(context)
                || prefs(context).getBoolean(KEY_REDUCIR_ANIMACIONES, false);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
