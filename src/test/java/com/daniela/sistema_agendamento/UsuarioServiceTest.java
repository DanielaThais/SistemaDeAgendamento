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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;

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

    @Test
    void deveManterASenhaQuandoNaoForInformada(){
        Usuario existente = Usuario.builder().id(1).senha("hash-antigo").build();
        when(repository.findById(1)).thenReturn(Optional.of(existente));

        usuarioService.atualizarUsuarioPorId(1, Usuario.builder().nome("Aninha").build());

        ArgumentCaptor<Usuario> salvo = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).saveAndFlush(salvo.capture());
        assertEquals("hash-antigo", salvo.getValue().getSenha());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void naoDeveAtualizarUsuarioInexistente(){
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> usuarioService.atualizarUsuarioPorId(99, new Usuario()));

        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void deveCarregarUsuarioPeloEmail(){
        Usuario usuario = Usuario.builder().email("ana@teste.com").senha("hash").build();
        when(repository.findByEmail("ana@teste.com")).thenReturn(Optional.of(usuario));

        UserDetails detalhes = usuarioService.loadUserByUsername("ana@teste.com");

        assertEquals("ana@teste.com", detalhes.getUsername());
        assertEquals("hash", detalhes.getPassword());
    }

    @Test
    void deveLancarErroQuandoEmailNaoExiste(){
        when(repository.findByEmail("x@teste.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> usuarioService.loadUserByUsername("x@teste.com"));
    }
}
