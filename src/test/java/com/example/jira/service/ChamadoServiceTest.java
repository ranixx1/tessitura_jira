package com.example.jira.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import com.example.jira.dto.ChamadoRequestDTO;
import com.example.jira.dto.ChamadoResponseDTO;
import com.example.jira.enums.Escopo;
import com.example.jira.enums.Status;
import com.example.jira.model.Categoria;
import com.example.jira.model.Chamado;
import com.example.jira.model.Portal;
import com.example.jira.model.Subtopico;
import com.example.jira.model.Time;
import com.example.jira.repository.CategoriaRepository;
import com.example.jira.repository.ChamadoHistoricoRepository;
import com.example.jira.repository.ChamadoRepository;
import com.example.jira.repository.PortalRepository;
import com.example.jira.repository.SubtopicoRepository;

import jakarta.persistence.EntityNotFoundException;

/**
 * Testes unitários do fluxo de chamados.
 *
 * Execute com: ./mvnw -Dtest=ChamadoServiceTest test
 *
 * Estes testes isolam o ChamadoService usando mocks. Eles não substituem
 * testes de integração com banco, controller, Spring Security ou HTTP.
 */
@ExtendWith(MockitoExtension.class)
class ChamadoServiceTest {

    private static final Long USER_ID = 10L;
    private static final String USERNAME = "usuario.teste";
    private static final String ROLE = "ROLE_USER";

    @Mock private ChamadoRepository chamadoRepository;
    @Mock private CategoriaRepository categoriaRepository;
    @Mock private SubtopicoRepository subtopicoRepository;
    @Mock private PortalRepository portalRepository;
    @Mock private ChamadoHistoricoRepository chamadoHistoricoRepository;
    @Mock private TimeService timeService;
    @Mock private ChamadoAuthorizationService authorizationService;

    private ChamadoService service;

    @BeforeEach
    void setUp() {
        service = new ChamadoService(
                chamadoRepository,
                categoriaRepository,
                subtopicoRepository,
                portalRepository,
                chamadoHistoricoRepository,
                timeService,
                authorizationService
        );
    }

    @Test
    void deveCriarChamadoQuandoDadosForemValidos() {
        Portal portal = portal();
        Categoria categoria = categoria(portal, 20);
        ChamadoRequestDTO req = request(1L, 20, null, Escopo.SOMENTE_EU);

        when(portalRepository.findById(1L)).thenReturn(Optional.of(portal));
        when(categoriaRepository.findById(20)).thenReturn(Optional.of(categoria));
        when(timeService.obterTimesParaEscopoSomenteEu(USER_ID))
                .thenReturn(Set.of(mock(Time.class)));
        when(chamadoRepository.save(any(Chamado.class))).thenAnswer(invocation -> {
            Chamado chamado = invocation.getArgument(0);
            if (chamado.getId() == null) {
                chamado.setId(100);
            }
            return chamado;
        });

        ChamadoResponseDTO resposta = service.criarChamado(req, USER_ID, USERNAME);

        assertNotNull(resposta);
        assertEquals(100, resposta.id());
        assertEquals("SUP_0100", resposta.codigo());
        assertEquals("Portal de Suporte", resposta.portal().nome());
        verify(chamadoRepository, times(2)).save(any(Chamado.class));
        verify(chamadoHistoricoRepository).save(any());
    }

    @Test
    void naoDeveCriarChamadoQuandoPortalNaoExistir() {
        ChamadoRequestDTO req = request(999L, 20, null, Escopo.SOMENTE_EU);
        when(portalRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> service.criarChamado(req, USER_ID, USERNAME));

        verify(chamadoRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarChamadoQuandoCategoriaNaoExistir() {
        when(portalRepository.findById(1L)).thenReturn(Optional.of(portal()));
        when(categoriaRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> service.criarChamado(
                        request(1L, 999, null, Escopo.SOMENTE_EU), USER_ID, USERNAME));

        verify(chamadoRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarChamadoQuandoCategoriaNaoPertencerAoPortal() {
        Portal portalInformado = portal();
        Portal outroPortal = portal();
        outroPortal.setId(2L);

        when(portalRepository.findById(1L)).thenReturn(Optional.of(portalInformado));
        when(categoriaRepository.findById(20)).thenReturn(Optional.of(categoria(outroPortal, 20)));

        assertThrows(IllegalArgumentException.class,
                () -> service.criarChamado(
                        request(1L, 20, null, Escopo.SOMENTE_EU), USER_ID, USERNAME));

        verify(chamadoRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarChamadoQuandoSubtopicoNaoPertencerACategoria() {
        Portal portal = portal();
        Categoria categoriaInformada = categoria(portal, 20);
        Categoria outraCategoria = categoria(portal, 30);
        Subtopico subtopico = new Subtopico("Acesso", outraCategoria);
        subtopico.setId(40);

        when(portalRepository.findById(1L)).thenReturn(Optional.of(portal));
        when(categoriaRepository.findById(20)).thenReturn(Optional.of(categoriaInformada));
        when(subtopicoRepository.findById(40)).thenReturn(Optional.of(subtopico));

        assertThrows(IllegalArgumentException.class,
                () -> service.criarChamado(
                        request(1L, 20, 40, Escopo.SOMENTE_EU), USER_ID, USERNAME));

        verify(chamadoRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarChamadoComEscopoSomenteEuSemTimes() {
        Portal portal = portal();
        when(portalRepository.findById(1L)).thenReturn(Optional.of(portal));
        when(categoriaRepository.findById(20))
                .thenReturn(Optional.of(categoria(portal, 20)));
        when(timeService.obterTimesParaEscopoSomenteEu(USER_ID)).thenReturn(Set.of());

        assertThrows(IllegalArgumentException.class,
                () -> service.criarChamado(
                        request(1L, 20, null, Escopo.SOMENTE_EU), USER_ID, USERNAME));

        verify(chamadoRepository, never()).save(any());
    }

    @Test
    void naoDeveAlterarStatusSemPermissao() {
        Chamado chamado = chamado(Status.ABERTO);
        when(chamadoRepository.findById(1)).thenReturn(Optional.of(chamado));
        when(authorizationService.podeAlterarStatus(chamado, ROLE)).thenReturn(false);

        assertThrows(AccessDeniedException.class,
                () -> service.alterarStatus(1, Status.FECHADO, USER_ID, USERNAME, ROLE));

        verify(chamadoRepository, never()).save(any());
    }

    @Test
    void naoDeveAlterarStatusDeChamadoFechado() {
        Chamado chamado = chamado(Status.FECHADO);
        when(chamadoRepository.findById(1)).thenReturn(Optional.of(chamado));
        when(authorizationService.podeAlterarStatus(chamado, ROLE)).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> service.alterarStatus(1, Status.ABERTO, USER_ID, USERNAME, ROLE));

        verify(chamadoRepository, never()).save(any());
    }

    @Test
    void deveIgnorarAlteracaoQuandoStatusJaForIgual() {
        Chamado chamado = chamado(Status.ABERTO);
        when(chamadoRepository.findById(1)).thenReturn(Optional.of(chamado));
        when(authorizationService.podeAlterarStatus(chamado, ROLE)).thenReturn(true);

        Chamado resultado = service.alterarStatus(
                1, Status.ABERTO, USER_ID, USERNAME, ROLE);

        assertSame(chamado, resultado);
        verify(chamadoRepository, never()).save(any());
        verify(chamadoHistoricoRepository, never()).save(any());
    }

    @Test
    void deveAlterarStatusERegistrarHistorico() {
        Chamado chamado = chamado(Status.ABERTO);
        when(chamadoRepository.findById(1)).thenReturn(Optional.of(chamado));
        when(authorizationService.podeAlterarStatus(chamado, ROLE)).thenReturn(true);
        when(chamadoRepository.save(any(Chamado.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Chamado resultado = service.alterarStatus(
                1, Status.FECHADO, USER_ID, USERNAME, ROLE);

        assertEquals(Status.FECHADO, resultado.getStatus());
        assertEquals(USER_ID, resultado.getAtualizadoPorUserId());
        assertNotNull(resultado.getHorarioAtualizacao());
        verify(chamadoHistoricoRepository).save(any());
    }

    @Test
    void naoDeveFecharChamadoSemPermissao() {
        Chamado chamado = chamado(Status.ABERTO);
        when(chamadoRepository.findById(1)).thenReturn(Optional.of(chamado));
        when(authorizationService.podeFechar(chamado, ROLE)).thenReturn(false);

        assertThrows(AccessDeniedException.class,
                () -> service.fecharChamado(1, USER_ID, USERNAME, ROLE));

        verify(chamadoRepository, never()).save(any());
    }

    @Test
    void deveRetornarChamadoSemAlterarQuandoJaEstiverFechado() {
        Chamado chamado = chamado(Status.FECHADO);
        when(chamadoRepository.findById(1)).thenReturn(Optional.of(chamado));
        when(authorizationService.podeFechar(chamado, ROLE)).thenReturn(true);

        assertSame(chamado, service.fecharChamado(1, USER_ID, USERNAME, ROLE));

        verify(chamadoRepository, never()).save(any());
        verify(chamadoHistoricoRepository, never()).save(any());
    }

    @Test
    void naoDeveAdicionarComentarioSemPermissao() {
        Chamado chamado = chamado(Status.ABERTO);
        when(chamadoRepository.findById(1)).thenReturn(Optional.of(chamado));
        when(authorizationService.podeComentar(chamado, ROLE, USER_ID)).thenReturn(false);

        assertThrows(AccessDeniedException.class,
                () -> service.adicionarComentario(
                        1, "Comentário de teste", USER_ID, USERNAME, ROLE));

        verify(chamadoRepository, never()).save(any());
    }

    @Test
    void naoDeveAdicionarComentarioEmChamadoFechado() {
        Chamado chamado = chamado(Status.FECHADO);
        when(chamadoRepository.findById(1)).thenReturn(Optional.of(chamado));
        when(authorizationService.podeComentar(chamado, ROLE, USER_ID)).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> service.adicionarComentario(
                        1, "Comentário de teste", USER_ID, USERNAME, ROLE));

        verify(chamadoRepository, never()).save(any());
    }

    @Test
    void deveFiltrarChamadosPelaPermissaoDeVisualizacao() {
        Chamado permitido = chamado(Status.ABERTO);
        Chamado proibido = chamado(Status.ABERTO);

        when(chamadoRepository.findAllComDetalhes())
                .thenReturn(List.of(permitido, proibido));
        when(authorizationService.podeVisualizar(any(Chamado.class), eq(ROLE), eq(USER_ID)))
                .thenReturn(true, false);

        List<Chamado> resultado = service.listarChamados(USER_ID, ROLE);

        assertEquals(1, resultado.size());
        assertSame(permitido, resultado.get(0));
    }

    @Test
    void naoDeveExibirHistoricoDeChamadoSemPermissao() {
        Chamado chamado = chamado(Status.ABERTO);
        when(chamadoRepository.findById(1)).thenReturn(Optional.of(chamado));
        when(authorizationService.podeVisualizar(chamado, ROLE, USER_ID)).thenReturn(false);

        assertThrows(EntityNotFoundException.class,
                () -> service.listarHistorico(1, USER_ID, ROLE));

        verify(chamadoHistoricoRepository, never())
                .findByChamadoIdOrderByDataHoraAsc(anyInt());
    }

    @Test
    void deveLancarErroQuandoChamadoNaoExistir() {
        when(chamadoRepository.findById(404)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> service.buscarChamadoPorId(404));
    }

    private ChamadoRequestDTO request(
            Long portalId,
            Integer categoriaId,
            Integer subtopicoId,
            Escopo escopo) {

        ChamadoRequestDTO req = mock(ChamadoRequestDTO.class);
        // O mesmo helper é usado por testes que interrompem a execução
        // em etapas diferentes da validação. Por isso, nem todo getter
        // será chamado em todos os cenários.
        lenient().when(req.getPortalId()).thenReturn(portalId);
        lenient().when(req.getCategoriaId()).thenReturn(categoriaId);
        lenient().when(req.getSubtopicoId()).thenReturn(subtopicoId);
        lenient().when(req.getEscopo()).thenReturn(escopo);
        lenient().when(req.getTitulo()).thenReturn("Título de teste");
        lenient().when(req.getDescricao()).thenReturn("Descrição de teste");
        lenient().when(req.getOutroSubtopico()).thenReturn(null);
        lenient().when(req.getPrioridade()).thenReturn(null);
        return req;
    }

    private Portal portal() {
        Portal portal = new Portal("Portal de Suporte", "Portal utilizado nos testes");
        portal.setId(1L);
        portal.setCodigo("SUP");
        return portal;
    }

    private Categoria categoria(Portal portal, Integer id) {
        Categoria categoria = new Categoria("Acesso", portal);
        categoria.setId(id);
        return categoria;
    }

    private Chamado chamado(Status status) {
        Portal portal = portal();
        Categoria categoria = categoria(portal, 20);

        Chamado chamado = new Chamado(
                portal,
                categoria,
                null,
                null,
                status,
                "Título de teste",
                "Descrição de teste",
                Escopo.SOMENTE_EU
        );
        chamado.setId(1);
        chamado.setUserId(USER_ID);
        return chamado;
    }
}