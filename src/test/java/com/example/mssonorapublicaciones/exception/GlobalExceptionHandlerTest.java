package com.example.mssonorapublicaciones.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    private Map<String, Object> verificarRespuesta(
            ResponseEntity<Map<String, Object>> respuesta,
            int estado) {

        assertEquals(estado, respuesta.getStatusCode().value());

        Map<String, Object> cuerpo = respuesta.getBody();

        assertNotNull(cuerpo);
        assertEquals(estado, cuerpo.get("status"));
        assertInstanceOf(LocalDateTime.class, cuerpo.get("timestamp"));

        return cuerpo;
    }

    @Test
    void debeGestionarRecursoNoEncontrado() {
        var respuesta = handler.manejarRecursoNoEncontrado(
                new RecursoNoEncontradoException("Recurso no encontrado"));

        assertEquals("Recurso no encontrado",
                verificarRespuesta(respuesta, 404).get("message"));
    }

    @Test
    void debeGestionarRuntimeException() {
        var respuesta = handler.manejarRuntimeException(
                new RuntimeException("Solicitud incorrecta"));

        assertEquals("Solicitud incorrecta",
                verificarRespuesta(respuesta, 400).get("message"));
    }

    @Test
    void debeGestionarErroresDeValidacion() {
        var excepcion = mock(MethodArgumentNotValidException.class);
        var bindingResult = mock(BindingResult.class);

        when(excepcion.getBindingResult()).thenReturn(bindingResult);

        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("publicacion", "titulo", "Titulo obligatorio"),
                new FieldError("publicacion", "contenido", "Contenido obligatorio")
        ));

        var respuesta = handler.manejarValidaciones(excepcion);

        assertEquals(Map.of(
                "titulo", "Titulo obligatorio",
                "contenido", "Contenido obligatorio"
        ), verificarRespuesta(respuesta, 400).get("errors"));
    }

    @Test
    void debeGestionarErrorInterno() {
        var respuesta = handler.manejarException(
                new Exception("Error de prueba"));

        var cuerpo = verificarRespuesta(respuesta, 500);

        assertEquals("Error interno del servidor", cuerpo.get("message"));
        assertEquals("Error de prueba", cuerpo.get("details"));
    }
}