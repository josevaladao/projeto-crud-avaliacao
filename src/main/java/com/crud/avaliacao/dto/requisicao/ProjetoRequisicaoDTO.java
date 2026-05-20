package com.crud.avaliacao.dto.requisicao;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO responsável por receber os dados
 * de criação e atualização de projetos.
 */

@Getter
@Setter
public class ProjetoRequisicaoDTO {

    private String nome;
    private LocalDate dataInicio;
    private LocalDate previsaoTermino;
    private LocalDate dataRealTermino;
    private BigDecimal orcamentoTotal;
    private String descricao;
    private Long gerenteResponsavelId;
    private List<Long> membrosIds;
}