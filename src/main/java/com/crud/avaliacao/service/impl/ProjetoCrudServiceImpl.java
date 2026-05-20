package com.crud.avaliacao.service.impl;

import com.crud.avaliacao.dto.requisicao.ProjetoRequisicaoDTO;
import com.crud.avaliacao.dto.resposta.ProjetoRespostaDTO;
import com.crud.avaliacao.entity.Membro;
import com.crud.avaliacao.entity.ProjetoCrud;
import com.crud.avaliacao.enums.AtribuicaoMembro;
import com.crud.avaliacao.enums.ClassificacaoRisco;
import com.crud.avaliacao.enums.StatusProjeto;
import com.crud.avaliacao.exception.RecursoNaoEncontradoException;
import com.crud.avaliacao.exception.RegraNegocioException;
import com.crud.avaliacao.repository.MembroRepository;
import com.crud.avaliacao.repository.ProjetoCrudRepository;
import com.crud.avaliacao.service.ProjetoCrudService;
import com.crud.avaliacao.dto.resposta.RelatorioProjetoCrudDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Implementação das regras de negócio
 * relacionadas aos projetos.
 */

@Service
@RequiredArgsConstructor
public class ProjetoCrudServiceImpl implements ProjetoCrudService {

    private final ProjetoCrudRepository projetoRepositorio;
    private final MembroRepository membroRepository;

    @Override
    public ProjetoRespostaDTO criar(ProjetoRequisicaoDTO dto) {

        Membro gerente = membroRepository.findById(dto.getGerenteResponsavelId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Gerente não encontrado"));

        List<Membro> membros = membroRepository.findAllById(dto.getMembrosIds());

        validarMembros(membros);

        ProjetoCrud projeto = ProjetoCrud.builder()
                .nome(dto.getNome())
                .dataInicio(dto.getDataInicio())
                .previsaoTermino(dto.getPrevisaoTermino())
                .dataRealTermino(dto.getDataRealTermino())
                .orcamentoTotal(dto.getOrcamentoTotal())
                .descricao(dto.getDescricao())
                .gerenteResponsavel(gerente)
                .status(StatusProjeto.EM_ANALISE)
                .membros(membros)
                .build();

        projeto.setClassificacaoRisco(calcularRisco(projeto));

        ProjetoCrud salvo = projetoRepositorio.save(projeto);

        return converterParaDTO(salvo);
    }

    @Override
    public ProjetoRespostaDTO buscarPorId(Long id) {

        ProjetoCrud projeto = projetoRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado"));

        return converterParaDTO(projeto);
    }

    @Override
    public Page<ProjetoRespostaDTO> listar(Pageable pageable) {

        return projetoRepositorio.findAll(pageable)
                .map(this::converterParaDTO);
    }

    @Override
    public ProjetoRespostaDTO atualizar(Long id, ProjetoRequisicaoDTO dto) {

        ProjetoCrud projeto = projetoRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado"));

        projeto.setNome(dto.getNome());
        projeto.setDescricao(dto.getDescricao());
        projeto.setOrcamentoTotal(dto.getOrcamentoTotal());
        projeto.setDataInicio(dto.getDataInicio());
        projeto.setPrevisaoTermino(dto.getPrevisaoTermino());
        projeto.setDataRealTermino(dto.getDataRealTermino());

        projeto.setClassificacaoRisco(calcularRisco(projeto));

        ProjetoCrud atualizado = projetoRepositorio.save(projeto);

        return converterParaDTO(atualizado);
    }

    @Override
    public void deletar(Long id) {

        ProjetoCrud projeto = projetoRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado"));

        if (projeto.getStatus() == StatusProjeto.INICIADO
                || projeto.getStatus() == StatusProjeto.EM_ANDAMENTO
                || projeto.getStatus() == StatusProjeto.ENCERRADO) {

            throw new RegraNegocioException("Projeto não pode ser excluído");
        }

        projetoRepositorio.delete(projeto);
    }

    /**
     * Valida regras de negócio relacionadas
     * à associação de membros nos projetos.
     */
    private void validarMembros(List<Membro> membros) {

        /*
         * Regra:
         * Projeto deve possuir entre
         * 1 e 10 membros.
         */
        if (membros.size() < 1 || membros.size() > 10) {
            throw new RegraNegocioException("Projeto deve possuir entre 1 e 10 membros");
        }

        boolean possuiMembroInvalido = membros.stream()
                .anyMatch(membro -> membro.getAtribuicao() != AtribuicaoMembro.FUNCIONARIO);

        if (possuiMembroInvalido) {
            throw new RegraNegocioException("Apenas funcionários podem ser alocados");
        }
        /*
         * Regra:
         * Um membro não pode participar
         * de mais de 3 projetos ativos.
         */
        for (Membro membro : membros) {

            Long quantidadeProjetos =
                    projetoRepositorio.contarProjetosAtivosPorMembro(
                            membro.getId()
                    );

            if (quantidadeProjetos >= 3) {

                throw new RegraNegocioException(
                        "Membro "
                                + membro.getNome()
                                + " já participa de 3 projetos ativos"
                );
            }
        }
    }

    private ClassificacaoRisco calcularRisco(ProjetoCrud projeto) {

        BigDecimal valor = projeto.getOrcamentoTotal();

        int meses = Period.between(
                projeto.getDataInicio(),
                projeto.getPrevisaoTermino()
        ).getMonths();

        if (valor.compareTo(new BigDecimal("100000")) <= 0 && meses <= 3) {
            return ClassificacaoRisco.BAIXO_RISCO;
        }

        if ((valor.compareTo(new BigDecimal("100001")) >= 0
                && valor.compareTo(new BigDecimal("500000")) <= 0)
                || (meses > 3 && meses <= 6)) {

            return ClassificacaoRisco.MEDIO_RISCO;
        }

        return ClassificacaoRisco.ALTO_RISCO;
    }

    private ProjetoRespostaDTO converterParaDTO(ProjetoCrud projeto) {

        return ProjetoRespostaDTO.builder()
                .id(projeto.getId())
                .nome(projeto.getNome())
                .descricao(projeto.getDescricao())
                .dataInicio(projeto.getDataInicio())
                .previsaoTermino(projeto.getPrevisaoTermino())
                .dataRealTermino(projeto.getDataRealTermino())
                .orcamentoTotal(projeto.getOrcamentoTotal())
                .status(projeto.getStatus())
                .classificacaoRisco(projeto.getClassificacaoRisco())
                .gerenteResponsavel(projeto.getGerenteResponsavel().getNome())
                .membros(projeto.getMembros()
                        .stream()
                        .map(Membro::getNome)
                        .collect(Collectors.toList()))
                .build();
    }

    /**
     * Gera relatório resumido do portfólio.
     */
    @Override
    public RelatorioProjetoCrudDTO gerarRelatorio() {

        List<ProjetoCrud> projetos = projetoRepositorio.findAll();

        /*
         * Quantidade de projetos por status.
         */
        Map<String, Long> quantidadePorStatus = new HashMap<>();

        /*
         * Total orçado agrupado por status.
         */
        Map<String, BigDecimal> totalOrcadoPorStatus = new HashMap<>();

        /*
         * Controle da média de duração.
         */
        double somaDuracao = 0;
        long quantidadeEncerrados = 0;

        /*
         * Controle de membros únicos.
         */
        Set<Long> membrosUnicos = new java.util.HashSet<>();

        for (ProjetoCrud projeto : projetos) {

            String status = projeto.getStatus().name();

            /*
             * Soma quantidade por status.
             */
            quantidadePorStatus.put(
                    status,
                    quantidadePorStatus.getOrDefault(status, 0L) + 1
            );

            /*
             * Soma orçamento por status.
             */
            totalOrcadoPorStatus.put(
                    status,
                    totalOrcadoPorStatus.getOrDefault(
                            status,
                            BigDecimal.ZERO
                    ).add(projeto.getOrcamentoTotal())
            );

            /*
             * Calcula média de duração
             * apenas para projetos encerrados.
             */
            if (projeto.getStatus() == StatusProjeto.ENCERRADO
                    && projeto.getDataRealTermino() != null) {

                long dias = ChronoUnit.DAYS.between(
                        projeto.getDataInicio(),
                        projeto.getDataRealTermino()
                );

                somaDuracao += dias;
                quantidadeEncerrados++;
            }

            /*
             * Adiciona membros únicos.
             */
            projeto.getMembros()
                    .forEach(membro -> membrosUnicos.add(membro.getId()));
        }

        double mediaDuracao = quantidadeEncerrados == 0
                ? 0
                : somaDuracao / quantidadeEncerrados;

        return RelatorioProjetoCrudDTO.builder()
                .quantidadeProjetosPorStatus(quantidadePorStatus)
                .totalOrcadoPorStatus(totalOrcadoPorStatus)
                .mediaDuracaoProjetosEncerrados(mediaDuracao)
                .totalMembrosUnicosAlocados(
                        (long) membrosUnicos.size()
                )
                .build();
    }
}
