package com.conectatec.ui.admin;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.fragment.NavHostFragment;

import com.conectatec.R;
import com.conectatec.databinding.ActivityMainAdminBinding;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.NavegacionInferior;
import com.conectatec.ui.common.componentes.NavegacionInferior.Pestana;

import dagger.hilt.android.AndroidEntryPoint;

// Contenedor del rol Administrativo con su barra de navegación (UX-A1).
// TODO: quitar el intent-filter del manifest cuando el login enrute por rol.
@AndroidEntryPoint
public class MainAdminActivity extends AppCompatActivity {

    private ActivityMainAdminBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityMainAdminBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Margenes.contenedorPantallas(binding.navHostAdmin);

        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.navHostAdmin);
        if (navHost == null) return;

        NavegacionInferior.configurar(binding.navInferior, navHost.getNavController(), new Pestana[]{
                new Pestana(R.id.adminDashboardFragment, R.drawable.ic_home, R.string.nav_inicio),
                new Pestana(R.id.adminUsuariosFragment, R.drawable.ic_users, R.string.nav_usuarios,
                        R.id.adminUsuarioDetalleFragment, R.id.adminGrupoDetalleFragment,
                        R.id.adminMiembrosGrupoFragment, R.id.adminAlumnoDetalleFragment),
                new Pestana(R.id.adminGruposFragment, R.drawable.ic_school, R.string.nav_grupos,
                        R.id.adminGrupoDetalleFragment, R.id.adminMiembrosGrupoFragment,
                        R.id.adminAlumnoDetalleFragment),
                new Pestana(R.id.adminActividadesFragment, R.drawable.ic_portfolio, R.string.nav_actividades,
                        R.id.adminActividadDetalleFragment),
                new Pestana(R.id.adminPerfilFragment, R.drawable.ic_perfil, R.string.nav_perfil,
                        R.id.ajustesFragment)
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
