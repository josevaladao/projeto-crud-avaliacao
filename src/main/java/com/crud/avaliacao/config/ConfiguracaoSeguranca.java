package com.crud.avaliacao.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;@Configuration

/**
 * Classe responsável pela configuração
 * de segurança da aplicação.
 *
 * Define:
 * - autenticação
 * - autorização
 * - rotas públicas
 * - usuário em memória
 */
public class ConfiguracaoSeguranca {

    /**
     * Cria usuário em memória.
     *
     * Usuário:
     * admin
     *
     * Senha:
     * 123456
     */
    @Bean
    public InMemoryUserDetailsManager userDetailsService() {

        UserDetails usuario = User.withUsername("admin")
                .password("{noop}123456")
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(usuario);
    }

    /**
     * Configura a cadeia de filtros de segurança da aplicação.
     *
     * Regras aplicadas:
     *
     * - Desabilita proteção CSRF para facilitar testes via Postman
     *
     * - Libera acesso público para:
     *      • Swagger UI
     *      • Documentação OpenAPI
     *
     * - Exige autenticação para qualquer outro endpoint da aplicação.
     *
     * - Utiliza autenticação HTTP Basic com usuário e senha em memória.
     *
     *
     * @param http objeto de configuração de segurança do Spring Security
     * @return cadeia de filtros de segurança configurada
     * @throws Exception exceção lançada durante configuração da segurança
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
