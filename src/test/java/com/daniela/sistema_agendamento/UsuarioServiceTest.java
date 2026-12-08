package com.daniela.sistema_agendamento;

import com.daniela.sistema_agendamento.business.UsuarioService;
import com.daniela.sistema_agendamento.infrastructure.entities.Usuario;
import com.daniela.sistema_agendamento.infrastructure.repositories.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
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

    //Testa criptografia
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

    //Testa troca de senha
    @Test
    void deveCriptografarASenhaAoAtualizar(){
        Usuario existente = Usuario.builder()
                .id(1)
                .email("ana@teste.com")
                .senha("senha-criptografada")
                .build();
        when(repository.findById(1)).thenReturn(Optional.of(existente));
        when(passwordEncoder.encode("senha-atual")).thenReturn("hash-novo");

        usuarioService.atualizarUsuarioPorId(1, Usuario.builder().senha("senha-atual").build());

        ArgumentCaptor<Usuario> salvo = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).saveAndFlush(salvo.capture());
        assertEquals("hash-novo", salvo.getValue().getSenha());
    }
}
