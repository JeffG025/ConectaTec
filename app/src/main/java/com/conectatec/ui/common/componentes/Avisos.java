package com.conectatec.ui.common.componentes;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.View;

import androidx.annotation.Nullable;

import com.conectatec.R;
import com.google.android.material.snackbar.Snackbar;

// Snackbar de resultado: 4 s sin acción o 6 s con acción, sobre la barra de navegación (UX-B15).
public final class Avisos {

    private static final int DURACION_MS = 4000;
    private static final int DURACION_CON_ACCION_MS = 6000;

    private Avisos() {}

    public static void mostrar(View vista, CharSequence texto) {
        Snackbar s = Snackbar.make(vista, texto, DURACION_MS);
        anclar(s, vista);
        s.show();
    }

    public static void conAccion(View vista, CharSequence texto, CharSequence accion, View.OnClickListener alTocar) {
        Snackbar s = Snackbar.make(vista, texto, DURACION_CON_ACCION_MS).setAction(accion, alTocar);
        anclar(s, vista);
        s.show();
    }

    // Si la pantalla tiene barra de navegación visible, el Snackbar aparece encima de ella
    private static void anclar(Snackbar s, View vista) {
        Activity activity = actividad(vista.getContext());
        if (activity == null) return;
        View nav = activity.findViewById(R.id.navInferior);
        if (nav != null && nav.getVisibility() == View.VISIBLE) s.setAnchorView(nav);
    }

    @Nullable
    private static Activity actividad(Context ctx) {
        while (ctx instanceof ContextWrapper) {
            if (ctx instanceof Activity) return (Activity) ctx;
            ctx = ((ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }
}
