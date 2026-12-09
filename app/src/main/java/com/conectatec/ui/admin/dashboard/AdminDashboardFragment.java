package com.conectatec.ui.admin.dashboard;

import com.conectatec.ui.common.componentes.Esqueleto;
import com.conectatec.ui.admin.AdminDatos;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.databinding.FragmentAdminDashboardBinding;
import com.conectatec.databinding.ItemIndicadorBinding;
import com.conectatec.ui.admin.DatosPruebaAdmin;
import com.conectatec.ui.admin.usuarios.AdminUsuariosFragment;
import com.conectatec.ui.common.Sesion;
import com.conectatec.ui.common.componentes.DonaGrafica;
import com.conectatec.ui.common.componentes.DonaGrafica.Grafica;
import com.conectatec.ui.common.componentes.DonaGrafica.Segmento;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.NavegacionInferior;

import java.util.Arrays;

import dagger.hilt.android.AndroidEntryPoint;

// ADM-01 Inicio del Administrativo: accesos directos y gráficas (UX-A4, UX-C6).
@AndroidEntryPoint
public class AdminDashboardFragment extends Fragment {

    private FragmentAdminDashboardBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        NavController nav = Navigation.findNavController(view);
        String nombre = Sesion.manager(requireContext()).getNombre();
        if (nombre == null) nombre = "Luis Miguel Ramírez";

        Encabezado.principal(binding.encabezado, getString(R.string.nav_inicio),
                getString(R.string.adm_hola, nombreCorto(nombre)));
        Encabezado.avatar(binding.encabezado, nombre,
                v -> NavegacionInferior.irAPestana(nav, R.id.adminPerfilFragment, null));
        Margenes.sobreNavegacion(binding.scrollInicio);

        if (AdminDatos.cargado) pintar();
        else Esqueleto.latido(binding.scrollInicio, true);
        AdminDatos.refrescar(this, () -> {
            Esqueleto.latido(binding.scrollInicio, false);
            pintar();
        });
    }

    private void pintar() {
        if (binding == null) return;
        NavController nav = Navigation.findNavController(requireView());
        int pendientes = DatosPruebaAdmin.contarRol("PENDIENTE");
        Bundle pestanaPendientes = new Bundle();
        pestanaPendientes.putInt(AdminUsuariosFragment.ARG_PESTANA, AdminUsuariosFragment.PESTANA_PENDIENTES);

        indicador(binding.indUsuarios, R.drawable.ic_users, DatosPruebaAdmin.USUARIOS.size(),
                R.string.adm_ind_usuarios, v -> NavegacionInferior.irAPestana(nav, R.id.adminUsuariosFragment, null));
        indicador(binding.indPendientes, R.drawable.ic_pendiente, pendientes, R.string.adm_ind_pendientes,
                v -> NavegacionInferior.irAPestana(nav, R.id.adminUsuariosFragment, pestanaPendientes));
        indicador(binding.indGrupos, R.drawable.ic_school, DatosPruebaAdmin.gruposActivos(),
                R.string.adm_ind_grupos, v -> NavegacionInferior.irAPestana(nav, R.id.adminGruposFragment, null));
        indicador(binding.indTareas, R.drawable.ic_clipboard, DatosPruebaAdmin.ACTIVIDADES.size(),
                R.string.adm_ind_tareas, v -> NavegacionInferior.irAPestana(nav, R.id.adminActividadesFragment, null));

        int[] rangos = DatosPruebaAdmin.CALIFICACIONES_POR_RANGO;
        DonaGrafica.carrusel(binding.carruselGraficas, binding.puntosCarrusel, Arrays.asList(
                new Grafica(getString(R.string.graf_usuarios_rol), Arrays.asList(
                        new Segmento(getString(R.string.rol_admin), DatosPruebaAdmin.contarRol("ADMIN"), R.color.colorRolAdmin),
                        new Segmento(getString(R.string.rol_docente), DatosPruebaAdmin.contarRol("DOCENTE"), R.color.colorRolDocente),
                        new Segmento(getString(R.string.rol_estudiante), DatosPruebaAdmin.contarRol("ESTUDIANTE"), R.color.colorRolEstudiante),
                        new Segmento(getString(R.string.rol_pendiente), pendientes, R.color.colorRolPendiente))),
                new Grafica(getString(R.string.graf_tareas_tipo), Arrays.asList(
                        new Segmento(getString(R.string.tipo_tarea), DatosPruebaAdmin.contarTipo("TAREA"), R.color.colorTipoTarea),
                        new Segmento(getString(R.string.tipo_trabajo), DatosPruebaAdmin.contarTipo("TRABAJO"), R.color.colorTipoTrabajo),
                        new Segmento(getString(R.string.tipo_examen), DatosPruebaAdmin.contarTipo("EXAMEN"), R.color.colorTipoExamen),
                        new Segmento(getString(R.string.tipo_proyecto), DatosPruebaAdmin.contarTipo("PROYECTO"), R.color.colorTipoProyecto))),
                new Grafica(getString(R.string.graf_calificaciones), Arrays.asList(
                        new Segmento("0–59", rangos[0], R.color.colorCalifBaja),
                        new Segmento("60–79", rangos[1], R.color.colorCalifMedia),
                        new Segmento("80–89", rangos[2], R.color.colorCalifBuena),
                        new Segmento("90–100", rangos[3], R.color.colorCalifAlta)))));
    }

    private void indicador(ItemIndicadorBinding b, @DrawableRes int icono, int numero, @StringRes int etiqueta,
                           View.OnClickListener alTocar) {
        b.ivIcono.setImageResource(icono);
        b.tvNumero.setText(String.valueOf(numero));
        b.tvEtiqueta.setText(etiqueta);
        b.tarjetaIndicador.setContentDescription(numero + " " + getString(etiqueta));
        b.tarjetaIndicador.setOnClickListener(alTocar);
    }

    // "Luis Miguel Ramírez" → "Luis Miguel": el saludo usa los nombres sin apellidos
    private static String nombreCorto(String nombre) {
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length >= 3) return partes[0] + " " + partes[1];
        return partes[0];
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
