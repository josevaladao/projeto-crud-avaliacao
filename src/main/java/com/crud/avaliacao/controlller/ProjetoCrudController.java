package com.crud.avaliacao.controlller;

import com.crud.avaliacao.dto.requisicao.ProjetoRequisicaoDTO;
import com.crud.avaliacao.dto.resposta.ProjetoRespostaDTO;
import com.crud.avaliacao.dto.resposta.RelatorioProjetoCrudDTO;
import com.crud.avaliacao.service.ProjetoCrudService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Classe responsável por expor os endpoints REST
 * relacionados aos projetos.
 *
 * Atua como camada Controller da arquitetura MVC.
 *
 * Recebe requisições HTTP e delega
 * as regras de negócio para o service.
 */

@RestController
@RequestMapping("/projetos")
@RequiredArgsConstructor
public class ProjetoCrudController {
    /**
     * Serviço responsável pelas regras de negócio.
     */
    private final ProjetoCrudService projetoServico;

    /**
     * Endpoint responsável pela criação de projetos.
     *
     * POST /projetos
     */
    @PostMapping
    public ResponseEntity<ProjetoRespostaDTO> criar(@RequestBody @Valid ProjetoRequisicaoDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projetoServico.criar(dto));
    }

    /**
     * Endpoint responsável pela busca de projetos pelo id.
     *
     * GET /projetos/id
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProjetoRespostaDTO> buscarPorId(@PathVariable Long id) {

        return ResponseEntity.ok(projetoServico.buscarPorId(id));
    }

    /**
     * Endpoint responsável pela Listagem de projetos.
     *
     * GET /projetos
     */
    @GetMapping
    public ResponseEntity<Page<ProjetoRespostaDTO>> listar(Pageable pageable) {

        return ResponseEntity.ok(projetoServico.listar(pageable));
    }

    /**
     * Endpoint responsável pela atualização de projetos.
     *
     * POST /projetos/id
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProjetoRespostaDTO> atualizar(
            @PathVariable Long id,
            @RequestBody ProjetoRequisicaoDTO dto
    ) {

        return ResponseEntity.ok(projetoServico.atualizar(id, dto));
    }

    /**
     * Endpoint responsável pela criação de projetos.
     *
     * DELETE /projetos/id
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {

        projetoServico.deletar(id);

        return ResponseEntity.noContent().build();
    }
    /**
     * Endpoint responsável pelo relatório
     * resumido do projeto Crud.
     */
    @GetMapping("/relatorio")
    public ResponseEntity<RelatorioProjetoCrudDTO> relatorio() {

        return ResponseEntity.ok(
                projetoServico.gerarRelatorio()
        );
    }
}

