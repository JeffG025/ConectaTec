package com.conectatec.data.repository;

import com.conectatec.data.SessionManager;
import com.conectatec.data.network.ApiService;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

/** Cuentas y sesión. Llamar fuera del hilo principal. */
@Singleton
public class CuentaRepository {

    /** El servidor respondió con un error. */
    public static class ErrorServidor extends Exception {
        public final int status;

        ErrorServidor(int status, String mensaje) {
            super(mensaje);
            this.status = status;
        }
    }

    private final ApiService api;
    private final SessionManager sesion;

    @Inject
    public CuentaRepository(ApiService api, SessionManager sesion) {
        this.api = api;
        this.sesion = sesion;
    }

    /** @return rol: ADMIN, DOCENTE o ESTUDIANTE */
    public String iniciarSesion(String correo, String contrasena) throws IOException, ErrorServidor {
        Map<String, String> body = new HashMap<>();
        body.put("username", correo);
        body.put("password", contrasena);
        return guardar(Respuesta.de(api.login(body)));
    }

    /** El autorregistro siempre crea alumnos. */
    public String registrar(String nombre, String apellidos, String numeroControl,
                            String correo, String contrasena) throws IOException, ErrorServidor {
        Map<String, String> body = new HashMap<>();
        body.put("nombre", nombre);
        body.put("apellidos", apellidos);
        body.put("numeroControl", numeroControl);
        body.put("email", correo);
        body.put("password", contrasena);
        return guardar(Respuesta.de(api.registro(body)));
    }

    /** Invalida el token en el servidor; sin red, la sesión local se borra igual. */
    public void cerrarSesion(String jwt) {
        try {
            api.logout("Bearer " + jwt).execute();
        } catch (IOException ignored) {
            // El token vence solo
        }
    }

    private String guardar(ApiService.Sesion s) {
        sesion.guardarSesion(s.token, s.rol, s.nombre);
        sesion.guardarCorreo(s.correo);
        return s.rol;
    }
}
