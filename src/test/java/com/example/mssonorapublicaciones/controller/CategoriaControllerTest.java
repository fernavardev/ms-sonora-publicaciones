package com.example.mssonorapublicaciones.controller;

import com.example.mssonorapublicaciones.model.*;
import com.example.mssonorapublicaciones.service.CategoriaService;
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

class CategoriaControllerTest {

    private static final String BASE = "/api/categorias";

    private static final String JSON_VALIDO = """
            {"nombre":"Guitarras","descripcion":"Instrumentos"}
            """;

    private CategoriaService service;
    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        service = mock(CategoriaService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new CategoriaController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Categoria crearEntidad() {
        var entidad = new Categoria("Guitarras", "Instrumentos");

        ReflectionTestUtils.setField(entidad, "id", 1L);

        return entidad;
    }

    @Test
    void debeListarRegistros() throws Exception {
        when(service.listarCategorias())
                .thenReturn(List.of(crearEntidad()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Guitarras"));

        verify(service).listarCategorias();
    }

    @Test
    void debeObtenerRegistroExistente() throws Exception {
        when(service.obtenerCategoriaPorId(1L))
                .thenReturn(Optional.of(crearEntidad()));

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Guitarras"));

        verify(service).obtenerCategoriaPorId(1L);
    }

    @Test
    void debeRetornar404SiNoExisteRegistro() throws Exception {
        when(service.obtenerCategoriaPorId(99L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get(BASE + "/99"))
                .andExpect(status().isNotFound());

        verify(service).obtenerCategoriaPorId(99L);
    }

    @Test
    void debeCrearRegistro() throws Exception {
        when(service.crearCategoria(any(Categoria.class)))
                .thenReturn(crearEntidad());

        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Guitarras"));

        verify(service).crearCategoria(argThat(entidad ->
                "Guitarras".equals(entidad.getNombre())));
    }

    @Test
    void debeRechazarRegistroInvalido() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.nombre").exists());

        verifyNoInteractions(service);
    }

    @Test
    void debeActualizarRegistro() throws Exception {
        when(service.actualizarCategoria(eq(1L), any(Categoria.class)))
                .thenReturn(crearEntidad());

        mockMvc.perform(put(BASE + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Guitarras"));

        verify(service).actualizarCategoria(eq(1L), argThat(entidad ->
                "Guitarras".equals(entidad.getNombre())));
    }

    @Test
    void debeEliminarRegistro() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(service).eliminarCategoria(1L);
    }

    @Test
    void debeRechazarEliminacionDeRegistroInexistente() throws Exception {
        doThrow(new RecursoNoEncontradoException("Categor\u00eda no encontrada"))
                .when(service).eliminarCategoria(99L);

        mockMvc.perform(delete(BASE + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Categor\u00eda no encontrada"));

        verify(service).eliminarCategoria(99L);
    }


}