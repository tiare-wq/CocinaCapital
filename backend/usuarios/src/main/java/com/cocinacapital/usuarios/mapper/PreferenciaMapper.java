package com.cocinacapital.usuarios.mapper;

import com.cocinacapital.usuarios.entity.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.cocinacapital.usuarios.dto.PreferenciaDto;
import com.cocinacapital.usuarios.entity.Preferencia;

@Mapper(componentModel = "spring")
public interface PreferenciaMapper {

     // Entidad -> DTO
    @Mapping(
        target = "listaPreferencias",
        source = "subtipoPreferencias"
    )
    PreferenciaDto toDto(Preferencia entity);

    // DTO -> Entidad
    @Mapping(
        target = "subtipoPreferencias",
        source = "dto.listaPreferencias"
    )
    Preferencia toEntity(PreferenciaDto dto, Usuario usuario);
}
