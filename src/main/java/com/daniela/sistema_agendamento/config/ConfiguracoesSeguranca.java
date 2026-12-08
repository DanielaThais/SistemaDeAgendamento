package com.daniela.sistema_agendamento.config;

import com.daniela.sistema_agendamento.business.UsuarioService;
import com.daniela.sistema_agendamento.security.FiltroAutenticacaoJWT;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class ConfiguracoesSeguranca {

    private final FiltroAutenticacaoJWT filtroAutenticacaoJWT;

    public ConfiguracoesSeguranca (FiltroAutenticacaoJWT filtroAutenticacaoJWT){
        this.filtroAutenticacaoJWT = filtroAutenticacaoJWT;
    }

    @Bean
    public SecurityFilterChain configurarSeguranca(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                // A API usa JWT: nenhuma sessão é guardada no servidor.
                .sessionManagement(sessao -> sessao
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // Sem autenticação ou com credenciais inválidas, responde 401.
                .exceptionHandling(erros -> erros
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/usuario", "/usuario/login").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        filtroAutenticacaoJWT,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            UsuarioService usuarioService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provedor = new DaoAuthenticationProvider(usuarioService);
        provedor.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provedor);
    }

}