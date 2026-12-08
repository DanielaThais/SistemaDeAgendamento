package com.daniela.sistema_agendamento;

import com.daniela.sistema_agendamento.business.UsuarioService;
import com.daniela.sistema_agendamento.controller.UsuarioController;
import com.daniela.sistema_agendamento.dto.LoginDTO;
import com.daniela.sistema_agendamento.infrastructure.entities.Usuario;
import com.daniela.sistema_agendamento.security.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private UsuarioController controller;

    private final UserDetails ana = User.withUsername("ana@teste.com")
            .password("hash")
            .roles("USER")
            .build();

    @Test
    void deveExcluirAPropriaConta(){
        controller.deletarUsuarioPorEmail("ana@teste.com", ana);

        verify(usuarioService).deletarUsuarioPorEmail("ana@teste.com");
    }

    @Test
    void naoDeveExcluirContaDeOutroUsuario(){
        assertThrows(AccessDeniedException.class,
                () -> controller.deletarUsuarioPorEmail("bia@teste.com", ana));

        verify(usuarioService, never()).deletarUsuarioPorEmail(any());
    }

    @Test
    void naoDeveAlterarContaDeOutroUsuario(){
        when(usuarioService.buscarUsuarioPorEmail("ana@teste.com"))
                .thenReturn(Usuario.builder().id(1).build());

        assertThrows(AccessDeniedException.class,
                () -> controller.atualizarUsuarioPorId(2, new Usuario(), ana));

        verify(usuarioService, never()).atualizarUsuarioPorId(any(), any());
    }

    @Test
    void naoDeveGerarTokenComSenhaErrada(){
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Senha inválida"));

        assertThrows(BadCredentialsException.class,
                () -> controller.login(new LoginDTO("ana@teste.com", "errada")));

        verify(tokenService, never()).gerarToken(any());
    }
}
