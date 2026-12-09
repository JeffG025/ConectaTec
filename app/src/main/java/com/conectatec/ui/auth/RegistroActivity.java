package com.conectatec.ui.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.conectatec.databinding.ActivityRegistroBinding;
import com.conectatec.ui.common.componentes.Margenes;

import dagger.hilt.android.AndroidEntryPoint;

// Contenedor del registro (AUT-03 a AUT-07); los datos viven en RegistroViewModel.
@AndroidEntryPoint
public class RegistroActivity extends AppCompatActivity {

    private ActivityRegistroBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityRegistroBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Margenes.contenedorPantallas(binding.navHostRegistro);
    }

    // Después de registrarse no se puede volver a Login ni al registro (UX-A7)
    public void irAEspera() {
        Intent intent = new Intent(this, WaitingApprovalActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
