import { Component, computed, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';

import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { Profissional, Servico } from '../../core/models';
import { IconComponent } from '../../shared/icon.component';
import { ToastService } from '../../shared/toast.service';
import { horariosDoDia, paraLocalDateTime, proximosDias } from './horarios';

@Component({
  selector: 'app-booking',
  standalone: true,
  imports: [CurrencyPipe, DatePipe, IconComponent],
  templateUrl: './booking.component.html',
  styleUrl: './booking.component.scss',
})
export class BookingComponent {
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  readonly dados = signal<{ servicos: Servico[]; profissionais: Profissional[] } | null>(null);
  readonly erroCarga = signal(false);

  readonly servico = signal<Servico | null>(null);
  readonly profissional = signal<Profissional | null>(null);
  readonly dias = proximosDias();
  readonly dia = signal(this.dias[0]);
  readonly horario = signal<Date | null>(null);

  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);
  private readonly ocupados = signal(new Set<string>());

  readonly horarios = computed(() => {
    const servico = this.servico();
    return servico ? horariosDoDia(this.dia(), servico.duracaoMinutos) : [];
  });

  constructor() {
    this.carregar();
  }

  carregar(): void {
    this.erroCarga.set(false);
    forkJoin({ servicos: this.api.servicos(), profissionais: this.api.profissionais() }).subscribe({
      next: (dados) => this.dados.set(dados),
      error: () => this.erroCarga.set(true),
    });
  }

  escolherServico(servico: Servico): void {
    this.servico.set(servico);
    this.horario.set(null);
    this.erro.set(null);
  }

  escolherProfissional(profissional: Profissional): void {
    this.profissional.set(profissional);
    this.horario.set(null);
    this.erro.set(null);
  }

  escolherDia(dia: Date): void {
    this.dia.set(dia);
    this.horario.set(null);
    this.erro.set(null);
  }

  ocupado(horario: Date): boolean {
    return this.ocupados().has(this.chave(horario));
  }

  confirmar(): void {
    const usuario = this.auth.usuario();
    const servico = this.servico();
    const profissional = this.profissional();
    const horario = this.horario();
    if (!usuario || !servico || !profissional || !horario) return;

    this.enviando.set(true);
    this.erro.set(null);
    this.api.agendar(usuario.id, servico.id, profissional.id, paraLocalDateTime(horario)).subscribe({
      next: () => {
        this.toast.show('Horário confirmado!');
        this.router.navigateByUrl('/');
      },
      error: (erro: HttpErrorResponse) => {
        this.enviando.set(false);
        if (erro.status === 409) {
          this.ocupados.update((atual) => new Set(atual).add(this.chave(horario)));
          this.horario.set(null);
          this.erro.set('Esse horário acabou de ficar indisponível. Escolha outro.');
        } else {
          this.erro.set('Não foi possível agendar. Tente novamente.');
        }
      },
    });
  }

  private chave(horario: Date): string {
    return `${this.profissional()?.id}|${this.servico()?.id}|${horario.getTime()}`;
  }
}
