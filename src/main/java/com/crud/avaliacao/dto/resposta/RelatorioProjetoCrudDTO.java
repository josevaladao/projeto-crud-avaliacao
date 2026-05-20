package com.crud.avaliacao.dto.resposta;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DTO responsável pelo retorno
 * do relatório resumido do Projeto Crud.
 */
@Getter
@Builder
public class RelatorioProjetoCrudDTO {

    /**
     * Quantidade de projetos agrupados por status.
     */
    private Map<String, Long> quantidadeProjetosPorStatus;

    /**
     * Soma do orçamento agrupado por status.
     */
    private Map<String, BigDecimal> totalOrcadoPorStatus;

    /**
     * Média de duração dos projetos encerrados.
     */
    private Double mediaDuracaoProjetosEncerrados;

    /**
     * Quantidade de membros únicos alocados.
     */
    private Long totalMembrosUnicosAlocados;
}
