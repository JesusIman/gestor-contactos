package com.gestor.gestor_contactos.config;

import com.gestor.gestor_contactos.service.UsuarioInicialService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UsuarioInicialConfiguration {

    @Bean
    ApplicationRunner crearUsuarioInicial(UsuarioInicialService usuarioInicialService) {
        return args -> usuarioInicialService.crearUsuarioInicialSiEsNecesario();
    }
}
