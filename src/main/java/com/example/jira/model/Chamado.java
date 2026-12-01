package com.example.jira.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.NotNull;
import com.example.jira.enums.Escopo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.example.jira.enums.Status;
import com.example.jira.enums.Prioridade;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class Chamado {

    public Chamado() {
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portal_id")
    private Portal portal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    @JsonIgnore
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "subtopico_id")
    private Subtopico subtopico;

    @Column(name = "outro_subtopico")
    private String outroSubtopico;

    @Enumerated(EnumType.STRING)
    private Prioridade prioridade;

    private Long userId;

    @Column(name = "horario_abertura")
    private LocalDateTime horario_abertura;

    @Column(name = "horario_atualizacao")
    private LocalDateTime horario_atualizacao;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(name = "titulo")
    @NotNull(message = "O titulo é obrigatório")
    private String titulo;

    @Column(name = "descricao")
    @NotNull(message = "A descrição é obrigatória")
    private String descricao;

    @Enumerated(EnumType.STRING)
    private Escopo escopo;

    private Long atualizadoPorUserId;

    @OneToMany(mappedBy = "chamado", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = false)
    private List<Comentario> comentarios = new ArrayList<>();

    @OneToMany(mappedBy = "chamado", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = false)
    private List<ChamadoHistorico> historico = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "chamado_times", joinColumns = @JoinColumn(name = "chamado_id"), inverseJoinColumns = @JoinColumn(name = "time_id"))
    private Set<Time> times = new HashSet<>();

    public Chamado(
            Portal portal,
            Categoria categoria,
            Subtopico subtopico,
            Prioridade prioridade,
            Status status,
            String titulo,
            String descricao,
            Escopo escopo) {

        this.portal = portal;
        this.categoria = categoria;
        this.subtopico = subtopico;
        this.prioridade = prioridade;
        this.status = status;
        this.titulo = titulo;
        this.descricao = descricao;
        this.escopo = escopo;
    }

    public void gerarCodigo() {
        this.codigo = portal.getCodigo() + "_" + String.format("%04d", id);
    }

    public void adicionarComentario(Comentario comentario) {
        comentario.setChamado(this);
        this.comentarios.add(comentario);
        this.horario_atualizacao = LocalDateTime.now();
    }

    public void fechar() {
        if (this.status == Status.FECHADO) {
            throw new IllegalStateException("Chamado já está fechado");
        }

        this.status = Status.FECHADO;
        this.horario_atualizacao = LocalDateTime.now();
    }

    public void alterarStatus(Status novoStatus) {
        this.status = novoStatus;
    }

    public void adicionarHistorico(ChamadoHistorico evento) {
        evento.setChamado(this);
        this.historico.add(evento);
    }

    @PrePersist
    public void prePersist() {
        this.horario_abertura = LocalDateTime.now();
        this.horario_atualizacao = LocalDateTime.now();
    }
}
