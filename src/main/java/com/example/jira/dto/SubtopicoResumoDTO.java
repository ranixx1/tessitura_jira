package com.example.jira.dto;

import com.example.jira.model.Subtopico;

public record SubtopicoResumoDTO(
    Integer id,
    String nome
) {
    public static SubtopicoResumoDTO from(Subtopico subtopico) {
        if (subtopico == null) {
            return null;
        }

        return new SubtopicoResumoDTO(
            subtopico.getId(),
            subtopico.getNome()
        );
    }
}