package com.example.mssonorapublicaciones.config;

import com.example.mssonorapublicaciones.model.Categoria;
import com.example.mssonorapublicaciones.repository.CategoriaRepository;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoriaDataLoaderTest {

    @Test
    void debeCargarCincoCategoriasIniciales() throws Exception {
        var repository = mock(CategoriaRepository.class);
        var loader = new CategoriaDataLoader(repository);

        when(repository.count()).thenReturn(0L);

        loader.run();

        var captor = ArgumentCaptor.forClass(Categoria.class);

        verify(repository, times(5)).save(captor.capture());

        var categorias = captor.getAllValues();

        assertEquals(List.of(
                "Guitarras y Bajos",
                "Bater\u00eda y Percusi\u00f3n",
                "Teclados y Sintetizadores",
                "Producci\u00f3n Musical",
                "Teor\u00eda Musical"
        ), categorias.stream().map(Categoria::getNombre).toList());

        assertTrue(categorias.stream()
                .allMatch(c -> c.getDescripcion() != null
                        && !c.getDescripcion().isBlank()));
    }

    @Test
    void noDebeDuplicarCategoriasExistentes() throws Exception {
        var repository = mock(CategoriaRepository.class);
        var loader = new CategoriaDataLoader(repository);

        when(repository.count()).thenReturn(5L);

        loader.run();

        verify(repository).count();
        verify(repository, never()).save(any(Categoria.class));
    }
}