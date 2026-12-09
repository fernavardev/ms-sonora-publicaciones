package com.example.mssonorapublicaciones.service;

import com.example.mssonorapublicaciones.model.Categoria;
import com.example.mssonorapublicaciones.model.Comentario;
import com.example.mssonorapublicaciones.model.Publicacion;
import com.example.mssonorapublicaciones.repository.ComentarioRepository;
import com.example.mssonorapublicaciones.repository.PublicacionRepository;
import com.example.mssonorapublicaciones.exception.RecursoNoEncontradoException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComentarioServiceImplTest {

    private ComentarioRepository repository;
    private PublicacionRepository publicacionRepository;
    private ComentarioServiceImpl service;

    @BeforeEach
    void preparar() {
        repository = mock(ComentarioRepository.class);
        publicacionRepository = mock(PublicacionRepository.class);

        service = new ComentarioServiceImpl(
                repository, publicacionRepository);
    }

    private Publicacion crearPublicacion(Long id) {
        var publicacion = new Publicacion(
                1L, new Categoria("Guitarras", "Instrumentos"),
                "Titulo", "Contenido");

        ReflectionTestUtils.setField(publicacion, "id", id);

        return publicacion;
    }

    private Comentario crearComentario() {
        return new Comentario(
                crearPublicacion(2L), "musico", "Buen contenido");
    }

    @Test
    void debeListarComentarios() {
        var comentarios = List.of(crearComentario());

        when(repository.findAll()).thenReturn(comentarios);

        assertEquals(comentarios, service.listarComentarios());

        verify(repository).findAll();
    }

    @Test
    void debeObtenerComentarioExistente() {
        var comentario = crearComentario();

        when(repository.findById(1L)).thenReturn(Optional.of(comentario));

        assertSame(comentario,
                service.obtenerComentarioPorId(1L).orElseThrow());
    }

    @Test
    void debeRetornarVacioSiNoExisteComentario() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertTrue(service.obtenerComentarioPorId(99L).isEmpty());
    }

    @Test
    void debeListarComentariosPorPublicacion() {
        var comentarios = List.of(crearComentario());

        when(repository.findByPublicacionId(2L)).thenReturn(comentarios);

        assertEquals(comentarios, service.listarPorPublicacion(2L));

        verify(repository).findByPublicacionId(2L);
    }

    @Test
    void debeCrearComentarioConPublicacionExistente() {
        var comentario = crearComentario();
        var publicacionPersistida = crearPublicacion(2L);

        when(publicacionRepository.findById(2L))
                .thenReturn(Optional.of(publicacionPersistida));

        when(repository.save(comentario)).thenReturn(comentario);

        var resultado = service.crearComentario(comentario);

        assertSame(comentario, resultado);
        assertSame(publicacionPersistida, resultado.getPublicacion());

        verify(repository).save(comentario);
    }

    @Test
    void debeRechazarCreacionConPublicacionInexistente() {
        var comentario = crearComentario();

        when(publicacionRepository.findById(2L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                RecursoNoEncontradoException.class,
                () -> service.crearComentario(comentario));

        assertEquals("Publicaci\u00f3n no encontrada", error.getMessage());

        verify(repository, never()).save(any(Comentario.class));
    }

    @Test
    void debeActualizarComentario() {
        var existente = crearComentario();

        var nuevo = new Comentario(
                crearPublicacion(4L),
                "guitarrista", "Comentario actualizado");

        nuevo.setBaneado(true);

        var publicacionPersistida = crearPublicacion(4L);

        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        when(publicacionRepository.findById(4L))
                .thenReturn(Optional.of(publicacionPersistida));

        when(repository.save(existente)).thenReturn(existente);

        var resultado = service.actualizarComentario(1L, nuevo);

        assertSame(existente, resultado);
        assertSame(publicacionPersistida, resultado.getPublicacion());
        assertEquals("guitarrista", resultado.getNicknameAutor());
        assertEquals("Comentario actualizado", resultado.getContenido());
        assertEquals(Boolean.TRUE, resultado.getBaneado());

        verify(repository).save(existente);
    }

    @Test
    void debeRechazarActualizacionDeComentarioInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        var error = assertThrows(
                RecursoNoEncontradoException.class,
                () -> service.actualizarComentario(
                        99L, crearComentario()));

        assertEquals("Comentario no encontrado", error.getMessage());

        verifyNoInteractions(publicacionRepository);
        verify(repository, never()).save(any(Comentario.class));
    }

    @Test
    void debeRechazarActualizacionConPublicacionInexistente() {
        var existente = crearComentario();

        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        when(publicacionRepository.findById(2L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                RecursoNoEncontradoException.class,
                () -> service.actualizarComentario(
                        1L, crearComentario()));

        assertEquals("Publicaci\u00f3n no encontrada", error.getMessage());

        verify(repository, never()).save(any(Comentario.class));
    }

    @Test
    void debeEliminarComentarioExistente() {
        when(repository.existsById(1L)).thenReturn(true);

        service.eliminarComentario(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void debeRechazarEliminacionDeComentarioInexistente() {
        when(repository.existsById(99L)).thenReturn(false);

        var error = assertThrows(
                RecursoNoEncontradoException.class,
                () -> service.eliminarComentario(99L));

        assertEquals("Comentario no encontrado", error.getMessage());

        verify(repository, never()).deleteById(anyLong());
    }
}