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

class ComentarioTest {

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

    private Publicacion crearPublicacion() {
        return new Publicacion(
                1L, new Categoria("Guitarras", "Instrumentos"),
                "Titulo", "Contenido");
    }

    @Test
    void debeConstruirComentario() {
        var publicacion = crearPublicacion();
        var comentario = new Comentario(
                publicacion, "musico", "Excelente publicacion");

        assertNull(comentario.getId());
        assertSame(publicacion, comentario.getPublicacion());
        assertEquals("musico", comentario.getNicknameAutor());
        assertEquals("Excelente publicacion", comentario.getContenido());
        assertEquals(Boolean.FALSE, comentario.getBaneado());
    }

    @Test
    void debeModificarComentario() {
        var comentario = new Comentario();
        var publicacion = crearPublicacion();

        assertEquals(Boolean.FALSE, comentario.getBaneado());

        comentario.setPublicacion(publicacion);
        comentario.setNicknameAutor("guitarrista");
        comentario.setContenido("Comentario actualizado");
        comentario.setBaneado(true);

        assertSame(publicacion, comentario.getPublicacion());
        assertEquals("guitarrista", comentario.getNicknameAutor());
        assertEquals("Comentario actualizado", comentario.getContenido());
        assertEquals(Boolean.TRUE, comentario.getBaneado());
    }

    @Test
    void debeAceptarComentarioValido() {
        var comentario = new Comentario(
                crearPublicacion(), "musico", "Buen contenido");

        assertTrue(validator.validate(comentario).isEmpty());
    }

    @Test
    void debeRechazarCamposInvalidos() {
        var comentario = new Comentario(null, "", "");

        var campos = validator.validate(comentario).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertEquals(Set.of(
                "publicacion", "nicknameAutor", "contenido"
        ), campos);
    }
}