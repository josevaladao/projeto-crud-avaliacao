package com.crud.avaliacao.service;

import com.crud.avaliacao.dto.requisicao.ProjetoRequisicaoDTO;
import com.crud.avaliacao.dto.resposta.ProjetoRespostaDTO;
import com.crud.avaliacao.dto.resposta.RelatorioProjetoCrudDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface responsável pelas regras
 * de negócio relacionadas ao CRUD do Projetos.
 */

public interface ProjetoCrudService {

    ProjetoRespostaDTO criar(ProjetoRequisicaoDTO dto);

    ProjetoRespostaDTO buscarPorId(Long id);

    Page<ProjetoRespostaDTO> listar(Pageable pageable);

    ProjetoRespostaDTO atualizar(Long id, ProjetoRequisicaoDTO dto);

    void deletar(Long id);

    RelatorioProjetoCrudDTO gerarRelatorio();
}
