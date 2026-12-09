package com.conectatec.ui.common.componentes;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

// Capa del escáner: oscurece la cámara al 60 % fuera de un marco de 240 dp con esquinas blancas de 4 dp (UX-C5).
public class MarcoEscaneo extends View {

    private static final float LADO_DP = 240f;
    private static final float ESQUINA_DP = 40f;
    private static final float TRAZO_DP = 4f;

    private final Paint sombra = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint esquinas = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path oscuro = new Path();
    private final Path trazos = new Path();
    private final RectF marco = new RectF();

    public MarcoEscaneo(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        float d = getResources().getDisplayMetrics().density;
        sombra.setColor(Color.argb(153, 0, 0, 0));
        esquinas.setColor(Color.WHITE);
        esquinas.setStyle(Paint.Style.STROKE);
        esquinas.setStrokeWidth(TRAZO_DP * d);
        esquinas.setStrokeCap(Paint.Cap.ROUND);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    // Marco centrado, para colocar los textos arriba y abajo
    public RectF marco() {
        return marco;
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        float d = getResources().getDisplayMetrics().density;
        float lado = LADO_DP * d;
        float e = ESQUINA_DP * d;
        marco.set((w - lado) / 2f, (h - lado) / 2f, (w + lado) / 2f, (h + lado) / 2f);

        oscuro.reset();
        oscuro.setFillType(Path.FillType.EVEN_ODD);
        oscuro.addRect(0, 0, w, h, Path.Direction.CW);
        oscuro.addRect(marco, Path.Direction.CW);

        trazos.reset();
        float l = marco.left, t = marco.top, r = marco.right, b = marco.bottom;
        trazos.moveTo(l, t + e); trazos.lineTo(l, t); trazos.lineTo(l + e, t);
        trazos.moveTo(r - e, t); trazos.lineTo(r, t); trazos.lineTo(r, t + e);
        trazos.moveTo(r, b - e); trazos.lineTo(r, b); trazos.lineTo(r - e, b);
        trazos.moveTo(l + e, b); trazos.lineTo(l, b); trazos.lineTo(l, b - e);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawPath(oscuro, sombra);
        canvas.drawPath(trazos, esquinas);
    }
}
