package com.conectatec.ui.common.componentes;

import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;

import com.conectatec.databinding.ItemDatoBinding;

// Agrega filas etiqueta–valor a una tarjeta de datos (información de cuenta, de grupo o de tarea).
public final class FilasDatos {

    private FilasDatos() {}

    public static ItemDatoBinding agregar(LinearLayout contenedor, CharSequence etiqueta, CharSequence valor) {
        ItemDatoBinding fila = ItemDatoBinding.inflate(LayoutInflater.from(contenedor.getContext()),
                contenedor, false);
        fila.tvEtiqueta.setText(etiqueta);
        fila.tvValor.setText(valor);
        fila.getRoot().setContentDescription(etiqueta + ": " + valor);
        contenedor.addView(fila.getRoot());
        return fila;
    }

    // Valor en color propio, por ejemplo «Sí» en color de éxito
    public static void color(ItemDatoBinding fila, @ColorInt int color) {
        fila.tvValor.setTextColor(color);
    }

    // Código de grupo en monoespaciada (UX-B9)
    public static void monoespaciada(ItemDatoBinding fila) {
        fila.tvValor.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
    }

    // Fila tocable con chevron que abre otra pantalla u hoja
    public static void tocable(ItemDatoBinding fila, @Nullable View.OnClickListener alTocar) {
        fila.ivChevron.setVisibility(View.VISIBLE);
        TypedValue pulsacion = new TypedValue();
        fila.getRoot().getContext().getTheme()
                .resolveAttribute(android.R.attr.selectableItemBackground, pulsacion, true);
        fila.getRoot().setBackgroundResource(pulsacion.resourceId);
        fila.getRoot().setOnClickListener(alTocar);
    }
}
