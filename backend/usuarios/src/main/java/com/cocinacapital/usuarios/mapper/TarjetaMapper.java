package com.cocinacapital.usuarios.mapper;

import com.cocinacapital.usuarios.dto.TarjetaDto;
import com.cocinacapital.usuarios.entity.Tarjeta;
import com.cocinacapital.usuarios.entity.Usuario;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TarjetaMapper {

    TarjetaDto toDto(Tarjeta tarjeta);
    Tarjeta toEntity(TarjetaDto dto, Usuario usuario);
}
