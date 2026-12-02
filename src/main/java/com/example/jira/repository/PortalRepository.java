package com.example.jira.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.jira.model.Portal;

public interface PortalRepository extends JpaRepository<Portal, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByCodigo(String codigo);
}