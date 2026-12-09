package com.conectatec.ui.common.componentes;

import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.StringRes;
import androidx.core.util.Consumer;

import com.conectatec.databinding.LayoutBuscadorBinding;

// Buscador que filtra 300 ms después de la última tecla y muestra ic_cerrar solo con texto (UX-A5).
public final class Buscador {

    private static final long ESPERA_MS = 300;

    private Buscador() {}

    public static void configurar(LayoutBuscadorBinding b, @StringRes int ayuda, Consumer<String> alBuscar) {
        Handler handler = new Handler(Looper.getMainLooper());
        Runnable[] pendiente = new Runnable[1];

        b.etBuscar.setHint(ayuda);
        b.etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int a, int c) {}

            @Override
            public void afterTextChanged(Editable s) {
                String texto = s.toString().trim();
                b.btnLimpiar.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                if (pendiente[0] != null) handler.removeCallbacks(pendiente[0]);
                pendiente[0] = () -> alBuscar.accept(texto);
                handler.postDelayed(pendiente[0], ESPERA_MS);
            }
        });

        b.btnLimpiar.setOnClickListener(v -> b.etBuscar.setText(""));

        b.etBuscar.setOnEditorActionListener((v, accion, evento) -> {
            if (accion != EditorInfo.IME_ACTION_SEARCH) return false;
            InputMethodManager imm = v.getContext().getSystemService(InputMethodManager.class);
            if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
            v.clearFocus();
            return true;
        });
    }

    public static String texto(LayoutBuscadorBinding b) {
        return b.etBuscar.getText() == null ? "" : b.etBuscar.getText().toString().trim();
    }
}
