package com.example.jira.dto;

import java.time.LocalDateTime;

import com.example.jira.model.Portal;

public record PortalResponseDTO(
    Long id,
    String nome,
    String codigo,
    String descricao,
    LocalDateTime criadoEm
) {
    public static PortalResponseDTO from(Portal portal) {
        return new PortalResponseDTO(
            portal.getId(),
            portal.getNome(),
            portal.getCodigo(),
            portal.getDescricao(),
            portal.getCriadoEm()
        );
    }
}