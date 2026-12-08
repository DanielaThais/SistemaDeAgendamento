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
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;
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
                .cors(cors -> cors.configurationSource(configuracaoCors()))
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

    // Libera o navegador para chamar a API a partir do Angular em desenvolvimento.
    private CorsConfigurationSource configuracaoCors() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of("http://localhost:4200"));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/**", cors);
        return fonte;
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