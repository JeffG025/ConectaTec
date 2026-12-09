package com.conectatec.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.conectatec.data.SessionManager;
import com.conectatec.data.model.LoginResponse;
import com.conectatec.data.repository.AuthRepository;
import com.conectatec.data.repository.CuentaRepository;
import com.conectatec.ui.common.UiState;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import java.io.IOException;
import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class LoginViewModel extends ViewModel {

    // Resultado de Iniciar sesión con correo y contraseña (UX-A2)
    public static final class ResultadoLogin {
        public enum Tipo { CARGANDO, EXITO, CREDENCIALES, BLOQUEADA, DESACTIVADA, SIN_CONEXION, SERVIDOR }

        public final Tipo tipo;
        public final String rol;
        public final int minutos;

        private ResultadoLogin(Tipo tipo, String rol, int minutos) {
            this.tipo = tipo;
            this.rol = rol;
            this.minutos = minutos;
        }

        static ResultadoLogin de(Tipo tipo) { return new ResultadoLogin(tipo, null, 0); }
    }

    private final AuthRepository authRepository;
    private final SessionManager sessionManager;
    private CuentaRepository cuentaRepository;
    private final Executor executor;
    private final MutableLiveData<ResultadoLogin> resultado = new MutableLiveData<>();

    private final MutableLiveData<UiState<String>> state = new MutableLiveData<>();

    @Inject
    public LoginViewModel(AuthRepository authRepository, SessionManager sessionManager,
                          CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
        this.authRepository = authRepository;
        this.sessionManager = sessionManager;
        this.executor       = Executors.newSingleThreadExecutor();
    }

    /** Constructor package-private para tests unitarios. */
    LoginViewModel(AuthRepository authRepository, SessionManager sessionManager, Executor executor) {
        this.authRepository = authRepository;
        this.sessionManager = sessionManager;
        this.executor       = executor;
    }

    public LiveData<UiState<String>> getState() {
        return state;
    }

    public LiveData<ResultadoLogin> getResultado() {
        return resultado;
    }

    // Envía correo y contraseña; el resultado llega por getResultado()
    public void iniciarSesion(String correo, String contrasena) {
        resultado.setValue(ResultadoLogin.de(ResultadoLogin.Tipo.CARGANDO));
        executor.execute(() -> {
            ResultadoLogin r;
            try {
                String rol = cuentaRepository.iniciarSesion(correo, contrasena);
                r = new ResultadoLogin(ResultadoLogin.Tipo.EXITO, rol, 0);
            } catch (CuentaRepository.ErrorServidor e) {
                r = ResultadoLogin.de(e.status == 401 ? ResultadoLogin.Tipo.CREDENCIALES
                        : e.status == 0 ? ResultadoLogin.Tipo.DESACTIVADA
                        : ResultadoLogin.Tipo.SERVIDOR);
            } catch (IOException e) {
                r = ResultadoLogin.de(ResultadoLogin.Tipo.SIN_CONEXION);
            }
            resultado.postValue(r);
        });
    }

    /**
     * Valida el dominio del email y, si es institucional, llama al backend.
     * El estado resultante se emite en getState():
     *   - UiState.Error si el dominio no es válido
     *   - UiState.Loading mientras se espera respuesta del backend
     *   - UiState.Success<String> con el rol si el backend responde OK
     *   - UiState.Error con mensaje si el backend falla
     */
    public void loginConGoogle(String idToken, String email) {
        // TODO: reactivar cuando el dominio institucional esté configurado en AuthConstants
        // if (!AuthConstants.esDominioValido(email)) {
        //     state.setValue(new UiState.Error<>("Solo se permiten cuentas " + AuthConstants.DOMINIO_INSTITUCIONAL));
        //     return;
        // }

        state.setValue(UiState.Loading.get());
        executor.execute(() -> {
            try {
                LoginResponse resp = authRepository.loginConGoogle(idToken);
                sessionManager.guardarSesion(resp.jwt, resp.rol, resp.nombre);
                state.postValue(new UiState.Success<>(resp.rol));
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : "Error de autenticación";
                state.postValue(new UiState.Error<>(msg));
            }
        });
    }
}
