package com.daniela.sistema_agendamento;

import com.daniela.sistema_agendamento.business.UsuarioService;
import com.daniela.sistema_agendamento.infrastructure.entities.Usuario;
import com.daniela.sistema_agendamento.infrastructure.repositories.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void deveCriptografarASenhaAoSalvar(){
        Usuario usuario = Usuario.builder()
                .email("ana@teste.com")
                .senha("teste-de-senha")
                .build();
        when(passwordEncoder.encode("teste-de-senha")).thenReturn(("senha-criptografada"));

        usuarioService.salvarUsuario(usuario);

        assertEquals("senha-criptografada", usuario.getSenha());
        verify(repository).saveAndFlush(usuario);
    }

}
