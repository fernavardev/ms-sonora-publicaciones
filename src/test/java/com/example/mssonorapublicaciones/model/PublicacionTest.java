package com.example.mssonorapublicaciones.model;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class PublicacionTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void prepararValidador() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void cerrarValidador() {
        factory.close();
    }

    @Test
    void debeConstruirPublicacion() {
        var categoria = new Categoria("Guitarras", "Instrumentos");
        var publicacion = new Publicacion(
                1L, categoria, "Mi guitarra", "Contenido musical");

        assertNull(publicacion.getId());
        assertEquals(1L, publicacion.getUsuarioId());
        assertSame(categoria, publicacion.getCategoria());
        assertEquals("Mi guitarra", publicacion.getTitulo());
        assertEquals("Contenido musical", publicacion.getContenido());
        assertEquals(Boolean.FALSE, publicacion.getBaneado());
    }

    @Test
    void debeModificarPublicacion() {
        var publicacion = new Publicacion();
        var categoria = new Categoria("Teclados", "Instrumentos");

        assertEquals(Boolean.FALSE, publicacion.getBaneado());

        publicacion.setUsuarioId(2L);
        publicacion.setCategoria(categoria);
        publicacion.setTitulo("Nuevo titulo");
        publicacion.setContenido("Nuevo contenido");
        publicacion.setBaneado(true);

        assertEquals(2L, publicacion.getUsuarioId());
        assertSame(categoria, publicacion.getCategoria());
        assertEquals("Nuevo titulo", publicacion.getTitulo());
        assertEquals("Nuevo contenido", publicacion.getContenido());
        assertEquals(Boolean.TRUE, publicacion.getBaneado());
    }

    @Test
    void debeAceptarPublicacionValida() {
        var publicacion = new Publicacion(
                1L, new Categoria("Guitarras", "Instrumentos"),
                "Titulo", "Contenido");

        assertTrue(validator.validate(publicacion).isEmpty());
    }

    @Test
    void debeRechazarCamposInvalidos() {
        var publicacion = new Publicacion();

        var campos = validator.validate(publicacion).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertEquals(Set.of(
                "usuarioId", "categoria", "titulo", "contenido"
        ), campos);

        publicacion.setTitulo("a".repeat(151));

        assertTrue(validator.validate(publicacion).stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("titulo")));
    }
}