package com.example.mssonorapublicaciones.service;

import com.example.mssonorapublicaciones.model.Categoria;
import com.example.mssonorapublicaciones.repository.CategoriaRepository;
import com.example.mssonorapublicaciones.exception.RecursoNoEncontradoException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoriaServiceImplTest {

    private CategoriaRepository repository;
    private CategoriaServiceImpl service;

    @BeforeEach
    void preparar() {
        repository = mock(CategoriaRepository.class);
        service = new CategoriaServiceImpl(repository);
    }

    @Test
    void debeListarCategorias() {
        var categorias = List.of(
                new Categoria("Guitarras", "Instrumentos"));

        when(repository.findAll()).thenReturn(categorias);

        assertEquals(categorias, service.listarCategorias());

        verify(repository).findAll();
    }

    @Test
    void debeObtenerCategoriaExistente() {
        var categoria = new Categoria("Guitarras", "Instrumentos");

        when(repository.findById(1L)).thenReturn(Optional.of(categoria));

        assertSame(categoria,
                service.obtenerCategoriaPorId(1L).orElseThrow());
    }

    @Test
    void debeRetornarVacioSiNoExisteCategoria() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertTrue(service.obtenerCategoriaPorId(99L).isEmpty());
    }

    @Test
    void debeCrearCategoria() {
        var categoria = new Categoria("Guitarras", "Instrumentos");

        when(repository.save(categoria)).thenReturn(categoria);

        assertSame(categoria, service.crearCategoria(categoria));

        verify(repository).save(categoria);
    }

    @Test
    void debeActualizarCategoria() {
        var existente = new Categoria("Anterior", "Descripcion anterior");
        var nueva = new Categoria("Teclados", "Sintetizadores");

        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        var resultado = service.actualizarCategoria(1L, nueva);

        assertSame(existente, resultado);
        assertEquals("Teclados", resultado.getNombre());
        assertEquals("Sintetizadores", resultado.getDescripcion());

        verify(repository).save(existente);
    }

    @Test
    void debeRechazarActualizacionDeCategoriaInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        var error = assertThrows(
                RecursoNoEncontradoException.class,
                () -> service.actualizarCategoria(
                        99L, new Categoria("Nueva", "Descripcion")));

        assertEquals("Categor\u00eda no encontrada", error.getMessage());

        verify(repository, never()).save(any(Categoria.class));
    }

    @Test
    void debeEliminarCategoriaExistente() {
        when(repository.existsById(1L)).thenReturn(true);

        service.eliminarCategoria(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void debeRechazarEliminacionDeCategoriaInexistente() {
        when(repository.existsById(99L)).thenReturn(false);

        var error = assertThrows(
                RecursoNoEncontradoException.class,
                () -> service.eliminarCategoria(99L));

        assertEquals("Categor\u00eda no encontrada", error.getMessage());

        verify(repository, never()).deleteById(anyLong());
    }
}