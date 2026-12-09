package com.conectatec.ui.estudiante;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.fragment.NavHostFragment;

import com.conectatec.R;
import com.conectatec.databinding.ActivityMainEstudianteBinding;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.NavegacionInferior;
import com.conectatec.ui.common.componentes.NavegacionInferior.Pestana;

import dagger.hilt.android.AndroidEntryPoint;

// Contenedor del rol Alumno con su barra de navegación (UX-A1).
@AndroidEntryPoint
public class MainEstudianteActivity extends AppCompatActivity {

    @javax.inject.Inject com.conectatec.data.repository.ChatRepository chatRepository;

    private static final int INDICE_CHAT = 3;

    private ActivityMainEstudianteBinding binding;
    private NavegacionInferior navegacion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityMainEstudianteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        com.conectatec.ui.common.notificaciones.Notificaciones.activar(this);
        Margenes.contenedorPantallas(binding.navHostEstudiante);

        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.navHostEstudiante);
        if (navHost == null) return;

        navegacion = NavegacionInferior.configurar(binding.navInferior, navHost.getNavController(), new Pestana[]{
                new Pestana(R.id.estudianteDashboardFragment, R.drawable.ic_home, R.string.nav_inicio),
                new Pestana(R.id.estudianteGruposFragment, R.drawable.ic_school, R.string.nav_grupos,
                        R.id.estudianteGrupoDetalleFragment, R.id.estudianteUnirseGrupoFragment,
                        R.id.estudianteEscanearQrFragment),
                new Pestana(R.id.estudianteTareasFragment, R.drawable.ic_clipboard, R.string.nav_tareas,
                        R.id.estudianteTareaDetalleFragment, R.id.estudianteEntregarTareaFragment),
                new Pestana(R.id.estudianteChatFragment, R.drawable.ic_chat, R.string.nav_chat,
                        R.id.estudianteConversacionFragment),
                new Pestana(R.id.estudiantePerfilFragment, R.drawable.ic_perfil, R.string.nav_perfil,
                        R.id.ajustesFragment)
        }, R.id.estudianteConversacionFragment, R.id.estudianteEscanearQrFragment);

    }

    @Override
    protected void onResume() {
        super.onResume();
        // Punto en la pestaña Chat si hay mensajes sin leer
        new Thread(() -> {
            try {
                boolean hay = chatRepository.noLeidos() > 0;
                runOnUiThread(() -> {
                    if (navegacion != null) navegacion.mostrarPunto(INDICE_CHAT, hay);
                });
            } catch (Exception ignorada) {
                // Sin conexión: se deja el estado anterior
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
