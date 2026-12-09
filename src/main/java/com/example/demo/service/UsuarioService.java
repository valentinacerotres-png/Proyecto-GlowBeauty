
package com.example.demo.service;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepo,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // REGISTRAR USUARIO
    public Usuario registrar(Usuario usuario) {

        if (usuarioRepo.existsByCorreo(usuario.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado");
        }

        usuario.setContrasena(
                passwordEncoder.encode(usuario.getContrasena())
        );

        return usuarioRepo.save(usuario);
    }

    // INICIAR SESIÓN
    public Optional<Usuario> iniciarSesion(String correo, String contrasena) {

        Optional<Usuario> usuarioEncontrado =
                usuarioRepo.findByCorreo(correo);

        if (usuarioEncontrado.isEmpty()) {
            return Optional.empty();
        }

        Usuario usuario = usuarioEncontrado.get();

        if (passwordEncoder.matches(
                contrasena, usuario.getContrasena())) {
            return Optional.of(usuario);
        }

        return Optional.empty();
    }

    // LISTAR USUARIOS
    public List<Usuario> findAll() {
        return usuarioRepo.findAll();
    }

    // BUSCAR POR ID
    public Optional<Usuario> findById(Integer id) {
        return usuarioRepo.findById(id);
    }

    // BUSCAR POR NOMBRE
    public List<Usuario> findByNombre(String nombre) {
        return usuarioRepo.findByNombreContainingIgnoreCase(nombre);
    }

    // GUARDAR USUARIO
    public Usuario save(Usuario usuario) {

        usuario.setContrasena(
                passwordEncoder.encode(usuario.getContrasena())
        );

        return usuarioRepo.save(usuario);
    }

    // ACTUALIZAR USUARIO
    public Usuario update(Integer id, Usuario datos) {

        return usuarioRepo.findById(id).map(existente -> {

            datos.setId(id);

            if (datos.getContrasena() != null &&
                    !datos.getContrasena().isBlank()) {

                datos.setContrasena(
                        passwordEncoder.encode(datos.getContrasena())
                );

            } else {
                datos.setContrasena(existente.getContrasena());
            }

            return usuarioRepo.save(datos);

        }).orElse(null);
    }

    // ACTUALIZAR ALGUNOS DATOS
    public Usuario patch(Integer id, Map<String, Object> cambios) {

        return usuarioRepo.findById(id).map(usuario -> {

            cambios.forEach((clave, valor) -> {

                switch (clave) {

                    case "nombre":
                        usuario.setNombre((String) valor);
                        break;

                    case "correo":
                        usuario.setCorreo((String) valor);
                        break;

                    case "contrasena":
                        usuario.setContrasena(
                                passwordEncoder.encode((String) valor)
                        );
                        break;
                }
            });

            return usuarioRepo.save(usuario);

        }).orElse(null);
    }

    // ELIMINAR USUARIO
    public boolean deleteById(Integer id) {

        if (usuarioRepo.existsById(id)) {
            usuarioRepo.deleteById(id);
            return true;
        }

        return false;
    }
}
