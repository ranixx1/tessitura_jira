package com.example.jira.dto;

import com.example.jira.model.Subtopico;

public record SubtopicoResponseDTO(
    Integer id,
    String nome,
    Integer categoriaId
) {
    public static SubtopicoResponseDTO from(Subtopico subtopico) {
        return new SubtopicoResponseDTO(
            subtopico.getId(),
            subtopico.getNome(),
            subtopico.getCategoria().getId()
        );
    }
}