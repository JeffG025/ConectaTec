package com.conectatec.ui.common.componentes;

import android.text.Editable;
import android.text.TextWatcher;

// TextWatcher que solo avisa después de cada cambio, para habilitar botones y limpiar errores (UX-F4).
public final class TextoCambiado implements TextWatcher {

    private final Runnable alCambiar;

    public TextoCambiado(Runnable alCambiar) {
        this.alCambiar = alCambiar;
    }

    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

    @Override
    public void afterTextChanged(Editable s) {
        alCambiar.run();
    }
}
