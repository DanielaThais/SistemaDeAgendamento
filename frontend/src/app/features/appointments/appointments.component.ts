import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';

import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { Agendamento } from '../../core/models';
import { IconComponent } from '../../shared/icon.component';
import { ToastService } from '../../shared/toast.service';

@Component({
  selector: 'app-appointments',
  standalone: true,
  imports: [DatePipe, RouterLink, IconComponent],
  templateUrl: './appointments.component.html',
  styleUrl: './appointments.component.scss',
})
export class AppointmentsComponent {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);
  private readonly auth = inject(AuthService);

  readonly primeiroNome = computed(() => this.auth.usuario()?.nome.split(' ')[0] ?? '');
  readonly lista = signal<Agendamento[] | null>(null);
  readonly erro = signal(false);
  readonly confirmando = signal<number | null>(null);
  readonly cancelando = signal<number | null>(null);

  readonly proximos = computed(() => (this.lista() ?? []).filter(futuro));
  readonly historico = computed(() => (this.lista() ?? []).filter((a) => !futuro(a)).reverse());

  readonly concluidos = computed(() => this.historico().filter((a) => a.status !== 'CANCELADO').length);

  constructor() {
    this.carregar();
  }

  carregar(): void {
    this.erro.set(false);
    this.api.meusAgendamentos().subscribe({
      next: (lista) => this.lista.set(lista),
      error: () => this.erro.set(true),
    });
  }

  cancelar(id: number): void {
    this.cancelando.set(id);
    this.api.cancelar(id).subscribe({
      next: () => {
        this.lista.update((lista) =>
          (lista ?? []).map((a) => (a.id === id ? { ...a, status: 'CANCELADO' as const } : a)),
        );
        this.cancelando.set(null);
        this.confirmando.set(null);
        this.toast.show('Agendamento cancelado.');
      },
      error: () => {
        this.cancelando.set(null);
        this.toast.show('Não foi possível cancelar. Tente novamente.');
      },
    });
  }

  situacao(a: Agendamento): string {
    if (a.status === 'CANCELADO') return 'Cancelado';
    return futuro(a) ? 'Confirmado' : 'Concluído';
  }
}

function futuro(a: Agendamento): boolean {
  return a.status !== 'CANCELADO' && a.status !== 'CONCLUIDO' && new Date(a.previsaoTermino).getTime() > Date.now();
}
