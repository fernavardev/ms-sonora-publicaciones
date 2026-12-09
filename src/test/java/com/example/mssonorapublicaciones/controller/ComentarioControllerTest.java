package com.example.mssonorapublicaciones.controller;

import com.example.mssonorapublicaciones.model.*;
import com.example.mssonorapublicaciones.service.ComentarioService;
import com.example.mssonorapublicaciones.exception.GlobalExceptionHandler;
import com.example.mssonorapublicaciones.exception.RecursoNoEncontradoException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ComentarioControllerTest {

    private static final String BASE = "/api/comentarios";

    private static final String JSON_VALIDO = """
            {"publicacion":{"id":2},"nicknameAutor":"musico","contenido":"Buen contenido"}
            """;

    private ComentarioService service;
    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        service = mock(ComentarioService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new ComentarioController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Comentario crearEntidad() {
        var entidad = new Comentario(new Publicacion(1L, new Categoria("Guitarras", "Instrumentos"), "Mi guitarra", "Contenido musical"), "musico", "Buen contenido");

        ReflectionTestUtils.setField(entidad, "id", 1L);

        return entidad;
    }

    @Test
    void debeListarRegistros() throws Exception {
        when(service.listarComentarios())
                .thenReturn(List.of(crearEntidad()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].contenido").value("Buen contenido"));

        verify(service).listarComentarios();
    }

    @Test
    void debeObtenerRegistroExistente() throws Exception {
        when(service.obtenerComentarioPorId(1L))
                .thenReturn(Optional.of(crearEntidad()));

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.contenido").value("Buen contenido"));

        verify(service).obtenerComentarioPorId(1L);
    }

    @Test
    void debeRetornar404SiNoExisteRegistro() throws Exception {
        when(service.obtenerComentarioPorId(99L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get(BASE + "/99"))
                .andExpect(status().isNotFound());

        verify(service).obtenerComentarioPorId(99L);
    }

    @Test
    void debeCrearRegistro() throws Exception {
        when(service.crearComentario(any(Comentario.class)))
                .thenReturn(crearEntidad());

        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.contenido").value("Buen contenido"));

        verify(service).crearComentario(argThat(entidad ->
                "Buen contenido".equals(entidad.getContenido())));
    }

    @Test
    void debeRechazarRegistroInvalido() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.contenido").exists());

        verifyNoInteractions(service);
    }

    @Test
    void debeActualizarRegistro() throws Exception {
        when(service.actualizarComentario(eq(1L), any(Comentario.class)))
                .thenReturn(crearEntidad());

        mockMvc.perform(put(BASE + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.contenido").value("Buen contenido"));

        verify(service).actualizarComentario(eq(1L), argThat(entidad ->
                "Buen contenido".equals(entidad.getContenido())));
    }

    @Test
    void debeEliminarRegistro() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(service).eliminarComentario(1L);
    }

    @Test
    void debeRechazarEliminacionDeRegistroInexistente() throws Exception {
        doThrow(new RecursoNoEncontradoException("Comentario no encontrado"))
                .when(service).eliminarComentario(99L);

        mockMvc.perform(delete(BASE + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Comentario no encontrado"));

        verify(service).eliminarComentario(99L);
    }

    @Test
    void debeListarPorEntidadRelacionada() throws Exception {
        when(service.listarPorPublicacion(2L))
                .thenReturn(List.of(crearEntidad()));

        mockMvc.perform(get(BASE + "/publicacion/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].contenido").value("Buen contenido"));

        verify(service).listarPorPublicacion(2L);
    }
}