package com.crud.avaliacao.service;

import com.crud.avaliacao.dto.requisicao.MembroRequisicaoDTO;
import com.crud.avaliacao.dto.resposta.MembroRespostaDTO;

import java.util.List;

/**
 * Interface responsável pelas regras
 * de negócio relacionadas ao CRUD dos membros.
 */
public interface MembroService {


    MembroRespostaDTO criar(MembroRequisicaoDTO dto);

    MembroRespostaDTO buscarPorId(Long id);

    List<MembroRespostaDTO> listar();

    MembroRespostaDTO atualizar(Long id, MembroRequisicaoDTO dto);

    void deletar(Long id);
}