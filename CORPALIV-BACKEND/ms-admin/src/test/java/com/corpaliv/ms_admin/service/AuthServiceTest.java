package com.corpaliv.ms_admin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.corpaliv.ms_admin.dto.LoginRequest;
import com.corpaliv.ms_admin.dto.LoginResponse;
import com.corpaliv.ms_admin.model.Usuario;
import com.corpaliv.ms_admin.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void login_conCredencialesValidas_retornaTokenYDatosUsuario() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setCorreo("admin@corpaliv.cl");
        request.setPassword("clave123");

        Usuario usuario = new Usuario();
        usuario.setCorreo("admin@corpaliv.cl");
        usuario.setPassword("$2a$10$hash");
        usuario.setRol("ADMIN");
        usuario.setActivo(true);

        when(usuarioRepository.findByCorreo("admin@corpaliv.cl")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("clave123", "$2a$10$hash")).thenReturn(true);
        when(jwtService.generarToken("admin@corpaliv.cl")).thenReturn("jwt-token-valido");

        // Act
        LoginResponse response = authService.login(request);

        // Assert
        assertEquals("jwt-token-valido", response.getToken());
        assertEquals("Bearer", response.getTipo());
        assertEquals("admin@corpaliv.cl", response.getCorreo());
        assertEquals("ADMIN", response.getRol());
        verify(jwtService).generarToken("admin@corpaliv.cl");
    }

    @Test
    void login_cuandoUsuarioNoExiste_lanzaRuntimeException() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setCorreo("inexistente@corpaliv.cl");
        request.setPassword("clave123");
        when(usuarioRepository.findByCorreo("inexistente@corpaliv.cl")).thenReturn(Optional.empty());

        // Act
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> authService.login(request)
        );

        // Assert
        assertEquals("Credenciales incorrectas", ex.getMessage());
        verify(jwtService, never()).generarToken(anyString());
    }

    @Test
    void login_cuandoCuentaEstaDesactivada_lanzaRuntimeException() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setCorreo("inactivo@corpaliv.cl");
        request.setPassword("clave123");

        Usuario usuario = new Usuario();
        usuario.setCorreo("inactivo@corpaliv.cl");
        usuario.setPassword("$2a$10$hash");
        usuario.setActivo(false);

        when(usuarioRepository.findByCorreo("inactivo@corpaliv.cl")).thenReturn(Optional.of(usuario));

        // Act
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> authService.login(request)
        );

        // Assert
        assertEquals("La cuenta está desactivada", ex.getMessage());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).generarToken(anyString());
    }

    @Test
    void login_conPasswordIncorrecta_lanzaRuntimeException() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setCorreo("admin@corpaliv.cl");
        request.setPassword("claveMala");

        Usuario usuario = new Usuario();
        usuario.setCorreo("admin@corpaliv.cl");
        usuario.setPassword("$2a$10$hash");
        usuario.setActivo(true);

        when(usuarioRepository.findByCorreo("admin@corpaliv.cl")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("claveMala", "$2a$10$hash")).thenReturn(false);

        // Act
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> authService.login(request)
        );

        // Assert
        assertEquals("Credenciales incorrectas", ex.getMessage());
        verify(jwtService, never()).generarToken(anyString());
    }
}
