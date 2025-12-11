package com.demo.library;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;

@Startup
@Singleton
public class StartupBean {

    @Inject
    private LibraryService service;

    @PostConstruct
    public void initialize() {
        service.createConn();
        service.dbinit();
    }

}
