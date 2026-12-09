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

class CategoriaTest {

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
    void debeConstruirCategoria() {
        var categoria = new Categoria("Guitarras", "Instrumentos");

        assertNull(categoria.getId());
        assertEquals("Guitarras", categoria.getNombre());
        assertEquals("Instrumentos", categoria.getDescripcion());
    }

    @Test
    void debeModificarCategoria() {
        var categoria = new Categoria();

        categoria.setNombre("Teclados");
        categoria.setDescripcion("Sintetizadores");

        assertEquals("Teclados", categoria.getNombre());
        assertEquals("Sintetizadores", categoria.getDescripcion());
    }

    @Test
    void debeAceptarCategoriaValida() {
        assertTrue(validator.validate(
                new Categoria("Guitarras", "Instrumentos")).isEmpty());

        assertTrue(validator.validate(
                new Categoria("Guitarras", null)).isEmpty());
    }

    @Test
    void debeRechazarCamposInvalidos() {
        var categoria = new Categoria("", "a".repeat(256));

        var campos = validator.validate(categoria).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertEquals(Set.of("nombre", "descripcion"), campos);

        categoria.setNombre("a".repeat(101));

        assertTrue(validator.validate(categoria).stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("nombre")));
    }
}