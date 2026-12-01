package dev.matheus.cadastroBolsistas.model;

/* papel do usuario no sistema; vira a authority ROLE_<nome> do Spring Security. */
public enum TipoUsuario {
    ADMIN,
    PROFESSOR,
    BOLSISTA
}
