package com.conectatec.data.network;

import com.conectatec.data.model.Adjunto;
import com.conectatec.data.model.AlumnoPerfil;
import com.conectatec.data.model.AvisoGrupo;
import com.conectatec.data.model.Mensaje;
import com.conectatec.data.model.Sala;
import com.conectatec.data.model.Bloque;
import com.conectatec.data.model.DashboardResumen;
import com.conectatec.data.model.Entrega;
import com.conectatec.data.model.EntregaPendiente;
import com.conectatec.data.model.Grupo;
import com.conectatec.data.model.GrupoEstudiante;
import com.conectatec.data.model.Miembro;
import com.conectatec.data.model.ResumenEstudiante;
import com.conectatec.data.model.Tarea;
import com.conectatec.data.model.TareaEstudiante;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;
import retrofit2.http.Streaming;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.http.Path;

/** API de ConectaTec (carpeta backend/). Los JSON usan los nombres de campo de los modelos. */
public interface ApiService {

    class Sesion {
        public String token;
        public String rol;
        public String nombre;
        public String correo;
    }

    @POST("api/auth/login") Call<Sesion> login(@Body Map<String, String> body);
    @POST("api/auth/registro") Call<Sesion> registro(@Body Map<String, String> body);
    @POST("api/auth/logout") Call<Void> logout(@retrofit2.http.Header("Authorization") String bearer);

    @GET("api/docente/resumen") Call<DashboardResumen> resumenDocente();
    @GET("api/docente/grupos") Call<List<Grupo>> grupos();
    @GET("api/docente/grupos/{id}") Call<Grupo> grupo(@Path("id") int id);
    @POST("api/docente/grupos") Call<Grupo> crearGrupo(@Body Map<String, String> body);
    @GET("api/docente/grupos/{id}/miembros") Call<List<Miembro>> miembros(@Path("id") int id);
    @GET("api/docente/alumnos/{id}") Call<AlumnoPerfil> alumno(@Path("id") int id);
    @GET("api/docente/grupos/{id}/bloques") Call<List<Bloque>> bloques(@Path("id") int grupoId);
    @POST("api/docente/grupos/{id}/bloques") Call<Bloque> crearBloque(@Path("id") int grupoId, @Body Map<String, String> body);
    @GET("api/docente/grupos/{g}/bloques/{b}/tareas")
    Call<List<Tarea>> tareas(@Path("g") int grupoId, @Path("b") int bloqueId);
    @POST("api/docente/grupos/{g}/bloques/{b}/tareas")
    Call<Tarea> publicar(@Path("g") int grupoId, @Path("b") int bloqueId, @Body Map<String, Object> body);
    @GET("api/docente/tareas/{id}") Call<Tarea> tarea(@Path("id") int id);
    @GET("api/docente/tareas/{id}/entregas") Call<List<Entrega>> entregas(@Path("id") int tareaId);
    @PUT("api/docente/tareas/{t}/entregas/{a}")
    Call<Void> calificar(@Path("t") int tareaId, @Path("a") int alumnoId, @Body Map<String, Object> body);
    @GET("api/docente/por-calificar") Call<List<EntregaPendiente>> porCalificar();

    @GET("api/estudiante/resumen") Call<ResumenEstudiante> resumenAlumno();
    @GET("api/estudiante/grupos") Call<List<GrupoEstudiante>> misGrupos();
    @GET("api/estudiante/grupos/{id}") Call<GrupoEstudiante> miGrupo(@Path("id") int id);
    @POST("api/estudiante/grupos") Call<GrupoEstudiante> unirse(@Body Map<String, String> body);
    @GET("api/estudiante/tareas") Call<List<TareaEstudiante>> misTareas();
    @GET("api/estudiante/grupos/{id}/tareas") Call<List<TareaEstudiante>> misTareasDeGrupo(@Path("id") int grupoId);
    @GET("api/estudiante/tareas/{id}") Call<TareaEstudiante> miTarea(@Path("id") int id);
    @PUT("api/estudiante/tareas/{id}/entrega") Call<Void> entregar(@Path("id") int tareaId, @Body Map<String, Object> body);

    @GET("api/novedades") Call<com.conectatec.data.model.Novedades> novedades(@Query("desde") long desde);

    @GET("api/chat/salas") Call<List<Sala>> salas();
    @POST("api/chat/privado") Call<Sala> abrirPrivado(@Body Map<String, Object> body);
    @GET("api/chat/salas/{id}/mensajes")
    Call<List<Mensaje>> mensajes(@Path("id") int salaId, @Query("despues") int despues);
    @POST("api/chat/salas/{id}/mensajes") Call<Mensaje> enviarMensaje(@Path("id") int salaId, @Body Map<String, Object> body);
    @GET("api/chat/no-leidos") Call<Map<String, Integer>> noLeidos();

    @POST("api/docente/grupos/{id}/avisos") Call<AvisoGrupo> publicarAviso(@Path("id") int grupoId, @Body Map<String, String> body);
    @GET("api/estudiante/grupos/{id}/avisos") Call<List<AvisoGrupo>> avisos(@Path("id") int grupoId);

    @POST("api/archivos") Call<Adjunto> subirArchivo(@Query("nombre") String nombre, @Body RequestBody bytes);
    @Streaming @GET("api/archivos/{id}") Call<ResponseBody> bajarArchivo(@Path("id") int id);

    @GET("api/archivos/foto-perfil") Call<com.conectatec.data.model.FotoPerfil> miFoto();
    @PUT("api/archivos/foto-perfil") Call<com.conectatec.data.model.FotoPerfil> cambiarMiFoto(@Body Map<String, Object> body);
    @DELETE("api/archivos/foto-perfil") Call<Void> quitarMiFoto();
    @GET("api/admin/resumen") Call<com.conectatec.ui.admin.AdminDatos.Resumen> resumenAdmin();
    @PATCH("api/usuarios/{id}") Call<Void> cambiarUsuario(@Path("id") int id, @Body Map<String, Object> body);
    @DELETE("api/admin/usuarios/{id}") Call<Void> eliminarUsuario(@Path("id") int id);
    @PATCH("api/admin/grupos/{id}") Call<Void> cambiarGrupo(@Path("id") int id, @Body Map<String, Object> body);
    @DELETE("api/admin/grupos/{id}") Call<Void> eliminarGrupo(@Path("id") int id);
}
