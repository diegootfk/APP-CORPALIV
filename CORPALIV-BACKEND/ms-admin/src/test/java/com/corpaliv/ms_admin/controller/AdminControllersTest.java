package com.corpaliv.ms_admin.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.corpaliv.ms_admin.dto.LoginRequest;
import com.corpaliv.ms_admin.dto.LoginResponse;
import com.corpaliv.ms_admin.model.Usuario;
import com.corpaliv.ms_admin.service.AuthService;
import com.corpaliv.ms_admin.service.UsuarioService;

@ExtendWith(MockitoExtension.class)
class AdminControllersTest {

    @Mock
    private AuthService authService;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private AuthController authController;

    @InjectMocks
    private UsuarioController usuarioController;

    @Test
    void authController_login_retornaOkConLoginResponse() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setCorreo("admin@corpaliv.cl");
        request.setPassword("123456");
        LoginResponse expected = new LoginResponse("token", "admin@corpaliv.cl", "ADMIN");
        when(authService.login(request)).thenReturn(expected);

        // Act
        ResponseEntity<LoginResponse> respuesta = authController.login(request);

        // Assert
        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals("token", respuesta.getBody().getToken());
        verify(authService).login(request);
    }

    @Test
    void usuarioController_crudBasico_retornaCodigosHttpEsperados() {
        // Arrange
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        when(usuarioService.crear(usuario)).thenReturn(usuario);
        when(usuarioService.listarTodos()).thenReturn(List.of(usuario));
        when(usuarioService.buscarPorId(1L)).thenReturn(usuario);
        when(usuarioService.actualizar(1L, usuario)).thenReturn(usuario);

        // Act & Assert
        assertEquals(HttpStatus.CREATED, usuarioController.crear(usuario).getStatusCode());
        assertEquals(HttpStatus.OK, usuarioController.listarTodos().getStatusCode());
        assertEquals(HttpStatus.OK, usuarioController.buscarPorId(1L).getStatusCode());
        assertEquals(HttpStatus.OK, usuarioController.actualizar(1L, usuario).getStatusCode());

        ResponseEntity<Void> eliminado = usuarioController.eliminar(1L);
        assertEquals(HttpStatus.NO_CONTENT, eliminado.getStatusCode());
        verify(usuarioService).eliminar(1L);
    }
}
