package com.example.jira.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubtopicoRequestDTO(
    @NotBlank(message = "O nome do subtópico é obrigatório.")
    @Size(max = 100)
    String nome,

    @NotNull(message = "A categoria é obrigatória.")
    Integer categoriaId
) {}