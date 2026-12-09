package com.conectatec.ui.common.componentes;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.conectatec.R;
import com.conectatec.databinding.ItemGraficaDonaBinding;
import com.conectatec.ui.common.ThemePreferenceManager;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.util.ArrayList;
import java.util.List;

// Gráficas de dona del Inicio en un carrusel con puntos de página (UX-C6, UX-B8).
public final class DonaGrafica {

    public static final class Segmento {
        final String etiqueta;
        final int valor;
        final @ColorRes int color;

        public Segmento(String etiqueta, int valor, @ColorRes int color) {
            this.etiqueta = etiqueta;
            this.valor = valor;
            this.color = color;
        }
    }

    public static final class Grafica {
        final String titulo;
        final List<Segmento> segmentos;

        public Grafica(String titulo, List<Segmento> segmentos) {
            this.titulo = titulo;
            this.segmentos = segmentos;
        }
    }

    private static final int LLENADO_MS = 600;

    private DonaGrafica() {}

    // Carrusel horizontal; los puntos son de 8 dp separados 8 dp, el activo en color primario
    public static void carrusel(ViewPager2 paginas, LinearLayout puntos, List<Grafica> graficas) {
        AdaptadorSimple<Grafica, ItemGraficaDonaBinding> adaptador = new AdaptadorSimple<>(
                ItemGraficaDonaBinding::inflate, (b, g, pos, total) -> mostrar(b, g));
        paginas.setAdapter(adaptador);
        adaptador.setDatos(graficas);

        Context ctx = paginas.getContext();
        int lado = dp(ctx, 8);
        puntos.removeAllViews();
        for (int i = 0; i < graficas.size(); i++) {
            View punto = new View(ctx);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(lado, lado);
            if (i > 0) lp.setMarginStart(lado);
            punto.setLayoutParams(lp);
            punto.setBackground(circulo(ctx, R.color.colorDivider));
            puntos.addView(punto);
        }
        paginas.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int pagina) {
                for (int i = 0; i < puntos.getChildCount(); i++) {
                    puntos.getChildAt(i).setBackground(circulo(ctx,
                            i == pagina ? R.color.colorPrimary : R.color.colorOnSurfaceVariant));
                }
                puntos.setContentDescription(ctx.getString(R.string.graf_pagina, pagina + 1, graficas.size()));
            }
        });
    }

    public static void mostrar(ItemGraficaDonaBinding b, Grafica g) {
        Context ctx = b.getRoot().getContext();
        b.tvTituloGrafica.setText(g.titulo);

        int total = 0;
        for (Segmento s : g.segmentos) total += s.valor;

        List<PieEntry> entradas = new ArrayList<>();
        List<Integer> colores = new ArrayList<>();
        if (total == 0) {
            // Sin datos: dona completa en el color de divisor con el texto «Sin datos aún»
            entradas.add(new PieEntry(1f));
            colores.add(ContextCompat.getColor(ctx, R.color.colorDonaVacia));
            b.tvTotal.setVisibility(View.GONE);
            b.tvEtiquetaTotal.setText(R.string.graf_sin_datos);
        } else {
            for (Segmento s : g.segmentos) {
                if (s.valor == 0) continue;
                entradas.add(new PieEntry(s.valor));
                colores.add(ContextCompat.getColor(ctx, s.color));
            }
            b.tvTotal.setVisibility(View.VISIBLE);
            b.tvTotal.setText(String.valueOf(total));
            b.tvEtiquetaTotal.setText(R.string.graf_total);
        }

        PieDataSet datos = new PieDataSet(entradas, "");
        datos.setColors(colores);
        datos.setDrawValues(false);
        datos.setSliceSpace(0f);
        configurar(b.dona);
        b.dona.setData(new PieData(datos));
        if (ThemePreferenceManager.animacionesReducidas(ctx)) {
            b.dona.invalidate();
        } else {
            b.dona.animateY(LLENADO_MS);
        }

        llenarLeyenda(b.leyenda, g.segmentos);
        StringBuilder descripcion = new StringBuilder(g.titulo).append(": ");
        for (Segmento s : g.segmentos) descripcion.append(s.etiqueta).append(' ').append(s.valor).append(", ");
        b.getRoot().setContentDescription(descripcion);
    }

    // Anillo de 24 dp sobre 160 dp: el hueco es el 70 % del radio
    private static void configurar(PieChart dona) {
        dona.getDescription().setEnabled(false);
        dona.getLegend().setEnabled(false);
        dona.setDrawEntryLabels(false);
        dona.setHoleRadius(70f);
        dona.setTransparentCircleRadius(0f);
        dona.setHoleColor(Color.TRANSPARENT);
        dona.setRotationEnabled(false);
        dona.setTouchEnabled(false);
        dona.setHighlightPerTapEnabled(false);
    }

    // Leyenda en dos columnas: punto de 8 dp, etiqueta en 12sp y valor en 12sp medium
    private static void llenarLeyenda(GridLayout leyenda, List<Segmento> segmentos) {
        Context ctx = leyenda.getContext();
        leyenda.removeAllViews();
        for (Segmento s : segmentos) {
            LinearLayout item = new LinearLayout(ctx);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(0, dp(ctx, 4), 0, dp(ctx, 4));
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            lp.width = 0;
            item.setLayoutParams(lp);

            View punto = new View(ctx);
            punto.setLayoutParams(new LinearLayout.LayoutParams(dp(ctx, 8), dp(ctx, 8)));
            punto.setBackground(circulo(ctx, s.color));
            item.addView(punto);

            TextView etiqueta = texto(ctx, s.etiqueta, false);
            etiqueta.setPadding(dp(ctx, 8), 0, dp(ctx, 6), 0);
            item.addView(etiqueta);
            item.addView(texto(ctx, String.valueOf(s.valor), true));
            leyenda.addView(item);
        }
    }

    private static TextView texto(Context ctx, String texto, boolean medium) {
        TextView tv = new TextView(ctx);
        tv.setText(texto);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTextColor(ContextCompat.getColor(ctx, medium ? R.color.colorOnSurface : R.color.colorOnSurfaceVariant));
        if (medium) tv.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        return tv;
    }

    private static GradientDrawable circulo(Context ctx, @ColorRes int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(ContextCompat.getColor(ctx, color));
        return d;
    }

    private static int dp(Context ctx, int valor) {
        return Math.round(valor * ctx.getResources().getDisplayMetrics().density);
    }
}
