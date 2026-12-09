package com.example.mssonorapublicaciones.service;

import com.example.mssonorapublicaciones.model.Categoria;
import com.example.mssonorapublicaciones.model.Publicacion;
import com.example.mssonorapublicaciones.repository.CategoriaRepository;
import com.example.mssonorapublicaciones.repository.PublicacionRepository;
import com.example.mssonorapublicaciones.exception.RecursoNoEncontradoException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PublicacionServiceImplTest {

    private PublicacionRepository repository;
    private CategoriaRepository categoriaRepository;
    private PublicacionServiceImpl service;

    @BeforeEach
    void preparar() {
        repository = mock(PublicacionRepository.class);
        categoriaRepository = mock(CategoriaRepository.class);

        service = new PublicacionServiceImpl(
                repository, categoriaRepository);
    }

    private Categoria crearCategoria(Long id) {
        var categoria = new Categoria("Guitarras", "Instrumentos");

        ReflectionTestUtils.setField(categoria, "id", id);

        return categoria;
    }

    private Publicacion crearPublicacion() {
        return new Publicacion(
                1L, crearCategoria(2L), "Titulo", "Contenido");
    }

    @Test
    void debeListarPublicaciones() {
        var publicaciones = List.of(crearPublicacion());

        when(repository.findAll()).thenReturn(publicaciones);

        assertEquals(publicaciones, service.listarPublicaciones());

        verify(repository).findAll();
    }

    @Test
    void debeObtenerPublicacionExistente() {
        var publicacion = crearPublicacion();

        when(repository.findById(1L)).thenReturn(Optional.of(publicacion));

        assertSame(publicacion,
                service.obtenerPublicacionPorId(1L).orElseThrow());
    }

    @Test
    void debeRetornarVacioSiNoExistePublicacion() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertTrue(service.obtenerPublicacionPorId(99L).isEmpty());
    }

    @Test
    void debeListarPublicacionesPorCategoria() {
        var publicaciones = List.of(crearPublicacion());

        when(repository.findByCategoriaId(2L)).thenReturn(publicaciones);

        assertEquals(publicaciones, service.listarPorCategoria(2L));

        verify(repository).findByCategoriaId(2L);
    }

    @Test
    void debeCrearPublicacionConCategoriaExistente() {
        var publicacion = crearPublicacion();
        var categoriaPersistida = crearCategoria(2L);

        when(categoriaRepository.findById(2L))
                .thenReturn(Optional.of(categoriaPersistida));

        when(repository.save(publicacion)).thenReturn(publicacion);

        var resultado = service.crearPublicacion(publicacion);

        assertSame(publicacion, resultado);
        assertSame(categoriaPersistida, resultado.getCategoria());

        verify(repository).save(publicacion);
    }

    @Test
    void debeRechazarCreacionConCategoriaInexistente() {
        var publicacion = crearPublicacion();

        when(categoriaRepository.findById(2L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                RecursoNoEncontradoException.class,
                () -> service.crearPublicacion(publicacion));

        assertEquals("Categor\u00eda no encontrada", error.getMessage());

        verify(repository, never()).save(any(Publicacion.class));
    }

    @Test
    void debeActualizarPublicacion() {
        var existente = crearPublicacion();

        var nueva = new Publicacion(
                3L, crearCategoria(4L),
                "Titulo actualizado", "Contenido actualizado");

        nueva.setBaneado(true);

        var categoriaPersistida = crearCategoria(4L);

        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        when(categoriaRepository.findById(4L))
                .thenReturn(Optional.of(categoriaPersistida));

        when(repository.save(existente)).thenReturn(existente);

        var resultado = service.actualizarPublicacion(1L, nueva);

        assertSame(existente, resultado);
        assertEquals(3L, resultado.getUsuarioId());
        assertSame(categoriaPersistida, resultado.getCategoria());
        assertEquals("Titulo actualizado", resultado.getTitulo());
        assertEquals("Contenido actualizado", resultado.getContenido());
        assertEquals(Boolean.TRUE, resultado.getBaneado());

        verify(repository).save(existente);
    }

    @Test
    void debeRechazarActualizacionDePublicacionInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        var error = assertThrows(
                RecursoNoEncontradoException.class,
                () -> service.actualizarPublicacion(
                        99L, crearPublicacion()));

        assertEquals("Publicaci\u00f3n no encontrada", error.getMessage());

        verifyNoInteractions(categoriaRepository);
        verify(repository, never()).save(any(Publicacion.class));
    }

    @Test
    void debeRechazarActualizacionConCategoriaInexistente() {
        var existente = crearPublicacion();

        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        when(categoriaRepository.findById(2L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                RecursoNoEncontradoException.class,
                () -> service.actualizarPublicacion(
                        1L, crearPublicacion()));

        assertEquals("Categor\u00eda no encontrada", error.getMessage());

        verify(repository, never()).save(any(Publicacion.class));
    }

    @Test
    void debeEliminarPublicacionExistente() {
        when(repository.existsById(1L)).thenReturn(true);

        service.eliminarPublicacion(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void debeRechazarEliminacionDePublicacionInexistente() {
        when(repository.existsById(99L)).thenReturn(false);

        var error = assertThrows(
                RecursoNoEncontradoException.class,
                () -> service.eliminarPublicacion(99L));

        assertEquals("Publicaci\u00f3n no encontrada", error.getMessage());

        verify(repository, never()).deleteById(anyLong());
    }
}