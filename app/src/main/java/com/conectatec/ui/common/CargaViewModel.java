package com.conectatec.ui.common;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// ViewModel genérico para pantallas que solo cargan un dato del repositorio en segundo plano.
public class CargaViewModel<T> extends ViewModel {

    private static final ExecutorService FONDO = Executors.newCachedThreadPool();

    private final MutableLiveData<UiState<T>> estado = new MutableLiveData<>();

    public LiveData<UiState<T>> getEstado() {
        return estado;
    }

    // Ejecuta la carga una sola vez; al girar la pantalla se reutiliza el resultado
    public void cargar(Callable<T> carga) {
        if (estado.getValue() != null) return;
        recargar(carga);
    }

    public void recargar(Callable<T> carga) {
        estado.setValue(UiState.Loading.get());
        FONDO.execute(() -> {
            try {
                estado.postValue(new UiState.Success<>(carga.call()));
            } catch (Exception e) {
                estado.postValue(new UiState.Error<>(e.getMessage() == null ? "" : e.getMessage()));
            }
        });
    }
}
