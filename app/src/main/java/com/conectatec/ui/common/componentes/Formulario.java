package com.conectatec.ui.common.componentes;

import android.widget.EditText;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.conectatec.databinding.LayoutEncabezadoBinding;

// Formularios: encabezado interno y Atrás que piden «¿Descartar cambios?» si hay datos escritos (UX-A7).
public final class Formulario {

    public interface HayCambios {
        boolean hay();
    }

    private Formulario() {}

    public static void protegerSalida(Fragment f, LayoutEncabezadoBinding encabezado, CharSequence titulo,
                                      @Nullable CharSequence subtitulo, HayCambios cambios) {
        Runnable salir = () -> {
            if (cambios.hay()) {
                Dialogos.descartarCambios(f.requireContext(), () -> NavHostFragment.findNavController(f).popBackStack());
            } else {
                NavHostFragment.findNavController(f).popBackStack();
            }
        };
        Encabezado.interno(encabezado, titulo, subtitulo, v -> salir.run());
        f.requireActivity().getOnBackPressedDispatcher().addCallback(f.getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        salir.run();
                    }
                });
    }

    public static String texto(EditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }
}
