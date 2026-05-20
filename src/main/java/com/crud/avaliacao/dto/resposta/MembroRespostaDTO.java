package com.crud.avaliacao.dto.resposta;

import com.crud.avaliacao.enums.AtribuicaoMembro;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO responsável por retornar
 * os dados de um membro.
 */
@Getter
@Setter
@Builder
public class MembroRespostaDTO {

    private Long id;

    private String nome;

    private AtribuicaoMembro atribuicao;
}