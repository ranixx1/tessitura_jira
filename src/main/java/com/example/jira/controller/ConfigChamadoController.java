package com.example.jira.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.jira.dto.CategoriaRequestDTO;
import com.example.jira.dto.CategoriaResponseDTO;
import com.example.jira.dto.PortalRequestDTO;
import com.example.jira.dto.PortalResponseDTO;
import com.example.jira.dto.SubtopicoRequestDTO;
import com.example.jira.dto.SubtopicoResponseDTO;
import com.example.jira.service.ChamadoConfigService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/config/chamados")
@RequiredArgsConstructor
public class ConfigChamadoController {

    private final ChamadoConfigService configService;

    // PORTAIS

    @GetMapping("/portais")
    public ResponseEntity<List<PortalResponseDTO>> listarPortais() {
        return ResponseEntity.ok(configService.listarPortaisDisponiveis());
    }

    @PostMapping("/portais")
    public ResponseEntity<PortalResponseDTO> criarPortal(
            @Valid @RequestBody PortalRequestDTO request) {

        PortalResponseDTO portal = configService.criarPortal(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(portal);
    }

    @DeleteMapping("/portais/{id}")
    public ResponseEntity<Void> deletarPortal(@PathVariable Long id) {
        configService.deletarPortal(id);

        return ResponseEntity.noContent().build();
    }

    // CATEGORIAS

    @GetMapping("/portais/{portalId}/categorias")
    public ResponseEntity<List<CategoriaResponseDTO>> listarCategoriasPorPortal(
            @PathVariable Long portalId) {

        return ResponseEntity.ok(configService.listarCategorias(portalId));
    }

    @PostMapping("/categorias")
    public ResponseEntity<CategoriaResponseDTO> criarCategoria(
            @Valid @RequestBody CategoriaRequestDTO request) {

        CategoriaResponseDTO categoria = configService.criarCategoria(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(categoria);
    }

    @DeleteMapping("/categorias/{id}")
    public ResponseEntity<Void> deletarCategoria(@PathVariable Integer id) {
        configService.deletarCategoria(id);

        return ResponseEntity.noContent().build();
    }

    // SUBTÓPICOS

    @GetMapping("/categorias/{categoriaId}/subtopicos")
    public ResponseEntity<List<SubtopicoResponseDTO>> listarSubtopicosPorCategoria(
            @PathVariable Integer categoriaId) {

        return ResponseEntity.ok(configService.listarSubtopicos(categoriaId));
    }

    @PostMapping("/subtopicos")
    public ResponseEntity<SubtopicoResponseDTO> criarSubtopico(
            @Valid @RequestBody SubtopicoRequestDTO request) {

        SubtopicoResponseDTO subtopico = configService.criarSubtopico(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(subtopico);
    }

    @DeleteMapping("/subtopicos/{id}")
    public ResponseEntity<Void> deletarSubtopico(@PathVariable Integer id) {
        configService.deletarSubtopico(id);

        return ResponseEntity.noContent().build();
    }
}