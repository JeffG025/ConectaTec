package com.conectatec.ui.common.componentes;

import android.content.Context;

import com.conectatec.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

// Diálogos de confirmación con los textos del documento (UX-A7, UX-B14).
public final class Dialogos {

    private Dialogos() {}

    // Cancelar a la izquierda y la acción a la derecha; la destructiva va en color de error
    public static void confirmar(Context ctx, CharSequence titulo, CharSequence texto, CharSequence accion,
                                 boolean destructiva, Runnable alAceptar) {
        int tema = destructiva ? R.style.ThemeOverlay_ConectaTec_Dialogo_Destructivo
                : R.style.ThemeOverlay_ConectaTec_Dialogo;
        new MaterialAlertDialogBuilder(ctx, tema)
                .setTitle(titulo)
                .setMessage(texto)
                .setNegativeButton(R.string.accion_cancelar, null)
                .setPositiveButton(accion, (d, w) -> alAceptar.run())
                .show();
    }

    // Formularios con cambios sin guardar
    public static void descartarCambios(Context ctx, Runnable alDescartar) {
        new MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.dlg_descartar_titulo)
                .setMessage(R.string.dlg_descartar_texto)
                .setNegativeButton(R.string.dlg_descartar_seguir, null)
                .setPositiveButton(R.string.dlg_descartar_ok, (d, w) -> alDescartar.run())
                .show();
    }

    public static void cerrarSesion(Context ctx, Runnable alCerrar) {
        confirmar(ctx, ctx.getString(R.string.dlg_cerrar_sesion_titulo),
                ctx.getString(R.string.dlg_cerrar_sesion_texto),
                ctx.getString(R.string.dlg_cerrar_sesion_ok), false, alCerrar);
    }
}
