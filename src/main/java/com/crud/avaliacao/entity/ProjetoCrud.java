package com.crud.avaliacao.entity;

import com.crud.avaliacao.enums.ClassificacaoRisco;
import com.crud.avaliacao.enums.StatusProjeto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade responsável por representar um projeto dentro do sistema.
 *
 * Esta classe contém todas as informações necessárias para o
 * gerenciamento do ciclo de vida de um projeto:
 *
 * - dados básicos
 * - orçamento
 * - datas
 * - gerente responsável
 * - classificação de risco
 * - status atual
 * - membros associados
 *
 * A entidade é persistida na tabela "projetos".
 */
@Entity
@Table(name = "projetos")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetoCrud {

    /**
     * Identificador único do projeto.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private LocalDate dataInicio;

    @Column(nullable = false)
    private LocalDate previsaoTermino;

    private LocalDate dataRealTermino;

    @Column(nullable = false)
    private BigDecimal orcamentoTotal;

    @Column(length = 1000)
    private String descricao;

    /**
     * Gerente responsável pelo projeto.
     *
     * Relacionamento ManyToOne:
     * vários projetos podem possuir o mesmo gerente.
     */
    @ManyToOne
    @JoinColumn(name = "gerente_id")
    private Membro gerenteResponsavel;

    /**
     * Status atual do projeto.
     *
     * O EnumType.STRING salva o nome textual do enum no banco.
     */
    @Enumerated(EnumType.STRING)
    private StatusProjeto status;

    /**
     * Classificação de risco calculada dinamicamente.
     */
    @Enumerated(EnumType.STRING)
    private ClassificacaoRisco classificacaoRisco;

    /**
     * Lista de membros associados ao projeto.
     *
     * Relacionamento ManyToMany:
     * um projeto pode ter vários membros e
     * um membro pode participar de vários projetos.
     */
    @ManyToMany
    @JoinTable(
            name = "projeto_membros",
            joinColumns = @JoinColumn(name = "projeto_id"),
            inverseJoinColumns = @JoinColumn(name = "membro_id")
    )
    private List<Membro> membros = new ArrayList<>();
}