package com.crud.avaliacao.service.impl;

import com.crud.avaliacao.dto.requisicao.MembroRequisicaoDTO;
import com.crud.avaliacao.dto.resposta.MembroRespostaDTO;
import com.crud.avaliacao.entity.Membro;
import com.crud.avaliacao.exception.RecursoNaoEncontradoException;
import com.crud.avaliacao.repository.MembroRepository;
import com.crud.avaliacao.service.MembroService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementação das regras de negócio
 * relacionadas aos membros.
 */
@Service
@RequiredArgsConstructor
public class MembroServiceImpl implements MembroService {

    /**
     * Repositório responsável pelo acesso
     * aos dados dos membros.
     */
    private final MembroRepository membroRepository;

    /**
     * Cria um novo membro.
     */
    @Override
    public MembroRespostaDTO criar(MembroRequisicaoDTO dto) {

        Membro membro = Membro.builder()
                .nome(dto.getNome())
                .atribuicao(dto.getAtribuicao())
                .build();

        Membro salvo = membroRepository.save(membro);

        return converterParaDTO(salvo);
    }

    /**
     * Busca membro por identificador.
     */
    @Override
    public MembroRespostaDTO buscarPorId(Long id) {

        Membro membro = membroRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Membro não encontrado"));

        return converterParaDTO(membro);
    }

    /**
     * Lista todos os membros.
     */
    @Override
    public List<MembroRespostaDTO> listar() {

        return membroRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    /**
     * Atualiza dados de um membro.
     */
    @Override
    public MembroRespostaDTO atualizar(Long id, MembroRequisicaoDTO dto) {

        Membro membro = membroRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Membro não encontrado"));

        membro.setNome(dto.getNome());
        membro.setAtribuicao(dto.getAtribuicao());

        Membro atualizado = membroRepository.save(membro);

        return converterParaDTO(atualizado);
    }

    /**
     * Remove membro do sistema.
     */
    @Override
    public void deletar(Long id) {

        Membro membro = membroRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Membro não encontrado"));

        membroRepository.delete(membro);
    }

    /**
     * Converte entidade em DTO.
     */
    private MembroRespostaDTO converterParaDTO(Membro membro) {

        return MembroRespostaDTO.builder()
                .id(membro.getId())
                .nome(membro.getNome())
                .atribuicao(membro.getAtribuicao())
                .build();
    }
}