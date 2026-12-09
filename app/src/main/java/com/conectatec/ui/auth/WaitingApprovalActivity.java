package com.conectatec.ui.auth;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.conectatec.R;
import com.conectatec.data.SessionManager;
import com.conectatec.databinding.ActivityWaitingApprovalBinding;
import com.conectatec.ui.common.Sesion;
import com.conectatec.ui.common.componentes.Dialogos;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.Margenes;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

// AUT-08 Esperando aprobación: la cuenta existe pero aún no tiene rol (UX-B5, UX-D1).
@AndroidEntryPoint
public class WaitingApprovalActivity extends AppCompatActivity {

    @Inject SessionManager sessionManager;

    private ActivityWaitingApprovalBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityWaitingApprovalBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Margenes.pantallaCompleta(binding.raizEspera);

        // TODO: llamar a AuthService.miSolicitud() para mostrar los datos que tiene el servidor
        binding.tvNombre.setText(valor(sessionManager.getNombre()));
        binding.tvCorreo.setText(valor(sessionManager.getCorreo()));
        EstilosChip.estado(binding.chipEstado, "PENDIENTE");
        binding.aviso.tvAviso.setText(R.string.aut_revision_aviso);

        binding.btnLogout.setOnClickListener(v -> Dialogos.cerrarSesion(this, () -> Sesion.cerrar(this)));
    }

    private static String valor(String texto) {
        return texto == null || texto.isEmpty() ? "—" : texto;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
