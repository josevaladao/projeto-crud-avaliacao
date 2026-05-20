package com.crud.avaliacao.controlller;

import com.crud.avaliacao.dto.requisicao.MembroRequisicaoDTO;
import com.crud.avaliacao.dto.resposta.MembroRespostaDTO;
import com.crud.avaliacao.service.MembroService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelos endpoints
 * relacionados aos membros.
 */
@RestController
@RequestMapping("/membros")
@RequiredArgsConstructor
public class MembroController {

    /**
     * Serviço responsável pelas regras
     * de negócio dos membros.
     */
    private final MembroService membroService;

    /**
     * Cria um novo membro.
     */
    @PostMapping
    public ResponseEntity<MembroRespostaDTO> criar(
            @RequestBody MembroRequisicaoDTO dto
    ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(membroService.criar(dto));
    }

    /**
     * Busca membro por ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<MembroRespostaDTO> buscarPorId(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(membroService.buscarPorId(id));
    }

    /**
     * Lista todos os membros.
     */
    @GetMapping
    public ResponseEntity<List<MembroRespostaDTO>> listar() {

        return ResponseEntity.ok(membroService.listar());
    }

    /**
     * Atualiza um membro.
     */
    @PutMapping("/{id}")
    public ResponseEntity<MembroRespostaDTO> atualizar(
            @PathVariable Long id,
            @RequestBody MembroRequisicaoDTO dto
    ) {

        return ResponseEntity.ok(
                membroService.atualizar(id, dto)
        );
    }

    /**
     * Remove um membro.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {

        membroService.deletar(id);

        return ResponseEntity.noContent().build();
    }
}