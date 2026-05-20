package com.crud.avaliacao.service.impl;

import com.crud.avaliacao.dto.requisicao.ProjetoRequisicaoDTO;
import com.crud.avaliacao.dto.resposta.ProjetoRespostaDTO;
import com.crud.avaliacao.entity.Membro;
import com.crud.avaliacao.entity.ProjetoCrud;
import com.crud.avaliacao.enums.AtribuicaoMembro;
import com.crud.avaliacao.enums.ClassificacaoRisco;
import com.crud.avaliacao.enums.StatusProjeto;
import com.crud.avaliacao.exception.RegraNegocioException;
import com.crud.avaliacao.exception.RecursoNaoEncontradoException;
import com.crud.avaliacao.repository.MembroRepository;
import com.crud.avaliacao.repository.ProjetoCrudRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Classe responsável pelos testes unitários
 * das regras de negócio do serviço de projetos.
 */
@ExtendWith(MockitoExtension.class)
class ProjetoCrudServiceImplTest {

    @Mock
    private ProjetoCrudRepository projetorepository;

    @Mock
    private MembroRepository membrorepository;

    @InjectMocks
    private ProjetoCrudServiceImpl projetoServico;

    private ProjetoRequisicaoDTO dto;

    private Membro gerente;

    private Membro funcionario;

    @BeforeEach
    void configurar() {

        gerente = Membro.builder()
                .id(1L)
                .nome("Carlos")
                .atribuicao(AtribuicaoMembro.GERENTE)
                .build();

        funcionario = Membro.builder()
                .id(2L)
                .nome("José")
                .atribuicao(AtribuicaoMembro.FUNCIONARIO)
                .build();

        dto = new ProjetoRequisicaoDTO();

        dto.setNome("Sistema ERP");
        dto.setDescricao("Projeto corporativo");
        dto.setDataInicio(LocalDate.of(2026, 1, 1));
        dto.setPrevisaoTermino(LocalDate.of(2026, 3, 1));
        dto.setOrcamentoTotal(new BigDecimal("80000"));
        dto.setGerenteResponsavelId(1L);
        dto.setMembrosIds(List.of(2L));
    }

    /**
     * Testa criação de projeto com sucesso.
     */
    @Test
    @DisplayName("Deve criar projeto com sucesso")
    void deveCriarProjetoComSucesso() {

        when(membrorepository.findById(1L))
                .thenReturn(Optional.of(gerente));

        when(membrorepository.findAllById(any()))
                .thenReturn(List.of(funcionario));

        when(projetorepository.contarProjetosAtivosPorMembro(2L))
                .thenReturn(1L);

        when(projetorepository.save(any()))
                .thenAnswer(invocation -> {
                    ProjetoCrud projeto = invocation.getArgument(0);
                    projeto.setId(1L);
                    return projeto;
                });

        ProjetoRespostaDTO resposta = projetoServico.criar(dto);

        assertNotNull(resposta);
        assertEquals("Sistema ERP", resposta.getNome());
        assertEquals(ClassificacaoRisco.BAIXO_RISCO,
                resposta.getClassificacaoRisco());

        verify(projetorepository, times(1)).save(any());
    }

    /**
     * Testa erro quando gerente não existe.
     */
    @Test
    @DisplayName("Deve lançar exceção quando gerente não existir")
    void deveLancarexceptionQuandoGerenteNaoExistir() {

        when(membrorepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> projetoServico.criar(dto)
        );
    }

    /**
     * Testa regra de apenas funcionários.
     */
    @Test
    @DisplayName("Deve lançar exceção quando membro não for funcionário")
    void deveLancarexceptionQuandoMembroNaoForFuncionario() {

        Membro terceirizado = Membro.builder()
                .id(3L)
                .nome("Pedro")
                .atribuicao(AtribuicaoMembro.TERCEIRIZADO)
                .build();

        when(membrorepository.findById(1L))
                .thenReturn(Optional.of(gerente));

        when(membrorepository.findAllById(any()))
                .thenReturn(List.of(terceirizado));

        RegraNegocioException exception = assertThrows(
                RegraNegocioException.class,
                () -> projetoServico.criar(dto)
        );

        assertEquals(
                "Apenas funcionários podem ser alocados",
                exception.getMessage()
        );
    }

    /**
     * Testa regra de limite máximo de projetos ativos.
     */
    @Test
    @DisplayName("Deve lançar exceção quando membro possuir 3 projetos ativos")
    void deveLancarexceptionQuandoMembroPossuirTresProjetos() {

        when(membrorepository.findById(1L))
                .thenReturn(Optional.of(gerente));

        when(membrorepository.findAllById(any()))
                .thenReturn(List.of(funcionario));

        when(projetorepository.contarProjetosAtivosPorMembro(2L))
                .thenReturn(3L);

        RegraNegocioException exception = assertThrows(
                RegraNegocioException.class,
                () -> projetoServico.criar(dto)
        );

        assertTrue(
                exception.getMessage()
                        .contains("já participa de 3 projetos ativos")
        );
    }

    /**
     * Testa exclusão permitida.
     */
    @Test
    @DisplayName("Deve deletar projeto com sucesso")
    void deveDeletarProjeto() {

        ProjetoCrud projeto = ProjetoCrud.builder()
                .id(1L)
                .status(StatusProjeto.EM_ANALISE)
                .build();

        when(projetorepository.findById(1L))
                .thenReturn(Optional.of(projeto));

        projetoServico.deletar(1L);

        verify(projetorepository, times(1))
                .delete(projeto);
    }

    /**
     * Testa regra que impede exclusão.
     */
    @Test
    @DisplayName("Não deve permitir excluir projeto iniciado")
    void naoDeveExcluirProjetoIniciado() {

        ProjetoCrud projeto = ProjetoCrud.builder()
                .id(1L)
                .status(StatusProjeto.INICIADO)
                .build();

        when(projetorepository.findById(1L))
                .thenReturn(Optional.of(projeto));

        assertThrows(
                RegraNegocioException.class,
                () -> projetoServico.deletar(1L)
        );
    }

    /**
     * Testa busca de projeto por ID.
     */
    @Test
    @DisplayName("Deve buscar projeto por ID")
    void deveBuscarProjetoPorId() {

        ProjetoCrud projeto = ProjetoCrud.builder()
                .id(1L)
                .nome("Projeto Teste")
                .descricao("Descrição")
                .dataInicio(LocalDate.now())
                .previsaoTermino(LocalDate.now().plusMonths(2))
                .orcamentoTotal(new BigDecimal("50000"))
                .status(StatusProjeto.EM_ANALISE)
                .classificacaoRisco(ClassificacaoRisco.BAIXO_RISCO)
                .gerenteResponsavel(gerente)
                .membros(List.of(funcionario))
                .build();

        when(projetorepository.findById(1L))
                .thenReturn(Optional.of(projeto));

        ProjetoRespostaDTO resposta = projetoServico.buscarPorId(1L);

        assertNotNull(resposta);
        assertEquals("Projeto Teste", resposta.getNome());
    }

    /**
     * Testa listagem paginada.
     */
    @Test
    @DisplayName("Deve listar projetos paginados")
    void deveListarProjetos() {

        ProjetoCrud projeto = ProjetoCrud.builder()
                .id(1L)
                .nome("Projeto A")
                .descricao("Descrição")
                .dataInicio(LocalDate.now())
                .previsaoTermino(LocalDate.now().plusMonths(1))
                .orcamentoTotal(new BigDecimal("10000"))
                .status(StatusProjeto.EM_ANALISE)
                .classificacaoRisco(ClassificacaoRisco.BAIXO_RISCO)
                .gerenteResponsavel(gerente)
                .membros(List.of(funcionario))
                .build();

        Page<ProjetoCrud> pagina = new PageImpl<>(List.of(projeto));

        when(projetorepository.findAll(any(PageRequest.class)))
                .thenReturn(pagina);

        Page<ProjetoRespostaDTO> resposta = projetoServico.listar(
                PageRequest.of(0, 10)
        );

        assertEquals(1, resposta.getTotalElements());
    }

    /**
     * Testa cálculo de risco médio.
     */
    @Test
    @DisplayName("Deve classificar projeto como médio risco")
    void deveClassificarComoMedioRisco() {

        dto.setOrcamentoTotal(new BigDecimal("300000"));

        when(membrorepository.findById(1L))
                .thenReturn(Optional.of(gerente));

        when(membrorepository.findAllById(any()))
                .thenReturn(List.of(funcionario));

        when(projetorepository.contarProjetosAtivosPorMembro(2L))
                .thenReturn(1L);

        when(projetorepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProjetoRespostaDTO resposta = projetoServico.criar(dto);

        assertEquals(
                ClassificacaoRisco.MEDIO_RISCO,
                resposta.getClassificacaoRisco()
        );
    }

    /**
     * Testa cálculo de risco alto.
     */
    @Test
    @DisplayName("Deve classificar projeto como alto risco")
    void deveClassificarComoAltoRisco() {

        dto.setOrcamentoTotal(new BigDecimal("900000"));

        when(membrorepository.findById(1L))
                .thenReturn(Optional.of(gerente));

        when(membrorepository.findAllById(any()))
                .thenReturn(List.of(funcionario));

        when(projetorepository.contarProjetosAtivosPorMembro(2L))
                .thenReturn(1L);

        when(projetorepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProjetoRespostaDTO resposta = projetoServico.criar(dto);

        assertEquals(
                ClassificacaoRisco.ALTO_RISCO,
                resposta.getClassificacaoRisco()
        );
    }
}
