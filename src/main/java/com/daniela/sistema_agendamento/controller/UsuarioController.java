package com.daniela.sistema_agendamento.controller;

import com.daniela.sistema_agendamento.business.UsuarioService;
import com.daniela.sistema_agendamento.dto.LoginDTO;
import com.daniela.sistema_agendamento.dto.UsuarioDTO;
import com.daniela.sistema_agendamento.infrastructure.entities.Usuario;
import com.daniela.sistema_agendamento.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuario")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    @PostMapping()
    public ResponseEntity<Void> salvarUsuario(@RequestBody UsuarioDTO usuarioDTO){
        Usuario usuario = Usuario.builder()
                .email(usuarioDTO.email())
                .nome(usuarioDTO.nome())
                .telefone(usuarioDTO.telefone())
                .senha(usuarioDTO.senha())
                .build();

        usuarioService.salvarUsuario(usuario);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginDTO loginDTO) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDTO.email(),
                        loginDTO.senha()
                )
        );

        String token = tokenService.gerarToken(loginDTO.email());

        return ResponseEntity.ok(token);
    }

    @GetMapping
    public  ResponseEntity<Usuario> buscarUsuarioPorEmail(@RequestParam String email,
                                                          @AuthenticationPrincipal UserDetails logado){
        verificarPropriaConta(email, logado);
        return ResponseEntity.ok(usuarioService.buscarUsuarioPorEmail(email));
    }

    @DeleteMapping
    public ResponseEntity<Void> deletarUsuarioPorEmail(@RequestParam String email,
                                                       @AuthenticationPrincipal UserDetails logado){
        verificarPropriaConta(email, logado);
        usuarioService.deletarUsuarioPorEmail(email);
        return ResponseEntity.ok().build();
    }

    @PutMapping
    public ResponseEntity<Void> atualizarUsuarioPorId(@RequestParam Integer id, @RequestBody Usuario usuario,
                                                      @AuthenticationPrincipal UserDetails logado){
            Usuario usuarioLogado = usuarioService.buscarUsuarioPorEmail(logado.getUsername());
            if (!usuarioLogado.getId().equals(id)) {
                throw new AccessDeniedException("Você só pode alterar a própria conta");
            }
            usuarioService.atualizarUsuarioPorId(id, usuario);
            return ResponseEntity.ok().build();
    }

    private void verificarPropriaConta(String email, UserDetails logado) {
        if (!logado.getUsername().equals(email)) {
            throw new AccessDeniedException("Você só pode acessar a própria conta");
        }
    }
}
