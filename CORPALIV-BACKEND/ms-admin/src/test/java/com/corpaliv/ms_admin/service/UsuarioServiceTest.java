package com.corpaliv.ms_admin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.corpaliv.ms_admin.model.Usuario;
import com.corpaliv.ms_admin.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void crear_conCorreoNuevo_cifraPasswordYGuardaUsuario() {
        // Arrange
        Usuario usuario = new Usuario();
        usuario.setNombre("María Gómez");
        usuario.setCorreo("maria@corpaliv.cl");
        usuario.setPassword("secreto123");

        when(usuarioRepository.existsByCorreo("maria@corpaliv.cl")).thenReturn(false);
        when(passwordEncoder.encode("secreto123")).thenReturn("$2a$10$cifrado");
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        // Act
        Usuario resultado = usuarioService.crear(usuario);

        // Assert
        assertEquals("$2a$10$cifrado", resultado.getPassword());
        verify(passwordEncoder).encode("secreto123");
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void crear_conCorreoYaRegistrado_lanzaRuntimeException() {
        // Arrange
        Usuario usuario = new Usuario();
        usuario.setCorreo("duplicado@corpaliv.cl");
        when(usuarioRepository.existsByCorreo("duplicado@corpaliv.cl")).thenReturn(true);

        // Act
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> usuarioService.crear(usuario)
        );

        // Assert
        assertEquals("El correo ya está registrado", ex.getMessage());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void listarTodos_retornaListaDeUsuarios() {
        // Arrange
        when(usuarioRepository.findAll()).thenReturn(List.of(new Usuario(), new Usuario()));

        // Act
        List<Usuario> resultado = usuarioService.listarTodos();

        // Assert
        assertEquals(2, resultado.size());
        verify(usuarioRepository).findAll();
    }

    @Test
    void buscarPorId_cuandoExiste_retornaUsuario() {
        // Arrange
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setCorreo("admin@corpaliv.cl");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        // Act
        Usuario resultado = usuarioService.buscarPorId(1L);

        // Assert
        assertEquals(1L, resultado.getId());
    }

    @Test
    void buscarPorId_cuandoNoExiste_lanzaRuntimeException() {
        // Arrange
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> usuarioService.buscarPorId(99L)
        );

        // Assert
        assertEquals("Usuario no encontrado: 99", ex.getMessage());
    }

    @Test
    void buscarPorCorreo_cuandoExiste_retornaUsuario() {
        // Arrange
        Usuario usuario = new Usuario();
        usuario.setCorreo("admin@corpaliv.cl");
        when(usuarioRepository.findByCorreo("admin@corpaliv.cl")).thenReturn(Optional.of(usuario));

        // Act
        Usuario resultado = usuarioService.buscarPorCorreo("admin@corpaliv.cl");

        // Assert
        assertEquals("admin@corpaliv.cl", resultado.getCorreo());
    }

    @Test
    void buscarPorCorreo_cuandoNoExiste_lanzaRuntimeException() {
        // Arrange
        when(usuarioRepository.findByCorreo("nadie@corpaliv.cl")).thenReturn(Optional.empty());

        // Act
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> usuarioService.buscarPorCorreo("nadie@corpaliv.cl")
        );

        // Assert
        assertEquals("Usuario no encontrado: nadie@corpaliv.cl", ex.getMessage());
    }

    @Test
    void actualizar_conNuevoCorreoDisponibleYNuevaPassword_actualizaYCifra() {
        // Arrange
        Usuario existente = new Usuario();
        existente.setId(1L);
        existente.setCorreo("viejo@corpaliv.cl");
        existente.setPassword("$2a$10$anterior");

        Usuario datos = new Usuario();
        datos.setNombre("Nombre Nuevo");
        datos.setCorreo("nuevo@corpaliv.cl");
        datos.setRol("EDITOR");
        datos.setActivo(false);
        datos.setPassword("nuevaClave");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.existsByCorreo("nuevo@corpaliv.cl")).thenReturn(false);
        when(passwordEncoder.encode("nuevaClave")).thenReturn("$2a$10$nueva");
        when(usuarioRepository.save(existente)).thenReturn(existente);

        // Act
        Usuario resultado = usuarioService.actualizar(1L, datos);

        // Assert
        assertEquals("Nombre Nuevo", resultado.getNombre());
        assertEquals("nuevo@corpaliv.cl", resultado.getCorreo());
        assertEquals("EDITOR", resultado.getRol());
        assertFalse(resultado.getActivo());
        assertEquals("$2a$10$nueva", resultado.getPassword());
        verify(passwordEncoder).encode("nuevaClave");
        verify(usuarioRepository).save(existente);
    }

    @Test
    void actualizar_conMismoCorreoYPasswordEnBlanco_conservaPasswordActual() {
        // Arrange
        Usuario existente = new Usuario();
        existente.setId(2L);
        existente.setCorreo("mismo@corpaliv.cl");
        existente.setPassword("$2a$10$actual");

        Usuario datos = new Usuario();
        datos.setNombre("Nombre Editado");
        datos.setCorreo("mismo@corpaliv.cl");
        datos.setRol("ADMIN");
        datos.setActivo(true);
        datos.setPassword("   ");

        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(existente)).thenReturn(existente);

        // Act
        Usuario resultado = usuarioService.actualizar(2L, datos);

        // Assert
        assertEquals("$2a$10$actual", resultado.getPassword());
        assertTrue(resultado.getActivo());
        verify(passwordEncoder, never()).encode(anyString());
        verify(usuarioRepository).save(existente);
    }

    @Test
    void actualizar_conPasswordNula_conservaPasswordActual() {
        // Arrange
        Usuario existente = new Usuario();
        existente.setId(2L);
        existente.setCorreo("mismo@corpaliv.cl");
        existente.setPassword("$2a$10$actual");

        Usuario datos = new Usuario();
        datos.setNombre("Nombre Editado");
        datos.setCorreo("mismo@corpaliv.cl");
        datos.setRol("ADMIN");
        datos.setActivo(true);
        datos.setPassword(null);

        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(existente)).thenReturn(existente);

        // Act
        Usuario resultado = usuarioService.actualizar(2L, datos);

        // Assert
        assertEquals("$2a$10$actual", resultado.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
        verify(usuarioRepository).save(existente);
    }

    @Test
    void actualizar_conCorreoCambiadoPeroYaExistente_lanzaRuntimeException() {
        // Arrange
        Usuario existente = new Usuario();
        existente.setId(3L);
        existente.setCorreo("original@corpaliv.cl");

        Usuario datos = new Usuario();
        datos.setCorreo("ocupado@corpaliv.cl");

        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.existsByCorreo("ocupado@corpaliv.cl")).thenReturn(true);

        // Act
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> usuarioService.actualizar(3L, datos)
        );

        // Assert
        assertEquals("El correo ya está registrado", ex.getMessage());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void eliminar_cuandoExiste_eliminaUsuario() {
        // Arrange
        Usuario existente = new Usuario();
        existente.setId(5L);
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(existente));

        // Act
        usuarioService.eliminar(5L);

        // Assert
        verify(usuarioRepository).delete(existente);
    }

    @Test
    void eliminar_cuandoNoExiste_lanzaRuntimeException() {
        // Arrange
        when(usuarioRepository.findById(5L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RuntimeException.class,
                () -> usuarioService.eliminar(5L)
        );
        verify(usuarioRepository, never()).delete(any());
    }
}
