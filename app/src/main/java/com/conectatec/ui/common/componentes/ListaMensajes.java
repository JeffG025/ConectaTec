package com.conectatec.ui.common.componentes;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.conectatec.R;
import com.conectatec.data.model.Mensaje;
import com.conectatec.databinding.ItemBurbujaBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Mensajes de una conversación con la forma y los colores del documento (UX-B8).
public class ListaMensajes extends RecyclerView.Adapter<ListaMensajes.Fila> {

    static final class Fila extends RecyclerView.ViewHolder {
        final ItemBurbujaBinding b;

        Fila(ItemBurbujaBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }

    private final List<Mensaje> mensajes = new ArrayList<>();
    private final boolean grupo;
    private final String separador;
    private java.util.function.Consumer<com.conectatec.data.model.Adjunto> alTocarArchivo;

    // separador: «Hoy», «Ayer» o la fecha del primer mensaje
    public ListaMensajes(boolean grupo, String separador) {
        this.grupo = grupo;
        this.separador = separador;
    }

    public void setAlTocarArchivo(java.util.function.Consumer<com.conectatec.data.model.Adjunto> alTocar) {
        this.alTocarArchivo = alTocar;
    }

    public void setMensajes(List<Mensaje> nuevos) {
        mensajes.clear();
        mensajes.addAll(nuevos);
        notifyDataSetChanged();
    }

    public void agregar(Mensaje m) {
        mensajes.add(m);
        notifyItemInserted(mensajes.size() - 1);
        if (mensajes.size() > 1) notifyItemChanged(mensajes.size() - 2);
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Fila(ItemBurbujaBinding.inflate(LayoutInflater.from(padre.getContext()), padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int pos) {
        ItemBurbujaBinding b = fila.b;
        Context ctx = b.getRoot().getContext();
        Mensaje m = mensajes.get(pos);
        Mensaje anterior = pos > 0 ? mensajes.get(pos - 1) : null;
        boolean mismoRemitente = anterior != null && anterior.esMio == m.esMio
                && Objects.equals(anterior.autorNombre, m.autorNombre);

        b.tvSeparador.setVisibility(pos == 0 ? View.VISIBLE : View.GONE);
        b.tvSeparador.setText(separador);

        // 4 dp entre mensajes seguidos del mismo remitente y 12 dp entre remitentes distintos
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) b.burbuja.getLayoutParams();
        lp.gravity = m.esMio ? Gravity.END : Gravity.START;
        lp.topMargin = dp(ctx, pos == 0 ? 0 : mismoRemitente ? 4 : 12);
        b.burbuja.setLayoutParams(lp);
        b.burbuja.setBackgroundResource(m.esMio ? R.drawable.bg_burbuja_enviada : R.drawable.bg_burbuja_recibida);

        // Ancho máximo: 75 % de la pantalla
        int ancho = (int) (ctx.getResources().getDisplayMetrics().widthPixels * 0.75f) - dp(ctx, 24);
        b.tvTexto.setMaxWidth(ancho);

        int texto = ContextCompat.getColor(ctx, m.esMio ? R.color.colorOnBurbujaEnviada : R.color.colorOnSurface);
        b.tvTexto.setTextColor(texto);
        boolean conArchivo = m.archivos != null && !m.archivos.isEmpty();
        b.tvTexto.setText(conArchivo && "\uD83D\uDCCE".equals(m.texto) ? m.archivos.get(0).nombre : m.texto);
        b.burbuja.setOnClickListener(conArchivo && alTocarArchivo != null
                ? v -> alTocarArchivo.accept(m.archivos.get(0)) : null);
        b.tvHora.setTextColor(m.esMio ? texto : ContextCompat.getColor(ctx, R.color.colorOnSurfaceVariant));
        b.tvHora.setText(m.hora);
        b.ivAdjunto.setVisibility(m.tieneAdjunto ? View.VISIBLE : View.GONE);
        b.ivAdjunto.setImageTintList(ColorStateList.valueOf(texto));

        // En los grupos, el nombre de quien escribe va arriba de su primer mensaje seguido
        boolean conNombre = grupo && !m.esMio && !mismoRemitente && m.autorNombre != null;
        b.tvRemitente.setVisibility(conNombre ? View.VISIBLE : View.GONE);
        b.tvRemitente.setText(m.autorNombre);
        b.burbuja.setContentDescription((m.esMio ? "Tú" : m.autorNombre) + ": " + m.texto + ", " + m.hora);
    }

    @Override
    public int getItemCount() {
        return mensajes.size();
    }

    private static int dp(Context ctx, int valor) {
        return Math.round(valor * ctx.getResources().getDisplayMetrics().density);
    }
}
