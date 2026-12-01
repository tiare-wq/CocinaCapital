package com.cocinacapital.usuarios.mapper;

import org.mapstruct.Mapper;

import com.cocinacapital.usuarios.dto.UsuarioDto;
import com.cocinacapital.usuarios.entity.Usuario;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {
                PreferenciaMapper.class,
                TarjetaMapper.class
        }
)
public interface UsuarioMapper {

    @Mapping(target = "hashPassword", ignore = true)
    UsuarioDto toDto(Usuario entity);

    @Mapping(target="preferencias", ignore = true)
    @Mapping(target="tarjetas", ignore = true)
    @Mapping(target = "hashPassword", ignore = true)
    Usuario toEntity(UsuarioDto dto);
}
