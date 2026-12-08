package com.daniela.sistema_agendamento.controller;

import com.daniela.sistema_agendamento.business.AgendamentoService;
import com.daniela.sistema_agendamento.dto.AgendamentoDTO;
import com.daniela.sistema_agendamento.dto.AgendamentoRespostaDTO;
import com.daniela.sistema_agendamento.infrastructure.entities.Agendamento;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/agendamento")
@RequiredArgsConstructor
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    @PostMapping()
    public ResponseEntity<Void> salvarAgendamento(@RequestBody AgendamentoDTO agendamentoDTO){
        Agendamento agendamento = Agendamento.builder()
                .inicioEm(agendamentoDTO.inicioEm())
                .profissional(agendamentoDTO.profissional())
                .servico(agendamentoDTO.servico())
                .status(agendamentoDTO.status())
                .usuario(agendamentoDTO.usuario())
                .build();

        agendamentoService.salvarAgendamento(agendamento);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public  ResponseEntity<Agendamento> buscarAgendamento(@RequestParam Integer id){
        return ResponseEntity.ok(agendamentoService.buscarAgendamento(id));
    }

    @DeleteMapping
    public ResponseEntity<Void> deletarAgendamento(@RequestParam Integer id){
        agendamentoService.deletarAgendamento(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping
    public ResponseEntity<Void> atualizarProfissional(@RequestParam Integer id, @RequestBody AgendamentoDTO agendamentoDTO){
            Agendamento agendamento = Agendamento.builder()
                    .inicioEm(agendamentoDTO.inicioEm())
                    .terminoEm(agendamentoDTO.terminoEm())
                    .profissional(agendamentoDTO.profissional())
                    .servico(agendamentoDTO.servico())
                    .status(agendamentoDTO.status())
                    .usuario(agendamentoDTO.usuario())
                    .build();

            agendamentoService.atualizarAgendamento(id, agendamento);
            return  ResponseEntity.ok().build();
    }

    @PatchMapping("{id}/cancelar")
    public ResponseEntity<Void> cancelarAgendamento(@PathVariable Integer id){
        agendamentoService.cancelarAgendamento(id);

        return ResponseEntity.noContent().build();
    }

    // O e-mail vem do token, então cada um só enxerga os próprios agendamentos.
    @GetMapping("/meus")
    public ResponseEntity<List<AgendamentoRespostaDTO>> listarMeusAgendamentos(
            @AuthenticationPrincipal UserDetails logado){
        return ResponseEntity.ok(agendamentoService.listarAgendamentosDoUsuario(logado.getUsername()).stream()
                .map(AgendamentoRespostaDTO::de)
                .toList());
    }
}
