package com.crud.avaliacao.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes da configuração de segurança.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ConfiguracaoSegurancaTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * Verifica se endpoint protegido
     * exige autenticação.
     */
    @Test
    void deveExigirAutenticacao() throws Exception {

        mockMvc.perform(get("/projetos"))
                .andExpect(status().isUnauthorized());
    }
}
