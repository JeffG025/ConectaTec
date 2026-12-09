package com.conectatec.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.inputmethod.EditorInfo;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.conectatec.R;
import com.conectatec.databinding.ActivityLoginBinding;
import com.conectatec.ui.auth.LoginViewModel.ResultadoLogin;
import com.conectatec.ui.common.Sesion;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.componentes.BotonCarga;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.TextoCambiado;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import dagger.hilt.android.AndroidEntryPoint;

// AUT-02: inicio de sesión con correo institucional y contraseña (UX-A2, UX-F4).
@AndroidEntryPoint
public class LoginActivity extends AppCompatActivity {

    // Lo manda el Splash cuando el servidor rechaza el token guardado
    public static final String EXTRA_SESION_EXPIRADA = "sesion_expirada";

    private ActivityLoginBinding binding;
    private LoginViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Margenes.pantallaCompleta(binding.raizLogin);

        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);
        BotonCarga.configurar(binding.botonEntrar, getString(R.string.aut_login_titulo), v -> enviar());
        configurarCampos();
        observar();

        if (getIntent().getBooleanExtra(EXTRA_SESION_EXPIRADA, false)) {
            Avisos.mostrar(binding.getRoot(), getString(R.string.aut_sesion_expirada));
        }
    }

    private void configurarCampos() {
        TextoCambiado alEscribir = new TextoCambiado(() -> {
            binding.tilCorreo.setError(null);
            binding.tilContrasena.setError(null);
            actualizarBoton();
        });
        binding.etCorreo.addTextChangedListener(alEscribir);
        binding.etContrasena.addTextChangedListener(alEscribir);
        actualizarBoton();

        // El formato del correo se valida al salir del campo
        binding.etCorreo.setOnFocusChangeListener((v, foco) -> {
            if (!foco && !texto(binding.etCorreo).isEmpty()) correoValido();
        });

        binding.etContrasena.setOnEditorActionListener((v, accion, e) -> {
            if (accion != EditorInfo.IME_ACTION_DONE) return false;
            if (binding.botonEntrar.btnPrincipal.isEnabled()) enviar();
            return true;
        });

        binding.btnOlvidaste.setOnClickListener(v ->
                // TODO: abrir la recuperación de contraseña cuando el servidor la ofrezca
                Avisos.mostrar(binding.getRoot(), getString(R.string.aut_olvidaste_aviso)));

        binding.btnRegistrate.setOnClickListener(v -> {
            startActivity(new Intent(this, RegistroActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    // Deshabilitado hasta que ambos campos tengan texto
    private void actualizarBoton() {
        binding.botonEntrar.btnPrincipal.setEnabled(
                !texto(binding.etCorreo).isEmpty() && !texto(binding.etContrasena).isEmpty());
    }

    private boolean correoValido() {
        boolean valido = Patterns.EMAIL_ADDRESS.matcher(texto(binding.etCorreo)).matches();
        binding.tilCorreo.setError(valido ? null : getString(R.string.aut_error_correo));
        return valido;
    }

    private void enviar() {
        if (!correoValido()) return;
        viewModel.iniciarSesion(texto(binding.etCorreo), texto(binding.etContrasena));
    }

    private void observar() {
        viewModel.getResultado().observe(this, r -> {
            boolean cargando = r.tipo == ResultadoLogin.Tipo.CARGANDO;
            habilitarFormulario(!cargando);
            BotonCarga.cargando(binding.botonEntrar, cargando);

            switch (r.tipo) {
                case EXITO:
                    Sesion.abrirModulo(this, r.rol);
                    break;
                case CREDENCIALES:
                    binding.etContrasena.setText("");
                    binding.tilContrasena.setError(getString(R.string.aut_error_credenciales));
                    break;
                case BLOQUEADA:
                    binding.tilContrasena.setError(getString(R.string.aut_error_bloqueada, r.minutos));
                    binding.botonEntrar.btnPrincipal.setEnabled(false);
                    // TODO: volver a habilitar el botón cuando terminen los minutos de bloqueo
                    break;
                case DESACTIVADA:
                    new MaterialAlertDialogBuilder(this)
                            .setTitle(R.string.aut_desactivada_titulo)
                            .setMessage(R.string.aut_desactivada_texto)
                            .setPositiveButton(R.string.aut_entendido, null)
                            .show();
                    break;
                case SIN_CONEXION:
                    Avisos.conAccion(binding.getRoot(), getString(R.string.error_red_titulo),
                            getString(R.string.accion_reintentar), v -> enviar());
                    break;
                case SERVIDOR:
                    Avisos.mostrar(binding.getRoot(), getString(R.string.aut_error_servidor));
                    break;
                default:
                    break;
            }
        });
    }

    // Mientras se envía, los campos y los enlaces se deshabilitan
    private void habilitarFormulario(boolean habilitar) {
        binding.tilCorreo.setEnabled(habilitar);
        binding.tilContrasena.setEnabled(habilitar);
        binding.btnOlvidaste.setEnabled(habilitar);
        binding.btnRegistrate.setEnabled(habilitar);
        if (habilitar) actualizarBoton();
    }

    private static String texto(android.widget.EditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
