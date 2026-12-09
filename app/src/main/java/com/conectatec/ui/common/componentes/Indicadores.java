package com.conectatec.ui.common.componentes;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.View;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.conectatec.R;
import com.conectatec.databinding.ItemIndicadorBinding;

// Tarjetas de acceso directo del Inicio: con número o primaria sin número (UX-A4).
public final class Indicadores {

    private Indicadores() {}

    public static void numero(ItemIndicadorBinding b, @DrawableRes int icono, int numero, @StringRes int etiqueta,
                              View.OnClickListener alTocar) {
        Context ctx = b.getRoot().getContext();
        b.ivIcono.setImageResource(icono);
        b.tvNumero.setText(String.valueOf(numero));
        b.tvEtiqueta.setText(etiqueta);
        b.tarjetaIndicador.setContentDescription(numero + " " + ctx.getString(etiqueta));
        b.tarjetaIndicador.setOnClickListener(alTocar);
    }

    // Fondo primario, texto e ícono blancos y sin número
    public static void primaria(ItemIndicadorBinding b, @DrawableRes int icono, @StringRes int etiqueta,
                                View.OnClickListener alTocar) {
        Context ctx = b.getRoot().getContext();
        int blanco = ContextCompat.getColor(ctx, R.color.colorOnPrimary);
        b.tarjetaIndicador.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.colorPrimary));
        b.tarjetaIndicador.setStrokeWidth(0);
        b.ivIcono.setImageResource(icono);
        b.ivIcono.setImageTintList(ColorStateList.valueOf(blanco));
        b.tvNumero.setVisibility(View.GONE);
        b.tvEtiqueta.setText(etiqueta);
        b.tvEtiqueta.setTextColor(blanco);
        b.tarjetaIndicador.setContentDescription(ctx.getString(etiqueta));
        b.tarjetaIndicador.setOnClickListener(alTocar);
    }
}
