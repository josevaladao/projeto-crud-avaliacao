package com.crud.avaliacao.service.impl;

import com.crud.avaliacao.dto.requisicao.MembroRequisicaoDTO;
import com.crud.avaliacao.dto.resposta.MembroRespostaDTO;
import com.crud.avaliacao.entity.Membro;
import com.crud.avaliacao.enums.AtribuicaoMembro;
import com.crud.avaliacao.exception.RecursoNaoEncontradoException;
import com.crud.avaliacao.repository.MembroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Classe responsável pelos testes unitários
 * da implementação de serviço de membros.
 */
@ExtendWith(MockitoExtension.class)
class MembroServiceImplTest {

    /**
     * Mock do repositório de membros.
     */
    @Mock
    private MembroRepository membroRepository;

    /**
     * Classe de serviço que será testada.
     */
    @InjectMocks
    private MembroServiceImpl membroService;

    /**
     * Objetos utilizados nos testes.
     */
    private Membro membro;
    private MembroRequisicaoDTO membroRequisicaoDTO;

    /**
     * Inicializa os objetos antes de cada teste.
     */
    @BeforeEach
    void configurar() {

        membro = Membro.builder()
                .id(1L)
                .nome("José")
                .atribuicao(AtribuicaoMembro.FUNCIONARIO)
                .build();

        membroRequisicaoDTO = new MembroRequisicaoDTO();
        membroRequisicaoDTO.setNome("José");
        membroRequisicaoDTO.setAtribuicao(AtribuicaoMembro.FUNCIONARIO);
    }

    /**
     * Testa criação de membro com sucesso.
     */
    @Test
    @DisplayName("Deve criar membro com sucesso")
    void deveCriarMembroComSucesso() {

        when(membroRepository.save(any(Membro.class)))
                .thenReturn(membro);

        MembroRespostaDTO resposta =
                membroService.criar(membroRequisicaoDTO);

        assertNotNull(resposta);
        assertEquals("José", resposta.getNome());
        assertEquals(AtribuicaoMembro.FUNCIONARIO,
                resposta.getAtribuicao());

        verify(membroRepository, times(1))
                .save(any(Membro.class));
    }

    /**
     * Testa busca de membro por ID.
     */
    @Test
    @DisplayName("Deve buscar membro por ID")
    void deveBuscarMembroPorId() {

        when(membroRepository.findById(1L))
                .thenReturn(Optional.of(membro));

        MembroRespostaDTO resposta =
                membroService.buscarPorId(1L);

        assertNotNull(resposta);
        assertEquals(1L, resposta.getId());
        assertEquals("José", resposta.getNome());

        verify(membroRepository, times(1))
                .findById(1L);
    }

    /**
     * Testa exceção ao buscar membro inexistente.
     */
    @Test
    @DisplayName("Deve lançar exceção ao buscar membro inexistente")
    void deveLancarExcecaoAoBuscarMembroInexistente() {

        when(membroRepository.findById(1L))
                .thenReturn(Optional.empty());

        RecursoNaoEncontradoException excecao =
                assertThrows(
                        RecursoNaoEncontradoException.class,
                        () -> membroService.buscarPorId(1L)
                );

        assertEquals("Membro não encontrado",
                excecao.getMessage());

        verify(membroRepository, times(1))
                .findById(1L);
    }

    /**
     * Testa listagem de membros.
     */
    @Test
    @DisplayName("Deve listar membros")
    void deveListarMembros() {

        when(membroRepository.findAll())
                .thenReturn(List.of(membro));

        List<MembroRespostaDTO> resposta =
                membroService.listar();

        assertNotNull(resposta);
        assertEquals(1, resposta.size());
        assertEquals("José",
                resposta.get(0).getNome());

        verify(membroRepository, times(1))
                .findAll();
    }

    /**
     * Testa atualização de membro.
     */
    @Test
    @DisplayName("Deve atualizar membro com sucesso")
    void deveAtualizarMembroComSucesso() {

        when(membroRepository.findById(1L))
                .thenReturn(Optional.of(membro));

        when(membroRepository.save(any(Membro.class)))
                .thenReturn(membro);

        membroRequisicaoDTO.setNome("Carlos");

        MembroRespostaDTO resposta =
                membroService.atualizar(1L, membroRequisicaoDTO);

        assertNotNull(resposta);
        assertEquals("Carlos", resposta.getNome());

        verify(membroRepository, times(1))
                .findById(1L);

        verify(membroRepository, times(1))
                .save(any(Membro.class));
    }

    /**
     * Testa exceção ao atualizar membro inexistente.
     */
    @Test
    @DisplayName("Deve lançar exceção ao atualizar membro inexistente")
    void deveLancarExcecaoAoAtualizarMembroInexistente() {

        when(membroRepository.findById(1L))
                .thenReturn(Optional.empty());

        RecursoNaoEncontradoException excecao =
                assertThrows(
                        RecursoNaoEncontradoException.class,
                        () -> membroService.atualizar(1L,
                                membroRequisicaoDTO)
                );

        assertEquals("Membro não encontrado",
                excecao.getMessage());

        verify(membroRepository, times(1))
                .findById(1L);

        verify(membroRepository, never())
                .save(any(Membro.class));
    }

    /**
     * Testa exclusão de membro.
     */
    @Test
    @DisplayName("Deve deletar membro com sucesso")
    void deveDeletarMembroComSucesso() {

        when(membroRepository.findById(1L))
                .thenReturn(Optional.of(membro));

        doNothing().when(membroRepository)
                .delete(membro);

        membroService.deletar(1L);

        verify(membroRepository, times(1))
                .findById(1L);

        verify(membroRepository, times(1))
                .delete(membro);
    }

    /**
     * Testa exceção ao deletar membro inexistente.
     */
    @Test
    @DisplayName("Deve lançar exceção ao deletar membro inexistente")
    void deveLancarExcecaoAoDeletarMembroInexistente() {

        when(membroRepository.findById(1L))
                .thenReturn(Optional.empty());

        RecursoNaoEncontradoException excecao =
                assertThrows(
                        RecursoNaoEncontradoException.class,
                        () -> membroService.deletar(1L)
                );

        assertEquals("Membro não encontrado",
                excecao.getMessage());

        verify(membroRepository, times(1))
                .findById(1L);

        verify(membroRepository, never())
                .delete(any(Membro.class));
    }
}