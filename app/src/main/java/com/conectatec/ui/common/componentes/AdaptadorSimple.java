package com.conectatec.ui.common.componentes;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;

import java.util.ArrayList;
import java.util.List;

// Adaptador genérico con ViewBinding: cada lista solo dice cómo inflar y cómo llenar su fila.
public class AdaptadorSimple<T, B extends ViewBinding> extends RecyclerView.Adapter<AdaptadorSimple.Fila<B>> {

    public interface Inflador<B> {
        B inflar(LayoutInflater inflater, ViewGroup padre, boolean adjuntar);
    }

    public interface Enlazador<T, B> {
        void enlazar(B binding, T elemento, int posicion, int total);
    }

    static final class Fila<B extends ViewBinding> extends RecyclerView.ViewHolder {
        final B binding;

        Fila(B binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private final Inflador<B> inflador;
    private final Enlazador<T, B> enlazador;
    private final List<T> datos = new ArrayList<>();

    public AdaptadorSimple(Inflador<B> inflador, Enlazador<T, B> enlazador) {
        this.inflador = inflador;
        this.enlazador = enlazador;
    }

    public void setDatos(List<T> nuevos) {
        datos.clear();
        datos.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Fila<B> onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Fila<>(inflador.inflar(LayoutInflater.from(padre.getContext()), padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Fila<B> fila, int posicion) {
        enlazador.enlazar(fila.binding, datos.get(posicion), posicion, datos.size());
    }

    @Override
    public int getItemCount() {
        return datos.size();
    }
}
