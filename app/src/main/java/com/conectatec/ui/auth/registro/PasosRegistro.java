package com.conectatec.ui.auth.registro;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.conectatec.R;
import com.conectatec.databinding.LayoutPasosBinding;

// Pinta el indicador de pasos: primario hasta el paso actual y verde al completar el registro.
final class PasosRegistro {

    static final int TOTAL = 3;

    private PasosRegistro() {}

    static void mostrar(LayoutPasosBinding b, int paso) {
        pintar(b, paso, R.color.colorLink);
        b.tvPaso.setText(b.getRoot().getContext().getString(R.string.aut_paso_de, paso, TOTAL));
    }

    static void completado(LayoutPasosBinding b) {
        pintar(b, TOTAL, R.color.colorSuccess);
        b.tvPaso.setText(R.string.aut_completado);
    }

    private static void pintar(LayoutPasosBinding b, int hasta, int colorActivo) {
        Context ctx = b.getRoot().getContext();
        int activo = ContextCompat.getColor(ctx, colorActivo);
        int inactivo = ContextCompat.getColor(ctx, R.color.colorDivider);
        View[] segmentos = {b.segmento1, b.segmento2, b.segmento3};
        for (int i = 0; i < segmentos.length; i++) {
            segmentos[i].setBackgroundTintList(ColorStateList.valueOf(i < hasta ? activo : inactivo));
        }
        b.tvPaso.setTextColor(activo);
    }
}
