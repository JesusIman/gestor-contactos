# AGENTS.md — Gestor de contactos

Este archivo guía a los agentes de IA que trabajan en este repositorio. El autor es Jesús, que revisa, entiende y es responsable de cada línea. Si algo no está claro, pregunta antes de escribir código.

## Contexto

Sistema web sencillo para que una pequeña empresa gestione sus contactos (clientes y proveedores). Es un ejercicio de selección: se valora el criterio, la seguridad y que todo se pueda explicar, no la cantidad de funciones.

## Stack (decidido)

- Java 21, Spring Boot, Maven (con wrapper)
- Pantallas en el mismo proyecto con Thymeleaf (monolito)
- Spring Data JPA y PostgreSQL
- Spring Security (login con formulario, BCrypt, remember-me persistente)
- Bean Validation para validar en el servidor
- Pruebas con JUnit

## Estructura en capas

`controller` → `service` → `repository`, más `model` (entidades), `dto` y `config`. La lógica de negocio va en `service`, nunca en el controlador ni en la vista.

## Reglas de negocio (borrador; Jesús las confirma y son las que se documentan en el README)

- Nombres y apellidos obligatorios (sin espacios sobrantes, máximo 100 caracteres).
- DNI de 8 dígitos, único entre contactos. La unicidad se valida en el servicio y se garantiza con una restricción única en la base de datos.
- Teléfonos: celular peruano de 9 dígitos que empieza con 9, con prefijo +51 opcional; se guarda normalizado. Máximo 2 por contacto, sin repetir dentro del mismo contacto.
- Correos: formato válido, guardados en minúsculas. Máximo 5 por contacto, sin repetir dentro del mismo contacto.
- Un contacto debe tener al menos un teléfono o un correo.
- Foto: solo JPG o PNG, máximo 2 MB.

## Seguridad (obligatorio)

- Contraseñas con BCrypt. Nunca en texto plano ni en logs.
- Todas las rutas requieren sesión, salvo el login y los recursos estáticos. No hay registro público.
- CSRF activado.
- Sesión persistente con remember-me por token guardado en la base de datos; se mantiene hasta que la persona cierra sesión.
- Fotos: validar el tipo real del archivo (no solo la extensión), guardarlas fuera de las carpetas públicas con nombre aleatorio y servirlas solo a usuarios con sesión.
- Claves y datos de conexión solo en variables de entorno. Nunca en el repositorio. Mantener `.env.example` con valores de ejemplo y `.env` en `.gitignore`.
- Sin datos personales reales en el repositorio, ni en pruebas ni en ejemplos.

## Cómo trabajar

1. Antes de cambiar código, explica en pocas líneas qué vas a hacer y por qué.
2. Haz cambios pequeños, de una sola cosa a la vez, para que cada uno se pueda revisar y guardar en un commit.
3. No modifiques archivos que no tengan relación con la tarea.
4. Aplica las validaciones en el servidor, aunque también existan en la pantalla.
5. Al terminar, indica qué cambió y cómo comprobarlo (comando, prueba o pasos en el navegador).
6. Escribe pruebas para las reglas de negocio importantes.
7. Si propones algo distinto a lo decidido en este archivo, dilo explícitamente y espera confirmación.

## Git

- Commits pequeños, con mensajes en español que digan qué cambió (por ejemplo: `agrega validación de DNI único al crear contacto`).
- No reescribas el historial: nada de `git push --force`, `git rebase` sobre commits ya subidos ni `git commit --amend` después de subir.
- No incluyas en ningún commit: `.env`, carpetas de fotos subidas, `target/`.
