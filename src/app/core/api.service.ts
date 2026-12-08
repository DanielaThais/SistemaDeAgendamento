import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { API_URL } from './api.config';
import { Agendamento, Profissional, Servico } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  servicos(): Observable<Servico[]> {
    return this.http.get<Servico[]>(`${API_URL}/servico/ativos`);
  }

  profissionais(): Observable<Profissional[]> {
    return this.http.get<Profissional[]>(`${API_URL}/profissional/ativos`);
  }

  meusAgendamentos(): Observable<Agendamento[]> {
    return this.http.get<Agendamento[]>(`${API_URL}/agendamento/meus`);
  }

  agendar(usuarioId: number, servicoId: number, profissionalId: number, inicioEm: string): Observable<void> {
    return this.http.post<void>(`${API_URL}/agendamento`, {
      usuario: { id: usuarioId },
      servico: { id: servicoId },
      profissional: { id: profissionalId },
      inicioEm,
    });
  }

  cancelar(id: number): Observable<void> {
    return this.http.patch<void>(`${API_URL}/agendamento/${id}/cancelar`, null);
  }
}
