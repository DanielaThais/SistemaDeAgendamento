package com.daniela.sistema_agendamento;

import com.daniela.sistema_agendamento.business.AgendamentoService;
import com.daniela.sistema_agendamento.config.StatusAgendamento;
import com.daniela.sistema_agendamento.infrastructure.entities.Agendamento;
import com.daniela.sistema_agendamento.infrastructure.entities.Profissional;
import com.daniela.sistema_agendamento.infrastructure.entities.Servico;
import com.daniela.sistema_agendamento.infrastructure.repositories.AgendamentoRepository;
import com.daniela.sistema_agendamento.infrastructure.repositories.ServicoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgendamentoServiceTest {

    @Mock
    private AgendamentoRepository repository;

    @Mock
    private ServicoRepository servicoRepository;

    @InjectMocks
    private AgendamentoService agendamentoService;

    private final LocalDateTime inicio = LocalDateTime.of(2027, 1, 10, 14, 0);

    private Agendamento novoAgendamento(){
        return Agendamento.builder()
                .profissional(Profissional.builder().id(1).build())
                .servico(Servico.builder().id(1).build())
                .inicioEm(inicio)
                .build();
    }

    private void prepararBanco(boolean horarioOcupado){
        Servico corte = Servico.builder().id(1).duracaoMinutos(30).build();
        when(servicoRepository.findById(1)).thenReturn(Optional.of(corte));
        when(repository.existsByProfissionalIdAndStatusAndInicioEmLessThanAndPrevisaoTerminoGreaterThan(
                1, StatusAgendamento.CONFIRMADO, inicio.plusMinutes(30), inicio))
                .thenReturn(horarioOcupado);
    }

    @Test
    void deveCalcularOTerminoESalvar(){
        prepararBanco(false);
        Agendamento agendamento = novoAgendamento();

        agendamentoService.salvarAgendamento(agendamento);

        assertEquals(inicio.plusMinutes(30), agendamento.getPrevisaoTermino());
        verify(repository).saveAndFlush(agendamento);
    }

    @Test
    void deveSalvarComoConfirmadoMesmoSemStatus(){
        prepararBanco(false);
        Agendamento agendamento = novoAgendamento();

        agendamentoService.salvarAgendamento(agendamento);

        assertEquals(StatusAgendamento.CONFIRMADO, agendamento.getStatus());
    }

    @Test
    void naoDeveSalvarEmHorarioOcupado(){
        prepararBanco(true);

        assertThrows(RuntimeException.class,
                () -> agendamentoService.salvarAgendamento(novoAgendamento()));

        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void deveCancelarSemExcluir(){
        Agendamento agendamento = Agendamento.builder().id(1).status(StatusAgendamento.CONFIRMADO).build();
        when(repository.findById(1)).thenReturn(Optional.of(agendamento));

        agendamentoService.cancelarAgendamento(1);

        assertEquals(StatusAgendamento.CANCELADO, agendamento.getStatus());
        verify(repository).saveAndFlush(agendamento);
        verify(repository, never()).deleteById(any());
    }
}
