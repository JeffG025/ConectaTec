package com.conectatec.ui.common.componentes;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.view.View;

// Copia un texto y lo confirma con Snackbar, por ejemplo «Código copiado» (UX-C5).
public final class Portapapeles {

    private Portapapeles() {}

    public static void copiar(View vista, String texto, CharSequence aviso) {
        ClipboardManager portapapeles = vista.getContext().getSystemService(ClipboardManager.class);
        if (portapapeles != null) portapapeles.setPrimaryClip(ClipData.newPlainText(aviso, texto));
        Avisos.mostrar(vista, aviso);
    }
}
