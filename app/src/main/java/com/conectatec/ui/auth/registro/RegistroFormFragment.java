package com.conectatec.ui.auth.registro;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.databinding.FragmentRegistroFormBinding;
import com.conectatec.ui.common.componentes.Dialogos;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.TextoCambiado;
import com.google.android.material.textfield.TextInputLayout;

// AUT-03 Crear cuenta: paso 1 de 3 del registro (UX-F4, UX-A7).
public class RegistroFormFragment extends Fragment {

    private FragmentRegistroFormBinding binding;
    private RegistroViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegistroFormBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(RegistroViewModel.class);

        Encabezado.interno(binding.encabezado, getString(R.string.aut_crear_cuenta),
                getString(R.string.aut_registro), v -> salir());
        PasosRegistro.mostrar(binding.pasos, 1);

        configurarCampo(binding.etNombreCompleto, binding.tilNombreCompleto, this::nombreValido);
        configurarCampo(binding.etApellidos, binding.tilApellidos, this::apellidosValidos);
        configurarCampo(binding.etNumeroControl, binding.tilNumeroControl, this::controlValido);
        configurarCampo(binding.etCorreo, binding.tilCorreo, this::correoValido);
        configurarCampo(binding.etContrasena, binding.tilContrasena, this::contrasenaValida);
        configurarCampo(binding.etConfirmarContrasena, binding.tilConfirmarContrasena, this::confirmacionValida);
        actualizarBoton();

        binding.btnSiguiente.setOnClickListener(v -> siguiente());
        binding.btnIrLogin.setOnClickListener(v -> salir());

        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        salir();
                    }
                });
    }

    private interface Validacion {
        boolean validar();
    }

    // Valida al salir del campo; si ya tenía error, se quita en cuanto se corrige
    private void configurarCampo(EditText campo, TextInputLayout til, Validacion validacion) {
        campo.setOnFocusChangeListener((v, foco) -> {
            if (!foco && !texto(campo).isEmpty()) validacion.validar();
        });
        campo.addTextChangedListener(new TextoCambiado(() -> {
            if (til.getError() != null) validacion.validar();
            actualizarBoton();
        }));
    }

    // «Siguiente» se habilita cuando los campos obligatorios tienen contenido
    private void actualizarBoton() {
        binding.btnSiguiente.setEnabled(!texto(binding.etNombreCompleto).isEmpty()
                && !texto(binding.etApellidos).isEmpty()
                && !texto(binding.etNumeroControl).isEmpty()
                && !texto(binding.etCorreo).isEmpty()
                && !texto(binding.etContrasena).isEmpty()
                && !texto(binding.etConfirmarContrasena).isEmpty());
    }

    private boolean nombreValido() {
        return marcar(binding.tilNombreCompleto, texto(binding.etNombreCompleto).length() >= 2,
                R.string.aut_error_nombre);
    }

    private boolean apellidosValidos() {
        return marcar(binding.tilApellidos, texto(binding.etApellidos).length() >= 2,
                R.string.aut_error_obligatorio);
    }

    private boolean controlValido() {
        int largo = texto(binding.etNumeroControl).length();
        return marcar(binding.tilNumeroControl, largo > 0 && largo <= 20, R.string.aut_error_obligatorio);
    }

    // TODO: el servidor responde «Usa tu correo institucional» o «Este correo ya está registrado»
    private boolean correoValido() {
        return marcar(binding.tilCorreo, Patterns.EMAIL_ADDRESS.matcher(texto(binding.etCorreo)).matches(),
                R.string.aut_error_correo);
    }

    private boolean contrasenaValida() {
        String c = texto(binding.etContrasena);
        boolean valida = c.length() >= 8 && c.matches(".*[A-Za-zÁÉÍÓÚáéíóúÑñ].*") && c.matches(".*\\d.*");
        if (!valida) {
            binding.tilContrasena.setError(getString(R.string.aut_error_contrasena));
        } else {
            binding.tilContrasena.setError(null);
            binding.tilContrasena.setHelperText(getString(R.string.aut_ayuda_contrasena));
        }
        return valida;
    }

    private boolean confirmacionValida() {
        return marcar(binding.tilConfirmarContrasena,
                texto(binding.etConfirmarContrasena).equals(texto(binding.etContrasena)),
                R.string.aut_error_no_coinciden);
    }

    private boolean marcar(TextInputLayout til, boolean valido, int error) {
        til.setError(valido ? null : getString(error));
        return valido;
    }

    private void siguiente() {
        boolean valido = nombreValido() & apellidosValidos() & controlValido() & correoValido() & contrasenaValida() & confirmacionValida();
        if (!valido) return;
        viewModel.setNombre(texto(binding.etNombreCompleto));
        viewModel.setApellidos(texto(binding.etApellidos));
        viewModel.setNumeroControl(texto(binding.etNumeroControl));
        viewModel.setCorreo(texto(binding.etCorreo));
        viewModel.setContrasena(texto(binding.etContrasena));
        Navigation.findNavController(requireView()).navigate(R.id.action_form_to_foto);
    }

    // Con datos escritos pide confirmar antes de salir del registro
    private void salir() {
        boolean conDatos = !texto(binding.etNombreCompleto).isEmpty() || !texto(binding.etApellidos).isEmpty()
                || !texto(binding.etNumeroControl).isEmpty() || !texto(binding.etCorreo).isEmpty()
                || !texto(binding.etContrasena).isEmpty() || !texto(binding.etConfirmarContrasena).isEmpty();
        if (conDatos) {
            Dialogos.descartarCambios(requireContext(), () -> requireActivity().finish());
        } else {
            requireActivity().finish();
        }
    }

    private static String texto(EditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
