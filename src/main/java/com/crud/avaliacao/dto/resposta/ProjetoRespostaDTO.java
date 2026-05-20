package com.crud.avaliacao.dto.resposta;

import com.crud.avaliacao.enums.ClassificacaoRisco;
import com.crud.avaliacao.enums.StatusProjeto;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO responsável por retornar
 * os dados de um projeto.
 */

@Getter
@Setter
@Builder
public class ProjetoRespostaDTO {

    private Long id;
    private String nome;
    private LocalDate dataInicio;
    private LocalDate previsaoTermino;
    private LocalDate dataRealTermino;
    private BigDecimal orcamentoTotal;
    private String descricao;
    private String gerenteResponsavel;
    private StatusProjeto status;
    private ClassificacaoRisco classificacaoRisco;
    private List<String> membros;
}