package com.conectatec.ui.common.componentes;

import android.view.View;

import com.conectatec.databinding.LayoutBotonCargaBinding;

// Estado Enviando del botón primario: oculta el texto y muestra un indicador blanco de 20 dp (UX-B11).
public final class BotonCarga {

    private BotonCarga() {}

    public static void configurar(LayoutBotonCargaBinding b, CharSequence texto, View.OnClickListener alTocar) {
        b.btnPrincipal.setText(texto);
        b.btnPrincipal.setTag(texto);
        b.btnPrincipal.setOnClickListener(alTocar);
    }

    public static void cargando(LayoutBotonCargaBinding b, boolean cargando) {
        CharSequence texto = (CharSequence) b.btnPrincipal.getTag();
        b.btnPrincipal.setText(cargando ? "" : texto);
        b.btnPrincipal.setContentDescription(texto);
        b.btnPrincipal.setClickable(!cargando);
        b.progresoBoton.setVisibility(cargando ? View.VISIBLE : View.GONE);
    }
}
