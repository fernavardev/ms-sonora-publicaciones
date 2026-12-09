package com.example.mssonorapublicaciones.controller;

import com.example.mssonorapublicaciones.model.*;
import com.example.mssonorapublicaciones.service.PublicacionService;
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

class PublicacionControllerTest {

    private static final String BASE = "/api/publicaciones";

    private static final String JSON_VALIDO = """
            {"usuarioId":1,"categoria":{"id":2},"titulo":"Mi guitarra","contenido":"Contenido musical"}
            """;

    private PublicacionService service;
    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        service = mock(PublicacionService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new PublicacionController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Publicacion crearEntidad() {
        var entidad = new Publicacion(1L, new Categoria("Guitarras", "Instrumentos"), "Mi guitarra", "Contenido musical");

        ReflectionTestUtils.setField(entidad, "id", 1L);

        return entidad;
    }

    @Test
    void debeListarRegistros() throws Exception {
        when(service.listarPublicaciones())
                .thenReturn(List.of(crearEntidad()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Mi guitarra"));

        verify(service).listarPublicaciones();
    }

    @Test
    void debeObtenerRegistroExistente() throws Exception {
        when(service.obtenerPublicacionPorId(1L))
                .thenReturn(Optional.of(crearEntidad()));

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Mi guitarra"));

        verify(service).obtenerPublicacionPorId(1L);
    }

    @Test
    void debeRetornar404SiNoExisteRegistro() throws Exception {
        when(service.obtenerPublicacionPorId(99L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get(BASE + "/99"))
                .andExpect(status().isNotFound());

        verify(service).obtenerPublicacionPorId(99L);
    }

    @Test
    void debeCrearRegistro() throws Exception {
        when(service.crearPublicacion(any(Publicacion.class)))
                .thenReturn(crearEntidad());

        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Mi guitarra"));

        verify(service).crearPublicacion(argThat(entidad ->
                "Mi guitarra".equals(entidad.getTitulo())));
    }

    @Test
    void debeRechazarRegistroInvalido() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.titulo").exists());

        verifyNoInteractions(service);
    }

    @Test
    void debeActualizarRegistro() throws Exception {
        when(service.actualizarPublicacion(eq(1L), any(Publicacion.class)))
                .thenReturn(crearEntidad());

        mockMvc.perform(put(BASE + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Mi guitarra"));

        verify(service).actualizarPublicacion(eq(1L), argThat(entidad ->
                "Mi guitarra".equals(entidad.getTitulo())));
    }

    @Test
    void debeEliminarRegistro() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(service).eliminarPublicacion(1L);
    }

    @Test
    void debeRechazarEliminacionDeRegistroInexistente() throws Exception {
        doThrow(new RecursoNoEncontradoException("Publicaci\u00f3n no encontrada"))
                .when(service).eliminarPublicacion(99L);

        mockMvc.perform(delete(BASE + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Publicaci\u00f3n no encontrada"));

        verify(service).eliminarPublicacion(99L);
    }

    @Test
    void debeListarPorEntidadRelacionada() throws Exception {
        when(service.listarPorCategoria(2L))
                .thenReturn(List.of(crearEntidad()));

        mockMvc.perform(get(BASE + "/categoria/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Mi guitarra"));

        verify(service).listarPorCategoria(2L);
    }
}