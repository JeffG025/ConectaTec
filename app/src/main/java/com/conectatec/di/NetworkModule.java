package com.conectatec.di;

import com.conectatec.BuildConfig;
import com.conectatec.data.SessionManager;
import com.conectatec.data.network.AuthService;
import com.conectatec.data.network.ApiService;
import com.conectatec.ui.auth.LoginActivity;

import android.content.Context;
import android.content.Intent;

import java.util.concurrent.TimeUnit;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import okhttp3.OkHttpClient;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

@Module
@InstallIn(SingletonComponent.class)
public class NetworkModule {

    @Provides
    @Singleton
    static OkHttpClient provideOkHttpClient(SessionManager sesion, @ApplicationContext Context contexto) {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        // BASIC: nunca registrar cuerpos, llevan contraseñas y tokens
        logging.setLevel(BuildConfig.DEBUG
                ? HttpLoggingInterceptor.Level.BASIC
                : HttpLoggingInterceptor.Level.NONE);
        // Los servicios gratuitos tardan en despertar
        return new OkHttpClient.Builder()
                .addInterceptor(cadena -> {
                    String token = sesion.getJwt();
                    Response r = cadena.proceed(token == null ? cadena.request()
                            : cadena.request().newBuilder().header("Authorization", "Bearer " + token).build());
                    // Token vencido o revocado: se borra la sesión y se pide iniciar sesión de nuevo
                    if (r.code() == 401 && token != null
                            && !cadena.request().url().encodedPath().startsWith("/api/auth/")) {
                        sesion.cerrarSesion();
                        Intent intent = new Intent(contexto, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        contexto.startActivity(intent);
                    }
                    return r;
                })
                .addInterceptor(logging)
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
    }

    @Provides
    @Singleton
    static Retrofit provideRetrofit(OkHttpClient client) {
        return new Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    @Provides
    @Singleton
    static AuthService provideAuthService(Retrofit retrofit) {
        return retrofit.create(AuthService.class);
    }

    @Provides
    @Singleton
    static ApiService provideApiService(Retrofit retrofit) {
        return retrofit.create(ApiService.class);
    }
}
