package com.crud.avaliacao.repository;

import com.crud.avaliacao.entity.ProjetoCrud;
import com.crud.avaliacao.enums.StatusProjeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProjetoCrudRepository extends JpaRepository<ProjetoCrud, Long>, JpaSpecificationExecutor<ProjetoCrud> {

    List<ProjetoCrud> findByStatus(StatusProjeto status);
    /**
     * Conta quantos projetos ativos um membro possui.
     *
     * Projetos encerrados e cancelados não entram na contagem.
     */
    @Query("""
            SELECT COUNT(p)
            FROM ProjetoCrud p
            JOIN p.membros m
            WHERE m.id = :membroId
            AND p.status NOT IN (
                com.crud.avaliacao.enums.StatusProjeto.ENCERRADO,
                com.crud.avaliacao.enums.StatusProjeto.CANCELADO
            )
            """)
    Long contarProjetosAtivosPorMembro(Long membroId);
}