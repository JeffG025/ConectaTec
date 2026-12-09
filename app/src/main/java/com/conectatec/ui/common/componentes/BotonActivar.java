package com.conectatec.ui.common.componentes;

import android.content.res.ColorStateList;

import androidx.core.content.ContextCompat;

import com.conectatec.R;
import com.google.android.material.button.MaterialButton;

// Botón Desactivar en color de error que pasa a «Activar» en color de enlace cuando ya está desactivado.
public final class BotonActivar {

    private BotonActivar() {}

    public static void pintar(MaterialButton boton, boolean activo) {
        int color = ContextCompat.getColor(boton.getContext(), activo ? R.color.colorError : R.color.colorLink);
        ColorStateList tinte = ColorStateList.valueOf(color);
        boton.setText(activo ? R.string.dlg_desactivar_ok : R.string.adm_activar);
        boton.setTextColor(tinte);
        boton.setIconTint(tinte);
        boton.setStrokeColor(tinte);
    }
}
