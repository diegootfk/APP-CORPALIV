
package com.corpaliv.ms_admin.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.corpaliv.ms_admin.dto.LoginRequest;
import com.corpaliv.ms_admin.dto.LoginResponse;
import com.corpaliv.ms_admin.model.Usuario;
import com.corpaliv.ms_admin.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Iniciar sesión
    public LoginResponse login(LoginRequest request) {

        Usuario usuario = usuarioRepository
                .findByCorreo(request.getCorreo())
                .orElseThrow(() ->
                    new RuntimeException("Credenciales incorrectas"));

        // Comprobar si el usuario está activo
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new RuntimeException("La cuenta está desactivada");
        }

        // Comprobar contraseña mediante BCrypt
        if (!passwordEncoder.matches(
                request.getPassword(),
                usuario.getPassword())) {

            throw new RuntimeException("Credenciales incorrectas");
        }

        // Generar token JWT
        String token = jwtService.generarToken(usuario.getCorreo());

        return new LoginResponse(
                token,
                usuario.getCorreo(),
                usuario.getRol()
        );
    }
}
