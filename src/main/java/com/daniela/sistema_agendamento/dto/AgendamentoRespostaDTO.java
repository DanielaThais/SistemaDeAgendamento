package com.daniela.sistema_agendamento.dto;

import com.daniela.sistema_agendamento.config.StatusAgendamento;
import com.daniela.sistema_agendamento.infrastructure.entities.Agendamento;

import java.time.LocalDateTime;

public record AgendamentoRespostaDTO(Integer id, String servico, String profissional,
                                     LocalDateTime inicioEm, LocalDateTime previsaoTermino,
                                     StatusAgendamento status) {

    public static AgendamentoRespostaDTO de(Agendamento agendamento) {
        return new AgendamentoRespostaDTO(
                agendamento.getId(),
                agendamento.getServico().getNome(),
                agendamento.getProfissional().getUsuario().getNome(),
                agendamento.getInicioEm(),
                agendamento.getPrevisaoTermino(),
                agendamento.getStatus()
        );
    }
}
