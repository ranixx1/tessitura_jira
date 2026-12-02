package com.example.jira.service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.jira.dto.CategoriaRequestDTO;
import com.example.jira.dto.CategoriaResponseDTO;
import com.example.jira.dto.PortalRequestDTO;
import com.example.jira.dto.PortalResponseDTO;
import com.example.jira.dto.SubtopicoRequestDTO;
import com.example.jira.dto.SubtopicoResponseDTO;
import com.example.jira.exception.ResourceAlreadyExistsException;
import com.example.jira.exception.ResourceNotFoundException;
import com.example.jira.model.Categoria;
import com.example.jira.model.Portal;
import com.example.jira.model.Subtopico;
import com.example.jira.repository.CategoriaRepository;
import com.example.jira.repository.PortalRepository;
import com.example.jira.repository.SubtopicoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChamadoConfigService {

    private final CategoriaRepository categoriaRepository;
    private final SubtopicoRepository subtopicoRepository;
    private final PortalRepository portalRepository;

    @Transactional(readOnly = true)
    public List<PortalResponseDTO> listarPortaisDisponiveis() {
        return portalRepository.findAll()
                .stream()
                .map(PortalResponseDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listarCategorias(Long portalId) {
        if (!portalRepository.existsById(portalId)) {
            throw new ResourceNotFoundException(
                    "Portal não encontrado com o ID: " + portalId);
        }

        return categoriaRepository.findByPortal_Id(portalId)
                .stream()
                .map(CategoriaResponseDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SubtopicoResponseDTO> listarSubtopicos(Integer categoriaId) {
        if (!categoriaRepository.existsById(categoriaId)) {
            throw new ResourceNotFoundException(
                    "Categoria não encontrada com o ID: " + categoriaId);
        }

        return subtopicoRepository.findByCategoria_Id(categoriaId)
                .stream()
                .map(SubtopicoResponseDTO::from)
                .toList();
    }

    @Transactional
    public PortalResponseDTO criarPortal(PortalRequestDTO request) {
        String nome = normalizarNome(request.nome());

        if (portalRepository.existsByNomeIgnoreCase(nome)) {
            throw new ResourceAlreadyExistsException(
                    "Já existe um portal com o nome: " + nome);
        }

        Portal portal = new Portal(nome, normalizarDescricao(request.descricao()));
        portal.setCodigo(gerarCodigoPortal(nome));

        return PortalResponseDTO.from(portalRepository.save(portal));
    }

    @Transactional
    public CategoriaResponseDTO criarCategoria(CategoriaRequestDTO request) {
        String nome = normalizarNome(request.nome());

        Portal portal = portalRepository.findById(request.portalId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Portal não encontrado com o ID: " + request.portalId()));

        if (categoriaRepository.existsByPortal_IdAndNomeIgnoreCase(
                request.portalId(), nome)) {
            throw new ResourceAlreadyExistsException(
                    "Já existe uma categoria com o nome '" + nome + "' neste portal.");
        }

        Categoria categoria = new Categoria(nome, portal);

        return CategoriaResponseDTO.from(categoriaRepository.save(categoria));
    }

    @Transactional
    public SubtopicoResponseDTO criarSubtopico(SubtopicoRequestDTO request) {
        String nome = normalizarNome(request.nome());

        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria não encontrada com o ID: " + request.categoriaId()));

        if (subtopicoRepository.existsByCategoria_IdAndNomeIgnoreCase(
                request.categoriaId(), nome)) {
            throw new ResourceAlreadyExistsException(
                    "Já existe um subtópico com o nome '" + nome + "' nesta categoria.");
        }

        Subtopico subtopico = new Subtopico(nome, categoria);

        return SubtopicoResponseDTO.from(subtopicoRepository.save(subtopico));
    }

    @Transactional
    public void deletarPortal(Long id) {
        Portal portal = portalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Portal não encontrado com o ID: " + id));

        portalRepository.delete(portal);
    }

    @Transactional
    public void deletarCategoria(Integer id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria não encontrada com o ID: " + id));

        categoriaRepository.delete(categoria);
    }

    @Transactional
    public void deletarSubtopico(Integer id) {
        Subtopico subtopico = subtopicoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Subtópico não encontrado com o ID: " + id));

        subtopicoRepository.delete(subtopico);
    }

    private String normalizarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }

        return nome.trim().replaceAll("\\s+", " ");
    }

    private String normalizarDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            return null;
        }

        return descricao.trim();
    }

    private String gerarCodigoPortal(String nome) {
        Set<String> palavrasIgnoradas = Set.of(
                "a", "as", "o", "os",
                "um", "uma", "uns", "umas",
                "de", "da", "do", "das", "dos",
                "e", "em", "no", "na", "nos", "nas",
                "para", "por"
        );

        String base = Arrays.stream(nome.split("\\s+"))
                .filter(palavra -> !palavrasIgnoradas.contains(
                        palavra.toLowerCase(Locale.ROOT)))
                .map(palavra -> palavra.substring(0, 1))
                .collect(Collectors.joining())
                .toUpperCase(Locale.ROOT);

        if (base.isBlank()) {
            throw new IllegalArgumentException(
                    "Não foi possível gerar o código do portal.");
        }

        String codigo = base;
        int sufixo = 2;

        while (portalRepository.existsByCodigo(codigo)) {
            codigo = base + sufixo++;
        }

        return codigo;
    }
}