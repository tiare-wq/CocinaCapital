
package com.cocinacapital.usuarios.service;

import com.cocinacapital.usuarios.dto.TarjetaDto;
import com.cocinacapital.usuarios.dto.UsuarioDto;
import com.cocinacapital.usuarios.entity.Tarjeta;
import com.cocinacapital.usuarios.entity.Usuario;
import com.cocinacapital.usuarios.mapper.TarjetaMapper;
import com.cocinacapital.usuarios.mapper.UsuarioMapper;
import com.cocinacapital.usuarios.repository.TarjetaRepository;
import com.cocinacapital.usuarios.repository.UsuarioRepository;
import com.cocinacapital.usuarios.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class TarjetaService {

    private final TarjetaRepository tarjetaRepository;
    private final TarjetaMapper tarjetaMapper;

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    // AGREGAR TARJETA
    public UsuarioDto agregarTarjeta(TarjetaDto dto, Long id) {

        Usuario user = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encuentra el usuario ingresado. ID: " + id
                ));

        Tarjeta entity = tarjetaMapper.toEntity(dto, user);

        user.getTarjetas().add(entity);

        tarjetaRepository.save(entity);

        return usuarioMapper.toDto(user);
    }

    // ELIMINAR TARJETA
    // ELIMINAR TARJETA
    public UsuarioDto eliminarTarjeta(String nroTarjeta, Long id) {

        Usuario user = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encuentra el usuario ingresado. ID: " + id
                ));

        Tarjeta entity = tarjetaRepository.findByNroTarjeta(nroTarjeta)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encuentra la tarjeta ingresada. Nro Tarjeta: "
                                + nroTarjeta
                ));

        if (entity.getUsuario() == null ||
                !entity.getUsuario().getUsuarioID().equals(user.getUsuarioID())) {
            throw new IllegalArgumentException(
                    "La tarjeta no pertenece al usuario."
            );
        }

        user.getTarjetas().remove(entity);

        return usuarioMapper.toDto(user);
    }
}