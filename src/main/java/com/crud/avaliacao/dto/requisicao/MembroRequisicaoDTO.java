package com.crud.avaliacao.dto.requisicao;

import com.crud.avaliacao.enums.AtribuicaoMembro;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO responsável por receber os dados
 * de criação e atualização de membros.
 */
@Getter
@Setter
public class MembroRequisicaoDTO {

    /**
     * Nome do membro.
     */
    private String nome;

    /**
     * Cargo/atribuição do membro.
     */
    private AtribuicaoMembro atribuicao;
}