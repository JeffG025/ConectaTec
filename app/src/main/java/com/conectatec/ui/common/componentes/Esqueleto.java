package com.conectatec.ui.common.componentes;

import android.animation.ObjectAnimator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.conectatec.R;
import com.conectatec.ui.common.UiState;

/**
 * Filas de relleno que laten mientras llega la lista del servidor.
 * Se ponen dentro del propio RecyclerView, así no dependen del layout de cada pantalla.
 */
public final class Esqueleto {

    private static final int FILAS = 6;

    private Esqueleto() {}

    /** Llamar al inicio del observador: pone el esqueleto al cargar y devuelve la lista real al terminar. */
    public static void segun(RecyclerView lista, RecyclerView.Adapter<?> real, UiState<?> estado) {
        if (estado instanceof UiState.Loading) mostrar(lista, real);
        else ocultar(lista, real);
    }

    /** Solo si la lista aún está vacía; al recargar con datos a la vista no se tapa lo que ya hay. */
    public static void mostrar(RecyclerView lista, RecyclerView.Adapter<?> real) {
        if (real.getItemCount() > 0 || lista.getAdapter() instanceof Relleno) return;
        lista.setAdapter(new Relleno());
    }

    public static void ocultar(RecyclerView lista, RecyclerView.Adapter<?> real) {
        if (lista.getAdapter() instanceof Relleno) lista.setAdapter(real);
    }

    /** Para pantallas que no son lista (Inicio): las tarjetas vacías laten mientras llega el dato. */
    public static void latido(View contenido, boolean cargando) {
        Object actual = contenido.getTag(R.id.tag_esqueleto);
        if (cargando && actual == null) {
            ObjectAnimator a = ObjectAnimator.ofFloat(contenido, View.ALPHA, 1f, 0.45f);
            a.setDuration(800);
            a.setRepeatMode(ObjectAnimator.REVERSE);
            a.setRepeatCount(ObjectAnimator.INFINITE);
            a.setInterpolator(new LinearInterpolator());
            contenido.setTag(R.id.tag_esqueleto, a);
            a.start();
        } else if (!cargando && actual instanceof ObjectAnimator) {
            ((ObjectAnimator) actual).cancel();
            contenido.setTag(R.id.tag_esqueleto, null);
            contenido.setAlpha(1f);
        }
    }

    private static final class Relleno extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
            View fila = LayoutInflater.from(padre.getContext()).inflate(R.layout.item_esqueleto, padre, false);
            return new RecyclerView.ViewHolder(fila) {};
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int posicion) {}

        @Override
        public int getItemCount() {
            return FILAS;
        }

        @Override
        public void onViewAttachedToWindow(@NonNull RecyclerView.ViewHolder holder) {
            ObjectAnimator latido = ObjectAnimator.ofFloat(holder.itemView, View.ALPHA, 1f, 0.4f);
            latido.setDuration(800);
            latido.setRepeatMode(ObjectAnimator.REVERSE);
            latido.setRepeatCount(ObjectAnimator.INFINITE);
            latido.setInterpolator(new LinearInterpolator());
            holder.itemView.setTag(R.id.tag_esqueleto, latido);
            latido.start();
        }

        @Override
        public void onViewDetachedFromWindow(@NonNull RecyclerView.ViewHolder holder) {
            Object latido = holder.itemView.getTag(R.id.tag_esqueleto);
            if (latido instanceof ObjectAnimator) ((ObjectAnimator) latido).cancel();
            holder.itemView.setAlpha(1f);
        }
    }
}
