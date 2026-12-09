package com.conectatec.di;

import com.conectatec.data.repository.AuthRepository;
import com.conectatec.data.repository.AuthRepositoryImpl;
import com.conectatec.data.repository.ChatRepository;
import com.conectatec.data.repository.ChatRemoto;
import com.conectatec.data.repository.DashboardRepository;
import com.conectatec.data.repository.DashboardRemoto;
import com.conectatec.data.repository.EstudianteRepository;
import com.conectatec.data.repository.EstudianteRemoto;
import com.conectatec.data.repository.GruposRepository;
import com.conectatec.data.repository.GruposRemoto;
import com.conectatec.data.repository.TareasRepository;
import com.conectatec.data.repository.TareasRemoto;

import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

import javax.inject.Singleton;

@Module
@InstallIn(SingletonComponent.class)
public abstract class RepositoryModule {

    @Binds @Singleton
    abstract GruposRepository bindGruposRepository(GruposRemoto impl);

    @Binds @Singleton
    abstract TareasRepository bindTareasRepository(TareasRemoto impl);

    @Binds @Singleton
    abstract ChatRepository bindChatRepository(ChatRemoto impl);

    @Binds @Singleton
    abstract DashboardRepository bindDashboardRepository(DashboardRemoto impl);

    @Binds @Singleton
    abstract AuthRepository bindAuthRepository(AuthRepositoryImpl impl);

    @Binds @Singleton
    abstract EstudianteRepository bindEstudianteRepository(EstudianteRemoto impl);
}
