package com.example.jira.dto;

import com.example.jira.model.Categoria;

public record CategoriaResponseDTO(
    Integer id,
    String nome,
    Long portalId
) {
    public static CategoriaResponseDTO from(Categoria categoria) {
        return new CategoriaResponseDTO(
            categoria.getId(),
            categoria.getNome(),
            categoria.getPortal().getId()
        );
    }
}