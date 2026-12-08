package com.daniela.sistema_agendamento.dto;

import com.daniela.sistema_agendamento.infrastructure.entities.Profissional;

public record ProfissionalRespostaDTO(Integer id, String nome) {

    public static ProfissionalRespostaDTO de(Profissional profissional) {
        return new ProfissionalRespostaDTO(
                profissional.getId(),
                profissional.getUsuario().getNome()
        );
    }
}
