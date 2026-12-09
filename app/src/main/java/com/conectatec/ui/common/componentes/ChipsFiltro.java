package com.conectatec.ui.common.componentes;

import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.DrawableRes;
import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;

import com.conectatec.R;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

// Llena una fila de chips de filtro de selección única; el primero queda seleccionado (UX-A5).
public final class ChipsFiltro {

    public interface AlSeleccionar {
        void alSeleccionar(int indice);
    }

    private ChipsFiltro() {}

    public static void llenar(ChipGroup grupo, String[] opciones, int seleccionado, AlSeleccionar listener) {
        crear(grupo, opciones, null, seleccionado, R.layout.item_chip_filtro, listener);
    }

    // Chips con ícono propio, como los tipos de tarea (UX-B7)
    public static void llenarConIconos(ChipGroup grupo, String[] opciones, @DrawableRes int[] iconos,
                                       int seleccionado, AlSeleccionar listener) {
        crear(grupo, opciones, iconos, seleccionado, R.layout.item_chip_filtro_icono, listener);
    }

    public static int seleccionado(ChipGroup grupo) {
        View chip = grupo.findViewById(grupo.getCheckedChipId());
        return chip == null ? -1 : grupo.indexOfChild(chip);
    }

    public static void seleccionar(ChipGroup grupo, int indice) {
        if (indice >= 0 && indice < grupo.getChildCount()) {
            ((Chip) grupo.getChildAt(indice)).setChecked(true);
        }
    }

    private static void crear(ChipGroup grupo, String[] opciones, @Nullable int[] iconos, int seleccionado,
                              @LayoutRes int layout, AlSeleccionar listener) {
        grupo.removeAllViews();
        grupo.setOnCheckedStateChangeListener(null);
        LayoutInflater inflater = LayoutInflater.from(grupo.getContext());

        for (int i = 0; i < opciones.length; i++) {
            Chip chip = (Chip) inflater.inflate(layout, grupo, false);
            chip.setId(View.generateViewId());
            chip.setText(opciones[i]);
            if (iconos != null && iconos[i] != 0) chip.setChipIconResource(iconos[i]);
            chip.setOnCheckedChangeListener((c, marcado) -> describir((Chip) c, marcado));
            grupo.addView(chip);
            chip.setChecked(i == seleccionado);
            describir(chip, i == seleccionado);
        }

        grupo.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            listener.alSeleccionar(g.indexOfChild(g.findViewById(ids.get(0))));
        });
    }

    // TalkBack: "Filtro {nombre}, seleccionado" (UX-F3)
    private static void describir(Chip chip, boolean marcado) {
        chip.setContentDescription(chip.getContext().getString(
                marcado ? R.string.cd_filtro_seleccionado : R.string.cd_filtro, chip.getText()));
    }
}
