import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, map, switchMap, tap } from 'rxjs';

import { API_URL } from './api.config';
import { NovoUsuario, Usuario } from './models';

interface Sessao {
  token: string;
  usuario: Usuario;
}

const CHAVE = 'agenda.sessao';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly sessao = signal<Sessao | null>(lerSessao());

  readonly usuario = computed(() => this.sessao()?.usuario ?? null);

  get token(): string | null {
    return this.sessao()?.token ?? null;
  }

  autenticado(): boolean {
    const token = this.token;
    return token !== null && !expirou(token);
  }

  entrar(email: string, senha: string): Observable<void> {
    return this.http.post(`${API_URL}/usuario/login`, { email, senha }, { responseType: 'text' }).pipe(
      switchMap((token) =>
        this.http
          .get<Usuario>(`${API_URL}/usuario`, {
            params: new HttpParams().set('email', email),
            headers: { Authorization: `Bearer ${token}` },
          })
          .pipe(map((usuario) => ({ token, usuario }))),
      ),
      tap((sessao) => {
        sessionStorage.setItem(CHAVE, JSON.stringify(sessao));
        this.sessao.set(sessao);
      }),
      map(() => undefined),
    );
  }

  criarConta(usuario: NovoUsuario): Observable<void> {
    return this.http
      .post<void>(`${API_URL}/usuario`, usuario)
      .pipe(switchMap(() => this.entrar(usuario.email, usuario.senha)));
  }

  sair(): void {
    sessionStorage.removeItem(CHAVE);
    this.sessao.set(null);
    this.router.navigateByUrl('/entrar');
  }
}

function lerSessao(): Sessao | null {
  try {
    return JSON.parse(sessionStorage.getItem(CHAVE) ?? 'null');
  } catch {
    return null;
  }
}

/** Lê a validade do JWT. Quem valida a assinatura é sempre o backend. */
function expirou(token: string): boolean {
  try {
    const dados = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
    return dados.exp * 1000 <= Date.now();
  } catch {
    return true;
  }
}
