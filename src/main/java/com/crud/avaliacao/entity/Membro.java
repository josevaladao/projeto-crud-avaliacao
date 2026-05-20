package com.crud.avaliacao.entity;

import com.crud.avaliacao.enums.AtribuicaoMembro;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidade responsável por representar um membro do sistema.
 *
 * Um membro pode:
 * - ser gerente
 * - ser funcionário
 * - ser terceirizado
 *
 * Os membros podem ser associados aos projetos.
 */
@Entity
@Table(name = "membros")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Membro {

    /**
     * Identificador único do membro.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    /**
     * Tipo de atribuição/cargo do membro.
     */
    @Enumerated(EnumType.STRING)
    private AtribuicaoMembro atribuicao;
}