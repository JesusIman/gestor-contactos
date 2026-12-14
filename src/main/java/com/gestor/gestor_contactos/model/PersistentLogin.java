package com.gestor.gestor_contactos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "persistent_logins")
public class PersistentLogin {

    @Id
    @Column(name = "series", nullable = false, length = 64)
    private String series;

    @Column(name = "username", nullable = false, length = 100)
    private String username;

    @Column(name = "token", nullable = false, length = 100)
    private String token;

    @Column(name = "last_used", nullable = false)
    private LocalDateTime lastUsed;

    protected PersistentLogin() {
    }
}
