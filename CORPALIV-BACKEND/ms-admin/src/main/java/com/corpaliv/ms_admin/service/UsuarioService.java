
package com.corpaliv.ms_admin.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.corpaliv.ms_admin.model.Usuario;
import com.corpaliv.ms_admin.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Crear un usuario administrador
    public Usuario crear(Usuario usuario) {

        if (usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado");
        }

        // Cifrar la contraseña antes de guardarla
        usuario.setPassword(
                passwordEncoder.encode(usuario.getPassword())
        );

        return usuarioRepository.save(usuario);
    }

    // Listar todos los usuarios
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    // Buscar un usuario por ID
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Usuario no encontrado: " + id));
    }

    // Buscar un usuario por correo
    public Usuario buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() ->
                    new RuntimeException("Usuario no encontrado: " + correo));
    }

    // Actualizar un usuario
    public Usuario actualizar(Long id, Usuario datos) {

        Usuario usuario = buscarPorId(id);

        if (!usuario.getCorreo().equals(datos.getCorreo())
                && usuarioRepository.existsByCorreo(datos.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado");
        }

        usuario.setNombre(datos.getNombre());
        usuario.setCorreo(datos.getCorreo());
        usuario.setRol(datos.getRol());
        usuario.setActivo(datos.getActivo());

        // Actualizar contraseña solamente si se proporciona una nueva
        if (datos.getPassword() != null
                && !datos.getPassword().isBlank()) {

            usuario.setPassword(
                    passwordEncoder.encode(datos.getPassword())
            );
        }

        return usuarioRepository.save(usuario);
    }

    // Eliminar un usuario
    public void eliminar(Long id) {
        Usuario usuario = buscarPorId(id);
        usuarioRepository.delete(usuario);
    }
}
