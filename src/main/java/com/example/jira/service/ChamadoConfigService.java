package com.example.jira.service;

import com.example.jira.exception.ResourceAlreadyExistsException;
import com.example.jira.exception.ResourceNotFoundException;
import com.example.jira.model.Categoria;
import com.example.jira.model.Portal;
import com.example.jira.model.Subtopico;
import com.example.jira.repository.CategoriaRepository;
import com.example.jira.repository.PortalRepository;
import com.example.jira.repository.SubtopicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChamadoConfigService {

    private final CategoriaRepository categoriaRepository;
    private final SubtopicoRepository subtopicoRepository;
    private final PortalRepository portalRepository;

    public List<Portal> listarPortaisDisponiveis() {
        return portalRepository.findAll();
    }

    public List<Categoria> listarCategorias(Long portalId) {
        return categoriaRepository.findByPortal_Id(portalId);
    }

    public List<Subtopico> listarSubtopicos(Integer categoriaId) {

        return subtopicoRepository.findByCategoria_Id(categoriaId);
    }

    @Transactional
    public Portal criarPortal(String nome, String descricao) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do portal é obrigatório.");
        }

        String nomeFormatado = nome.trim();

        if (portalRepository.existsByNome(nomeFormatado)) {
            throw new ResourceAlreadyExistsException(
                    "Já existe um portal com o nome: " + nomeFormatado);
        }

        Portal portal = new Portal(nomeFormatado, descricao);
        portal.setCodigo(gerarCodigoPortal(nomeFormatado));

        return portalRepository.save(portal);
    }

    @Transactional
    public Categoria criarCategoria(String nome, Long portalId) {

        Portal portal = portalRepository.findById(portalId)
                .orElseThrow(() -> new ResourceNotFoundException("Portal não encontrado com o ID: " + portalId));

        if (categoriaRepository.existsByPortalIdAndNome(portalId, nome)) {
            throw new ResourceAlreadyExistsException("Já existe uma categoria com o nome '" + nome + "' neste portal.");
        }

        Categoria categoria = new Categoria(nome, portal);

        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Subtopico criarSubtopico(String nome, Integer categoriaId) {

        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com o ID: " + categoriaId));

        if (subtopicoRepository.existsByCategoriaIdAndNome(categoriaId, nome)) {
            throw new ResourceAlreadyExistsException(
                    "Já existe um subtópico com o nome '" + nome + "' nesta categoria.");
        }

        return subtopicoRepository.save(new Subtopico(nome, categoria));
    }

    @Transactional
    public void deletarPortal(Long id) {

        if (!portalRepository.existsById(id)) {
            throw new ResourceNotFoundException("Portal não encontrado com o ID: " + id);
        }

        portalRepository.deleteById(id);
    }

    @Transactional
    public void deletarCategoria(Integer id) {
        if (!categoriaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Categoria não encontrada com o ID: " + id);
        }
        categoriaRepository.deleteById(id);
    }

    @Transactional
    public void deletarSubtopico(Integer id) {
        if (!subtopicoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Subtópico não encontrado com o ID: " + id);
        }
        subtopicoRepository.deleteById(id);
    }

    private String gerarCodigoPortal(String nome) {
        Set<String> palavrasIgnoradas = Set.of(
                "a", "as", "o", "os",
                "um", "uma", "uns", "umas",
                "de", "da", "do", "das", "dos",
                "e", "em", "no", "na", "nos", "nas",
                "para", "por");

        String base = Arrays.stream(nome.trim().split("\\s+"))
                .filter(palavra -> !palavrasIgnoradas.contains(palavra.toLowerCase(Locale.ROOT)))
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