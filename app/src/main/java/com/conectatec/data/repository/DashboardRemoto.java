package com.conectatec.data.repository;

import com.conectatec.data.network.ApiService;
import com.conectatec.data.model.DashboardResumen;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class DashboardRemoto implements DashboardRepository {

    private final ApiService api;

    @Inject
    public DashboardRemoto(ApiService api) {
        this.api = api;
    }

    @Override
    public DashboardResumen getResumen() throws Exception {
        return Respuesta.de(api.resumenDocente());
    }
}
