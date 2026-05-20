package com.crud.avaliacao.repository;

import com.crud.avaliacao.entity.Membro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembroRepository extends JpaRepository<Membro, Long> {
}
