import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from '../../core/auth.service';
import { IconComponent } from '../../shared/icon.component';

type Modo = 'entrar' | 'criar';

@Component({
  selector: 'app-auth',
  standalone: true,
  imports: [ReactiveFormsModule, IconComponent],
  templateUrl: './auth.component.html',
  styleUrl: './auth.component.scss',
})
export class AuthComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly modo = signal<Modo>('entrar');
  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly mostrarSenha = signal(false);

  readonly form = inject(FormBuilder).nonNullable.group({
    nome: [''],
    telefone: [''],
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required]],
  });

  trocarModo(modo: Modo): void {
    this.modo.set(modo);
    this.erro.set(null);
    const { nome, telefone, senha } = this.form.controls;
    const criando = modo === 'criar';
    nome.setValidators(criando ? [Validators.required, Validators.minLength(2)] : []);
    telefone.setValidators(criando ? [Validators.required] : []);
    senha.setValidators(criando ? [Validators.required, Validators.minLength(8)] : [Validators.required]);
    [nome, telefone, senha].forEach((c) => c.updateValueAndValidity());
    this.form.markAsUntouched();
  }

  invalido(campo: 'nome' | 'telefone' | 'email' | 'senha'): boolean {
    const controle = this.form.controls[campo];
    return controle.invalid && controle.touched;
  }

  enviar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.erro.set(null);

    const dados = this.form.getRawValue();
    const criando = this.modo() === 'criar';
    const pedido = criando ? this.auth.criarConta(dados) : this.auth.entrar(dados.email, dados.senha);

    pedido.subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: (erro: HttpErrorResponse) => {
        this.enviando.set(false);
        if (erro.status === 0) {
          this.erro.set('Não conseguimos falar com o servidor. A API está rodando?');
        } else if (criando) {
          this.erro.set('Não foi possível criar a conta. Esse e-mail pode já estar cadastrado.');
        } else {
          this.erro.set('E-mail ou senha incorretos.');
        }
      },
    });
  }
}
