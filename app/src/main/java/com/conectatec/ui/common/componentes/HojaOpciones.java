package com.conectatec.ui.common.componentes;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.conectatec.R;
import com.conectatec.databinding.HojaOpcionesBinding;
import com.conectatec.databinding.ItemOpcionHojaBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.List;

// Hoja inferior con filas de 56 dp; con radio marca la opción actual (UX-B14, UX-B1).
public final class HojaOpciones {

    public static final class Opcion {
        final @DrawableRes int icono;
        final CharSequence texto;
        final boolean destructiva;

        public Opcion(@DrawableRes int icono, CharSequence texto) {
            this(icono, texto, false);
        }

        public Opcion(@DrawableRes int icono, CharSequence texto, boolean destructiva) {
            this.icono = icono;
            this.texto = texto;
            this.destructiva = destructiva;
        }
    }

    public interface AlElegir {
        void alElegir(int indice);
    }

    private HojaOpciones() {}

    // seleccionada = -1 para una lista de acciones sin radio
    public static BottomSheetDialog mostrar(Context ctx, @Nullable CharSequence titulo, List<Opcion> opciones,
                                            int seleccionada, AlElegir listener) {
        BottomSheetDialog hoja = new BottomSheetDialog(ctx);
        LayoutInflater inflater = LayoutInflater.from(ctx);
        HojaOpcionesBinding b = HojaOpcionesBinding.inflate(inflater);

        b.tvTituloHoja.setText(titulo);
        b.tvTituloHoja.setVisibility(TextUtils.isEmpty(titulo) ? View.GONE : View.VISIBLE);

        for (int i = 0; i < opciones.size(); i++) {
            Opcion o = opciones.get(i);
            ItemOpcionHojaBinding fila = ItemOpcionHojaBinding.inflate(inflater, b.contenedorOpciones, false);
            int color = ContextCompat.getColor(ctx, o.destructiva ? R.color.colorError : R.color.colorOnSurface);
            fila.ivOpcion.setImageResource(o.icono);
            fila.ivOpcion.setImageTintList(ColorStateList.valueOf(color));
            fila.tvOpcion.setText(o.texto);
            fila.tvOpcion.setTextColor(color);
            if (seleccionada >= 0) {
                fila.radioOpcion.setVisibility(View.VISIBLE);
                fila.radioOpcion.setChecked(i == seleccionada);
            }
            final int indice = i;
            fila.filaOpcion.setOnClickListener(v -> {
                hoja.dismiss();
                listener.alElegir(indice);
            });
            b.contenedorOpciones.addView(fila.getRoot());
        }

        hoja.setContentView(b.getRoot());
        hoja.show();
        return hoja;
    }
}
