
package com.cocinacapital.usuarios.service;

import com.cocinacapital.usuarios.dto.UsuarioDto;
import com.cocinacapital.usuarios.entity.Usuario;
import com.cocinacapital.usuarios.exception.ResourceNotFoundException;
import com.cocinacapital.usuarios.mapper.PreferenciaMapper;
import com.cocinacapital.usuarios.mapper.TarjetaMapper;
import com.cocinacapital.usuarios.mapper.UsuarioMapper;
import com.cocinacapital.usuarios.repository.PreferenciaRepository;
import com.cocinacapital.usuarios.repository.TarjetaRepository;
import com.cocinacapital.usuarios.repository.UsuarioRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class UsuarioService {

    private final UsuarioMapper usuarioMapper;
    private final PreferenciaMapper preferenciaMapper;
    private final TarjetaMapper tarjetaMapper;

    private final UsuarioRepository usuarioRepository;
    private final PreferenciaRepository preferenciaRepository;
    private final TarjetaRepository tarjetaRepository;
    private final PasswordEncoder passwordEncoder;

    // ==================================
    // CREATE
    // ==================================

    // REGISTRAR USUARIO
    public UsuarioDto crearUsuario(UsuarioDto usuarioDto) {

        if (usuarioRepository.existsByEmail(usuarioDto.getEmail())) {
            throw new ResourceNotFoundException(
                "El email ya se encuentra registrado"
            );
        }

        Usuario usuario = new Usuario();

        usuario.setEmail(usuarioDto.getEmail());
        usuario.setNombre(usuarioDto.getNombre());

        // Encriptar contraseña
        usuario.setHashPassword(
            passwordEncoder.encode(usuarioDto.getHashPassword())
        );

        usuario.setUrlFoto(usuarioDto.getUrlFoto());
        usuario.setUbicacionID(usuarioDto.getUbicacionID());

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        usuarioGuardado.setPreferencias(usuarioDto.getPreferencias()
                        .stream()
                        .map(x -> preferenciaMapper.toEntity(x, usuarioGuardado))
                        .toList()
        );
        preferenciaRepository.saveAll(usuario.getPreferencias());

        usuarioGuardado.setTarjetas(usuarioDto.getTarjetas()
                .stream()
                .map(x -> tarjetaMapper.toEntity(x, usuarioGuardado))
                .toList()
        );
        tarjetaRepository.saveAll(usuarioGuardado.getTarjetas());

        log.info("Usuario registrado correctamente: {}", usuarioGuardado.getEmail());
        log.debug("Usario: {}", usuarioGuardado);

        return usuarioMapper.toDto(usuarioGuardado);
    }

    // ==================================
    // READ
    // ==================================

    // OBTENER TODOS LOS USUARIOS
    public List<UsuarioDto> obtenerUsuarios(Pageable pageable) {

        return usuarioRepository.findAll(pageable)
            .stream()
            .map(user -> usuarioMapper.toDto(user))
            .toList();
    }

    // OBTENER USUARIO BY ID
    public Usuario obtenerUsuarioById(Long id) {

        return usuarioRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "No existe un usuario con el ID: " + id
                )
            );
        }

    // OBTENER USUARIO BY EMAIL
    public UsuarioDto obtenerUsuarioByEmail(String email) {

        Usuario entity = usuarioRepository.findByEmail(email)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "No existe un usuario con el email: " + email
                )
            );

        return usuarioMapper.toDto(entity);
    }

    // ==================================
    // UPDATE
    // ==================================

    // ACTUALIZAR USUARIO
    public UsuarioDto actualizarUsuario(Long id, UsuarioDto usuarioDto) {

        Usuario usuario = obtenerUsuarioById(id);

        // Comprobar si el email ya pertenece a otro usuario
        if (!usuario.getEmail().equals(usuarioDto.getEmail())
                && usuarioRepository.existsByEmail(usuarioDto.getEmail())) {

            throw new IllegalArgumentException(
                "El email ya se encuentra registrado"
            );
        }

        usuario.setEmail(usuarioDto.getEmail());
        usuario.setNombre(usuarioDto.getNombre());

        // Actualizar contraseña solamente si fue proporcionada
        if (usuarioDto.getHashPassword() != null
                && !usuarioDto.getHashPassword().isBlank()) {

            usuario.setHashPassword(
                passwordEncoder.encode(usuarioDto.getHashPassword())
            );
        }

        usuario.setUrlFoto(usuarioDto.getUrlFoto());
        usuario.setUbicacionID(usuarioDto.getUbicacionID());

        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        usuarioActualizado.setPreferencias(usuarioDto.getPreferencias()
                .stream()
                .map(x -> preferenciaMapper.toEntity(x, usuarioActualizado))
                .toList()
        );
        preferenciaRepository.saveAll(usuarioActualizado.getPreferencias());

        usuarioActualizado.setTarjetas(usuarioDto.getTarjetas()
                .stream()
                .map(x -> tarjetaMapper.toEntity(x, usuarioActualizado))
                .toList()
        );
        tarjetaRepository.saveAll(usuarioActualizado.getTarjetas());

        log.info("Usuario actualizado: {}", usuarioActualizado.getEmail());

        return usuarioMapper.toDto(usuarioActualizado);
    }

    // ==================================
    // DELETE
    // ==================================

    // ELIMINAR USUARIO BY ID
    public void eliminarUsuario(Long id) {

        Usuario usuario = obtenerUsuarioById(id);

        usuarioRepository.delete(usuario);

        log.info("Usuario eliminado: {}", usuario.getEmail());
    }

    // ==================================
    // MÉTODOS DE AUTH
    // ==================================

    // LOGIN
    public UsuarioDto login(String email, String password) {

        // Buscar usuario por email
        Usuario usuario = usuarioRepository.findByEmail(email)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Email o contraseña incorrectos"
                )
            );

        // Comprobar contraseña
        if (!passwordEncoder.matches(password, usuario.getHashPassword())) {

            throw new IllegalArgumentException(
                "Email o contraseña incorrectos"
            );
        }

        log.info("Inicio de sesión exitoso: {}", usuario.getEmail());

        return usuarioMapper.toDto(usuario);
    }
}