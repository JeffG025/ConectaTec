package com.conectatec.data.repository;

import org.json.JSONObject;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Response;

/** Ejecuta una llamada y convierte el error del servidor en excepción. Llamar fuera del hilo principal. */
public final class Respuesta {

    private Respuesta() {}

    public static <T> T de(Call<T> llamada) throws IOException, CuentaRepository.ErrorServidor {
        Response<T> r = llamada.execute();
        if (r.isSuccessful()) return r.body();
        String mensaje = "Error " + r.code();
        try {
            mensaje = new JSONObject(r.errorBody().string()).optString("mensaje", mensaje);
        } catch (Exception ignored) {
            // El cuerpo no era el formato de la API
        }
        throw new CuentaRepository.ErrorServidor(r.code(), mensaje);
    }
}
