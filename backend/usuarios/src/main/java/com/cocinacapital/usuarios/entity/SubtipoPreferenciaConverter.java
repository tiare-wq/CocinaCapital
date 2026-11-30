package com.cocinacapital.usuarios.entity;

import java.util.Arrays;
import java.util.List;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class SubtipoPreferenciaConverter
        implements AttributeConverter<List<SubtipoPreferencia>, String> {

    @Override
    public String convertToDatabaseColumn(
            List<SubtipoPreferencia> subtipos) {

        if (subtipos == null || subtipos.isEmpty()) {
            return "";
        }

        return String.join(",",
                subtipos.stream()
                        .map(Enum::name)
                        .toList()
        );
    }

    @Override
    public List<SubtipoPreferencia> convertToEntityAttribute(
            String valor) {

        if (valor == null || valor.isBlank()) {
            return new java.util.ArrayList<>();
        }

        return Arrays.stream(valor.split(","))
                .map(SubtipoPreferencia::valueOf)
                .collect(java.util.stream.Collectors.toCollection(
                        java.util.ArrayList::new
                ));
    }
}