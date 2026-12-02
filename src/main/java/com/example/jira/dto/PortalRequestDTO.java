package com.example.jira.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PortalRequestDTO(
    @NotBlank(message = "O nome do portal é obrigatório.")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
    String nome,

    @Size(max = 200, message = "A descrição deve ter no máximo 200 caracteres.")
    String descricao
) {}