
package com.cocinacapital.usuarios.service;

import com.cocinacapital.usuarios.dto.UsuarioDto;
import com.cocinacapital.usuarios.entity.Preferencia;
import com.cocinacapital.usuarios.entity.TipoPreferencia;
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

import java.util.*;
import java.util.stream.Collectors;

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
            throw new IllegalArgumentException(
                    "El email ya se encuentra registrado"
            );
        }

        if (usuarioDto.getHashPassword() == null
                || usuarioDto.getHashPassword().isBlank()) {
            throw new IllegalArgumentException(
                    "La contraseña es obligatoria"
            );
        }

        Usuario usuario = new Usuario();

        usuario.setEmail(usuarioDto.getEmail());
        usuario.setNombre(usuarioDto.getNombre());
        usuario.setHashPassword(
                passwordEncoder.encode(usuarioDto.getHashPassword())
        );
        usuario.setUrlFoto(usuarioDto.getUrlFoto());
        usuario.setUbicacionID(usuarioDto.getUbicacionID());

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        List<Preferencia> preferencias = usuarioDto.getPreferencias()
                .stream()
                .map(dto -> preferenciaMapper.toEntity(dto, usuarioGuardado))
                .collect(Collectors.toCollection(ArrayList::new));

        usuarioGuardado.setPreferencias(preferencias);
        preferenciaRepository.saveAll(preferencias);

        usuarioGuardado.setTarjetas(usuarioDto.getTarjetas()
                .stream()
                .map(dto -> tarjetaMapper.toEntity(dto, usuarioGuardado))
                .collect(Collectors.toCollection(ArrayList::new)));

        tarjetaRepository.saveAll(usuarioGuardado.getTarjetas());

        log.info("Usuario registrado correctamente: {}",
                usuarioGuardado.getEmail());

        return usuarioMapper.toDto(usuarioGuardado);
    }

    // ==================================
    // READ
    // ==================================

    // OBTENER TODOS LOS USUARIOS
    public List<UsuarioDto> obtenerUsuarios(Pageable pageable) {

        return usuarioRepository.findAll(pageable)
            .stream()
            .map(usuarioMapper::toDto)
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
        usuario.setUrlFoto(usuarioDto.getUrlFoto());
        usuario.setUbicacionID(usuarioDto.getUbicacionID());

        // Actualizar contraseña solamente si se proporciona una nueva
        if (usuarioDto.getHashPassword() != null
                && !usuarioDto.getHashPassword().isBlank()) {

            usuario.setHashPassword(
                    passwordEncoder.encode(usuarioDto.getHashPassword())
            );
        }

        // Actualizar preferencias
        actualizarPreferencias(usuario, usuarioDto);

        // Guardar usuario
        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        log.info("Usuario actualizado: {}", usuarioActualizado.getEmail());

        return usuarioMapper.toDto(usuarioActualizado);
    }

    private void actualizarPreferencias(
            Usuario usuario,
            UsuarioDto usuarioDto) {

        // Si no se envía la propiedad, no modificar las preferencias.
        if (usuarioDto.getPreferencias() == null) {
            return;
        }

        List<Preferencia> existentes =
                new ArrayList<>(usuario.getPreferencias());

        // Indexar preferencias existentes por tipo
        Map<TipoPreferencia, Preferencia> mapaExistentes =
                new HashMap<>();

        for (Preferencia preferencia : existentes) {
            mapaExistentes.put(
                    preferencia.getTipoPreferencia(),
                    preferencia
            );
        }

        Set<TipoPreferencia> tiposRecibidos = new HashSet<>();

        List<Preferencia> nuevas = new ArrayList<>();

        // Procesar preferencias recibidas
        for (var dto : usuarioDto.getPreferencias()) {

            Preferencia preferenciaNueva =
                    preferenciaMapper.toEntity(dto, usuario);

            TipoPreferencia tipo =
                    preferenciaNueva.getTipoPreferencia();

            if (!tiposRecibidos.add(tipo)) {
                throw new IllegalArgumentException(
                        "Tipo de preferencia duplicado: " + tipo
                );
            }

            Preferencia existente = mapaExistentes.get(tipo);

            if (existente != null) {

                // Mantener la entidad y su ID original
                existente.setSubtipoPreferencias(
                        preferenciaNueva.getSubtipoPreferencias() == null
                                ? new ArrayList<>()
                                : new ArrayList<>(
                                preferenciaNueva.getSubtipoPreferencias()
                        )
                );

            } else {

                // Asociar la nueva preferencia al usuario
                preferenciaNueva.setUsuario(usuario);

                nuevas.add(preferenciaNueva);
            }
        }

        // Identificar preferencias eliminadas
        List<Preferencia> eliminadas = existentes.stream()
                .filter(p -> !tiposRecibidos.contains(
                        p.getTipoPreferencia()
                ))
                .toList();

        // Eliminar de la base de datos
        preferenciaRepository.deleteAll(eliminadas);

        // Quitar de la colección del usuario
        usuario.getPreferencias().removeAll(eliminadas);

        // Insertar nuevas preferencias
        if (!nuevas.isEmpty()) {
            preferenciaRepository.saveAll(nuevas);
            usuario.getPreferencias().addAll(nuevas);
        }

        log.debug("Preferencias actualizadas: {}",
                usuario.getPreferencias());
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

        log.info("Inicio de sesión exitoso: {}", usuario.getEmail(), usuario.getUsuarioID());

        return usuarioMapper.toDto(usuario);
    }
}