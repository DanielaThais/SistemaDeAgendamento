import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { AuthService } from '../../core/auth.service';
import { IconComponent } from '../../shared/icon.component';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, IconComponent],
  template: `
    <header>
      <a class="brand" routerLink="/"><app-icon name="calendar" /> <span>Agenda</span></a>
      <nav aria-label="Principal">
        <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }"
           ariaCurrentWhenActive="page"><app-icon class="nav-icon" name="calendar" /> Meus horários</a>
        <a routerLink="/agendar" routerLinkActive="active" ariaCurrentWhenActive="page">
          <app-icon class="nav-icon" name="plus" /> Agendar</a>
      </nav>
      @if (auth.usuario(); as usuario) {
        <div class="account">
          <strong>{{ usuario.nome }}</strong>
          <span>{{ usuario.email }}</span>
        </div>
      }
      <button class="btn btn-ghost logout" type="button" (click)="auth.sair()" aria-label="Sair da conta">
        <app-icon name="logout" /> <span class="label">Sair</span>
      </button>
    </header>
    <main><router-outlet /></main>
  `,
  styles: `
    header {
      position: sticky; top: 0; z-index: 10;
      display: flex; align-items: center; gap: 16px;
      padding: 10px max(16px, calc((100% - 880px) / 2));
      background: color-mix(in srgb, var(--bg) 85%, transparent);
      backdrop-filter: blur(12px);
      border-bottom: 1px solid var(--line);
    }
    .brand { display: flex; align-items: center; gap: 8px; color: var(--text); font-weight: 700; text-decoration: none; }
    .brand app-icon { color: var(--accent); }
    nav { display: flex; gap: 4px; margin-right: auto; }
    nav a {
      display: inline-flex; align-items: center; min-height: 40px; padding: 0 14px; border-radius: var(--radius);
      color: var(--muted); font-weight: 600; text-decoration: none; white-space: nowrap;
    }
    nav a.active { background: var(--accent-soft); color: var(--accent); }
    .nav-icon, .account { display: none; }
    main { width: min(100% - 32px, 880px); margin: 0 auto; padding: 32px 0 140px; }
    @media (max-width: 560px) {
      header { gap: 8px; }
      .brand span, .label { display: none; }
      nav a { padding: 0 10px; }
      main { padding-bottom: 220px; }
    }
    @media (min-width: 1024px) {
      :host { display: grid; grid-template-columns: 248px minmax(0, 1fr); min-height: 100dvh; }
      header {
        flex-direction: column; align-items: stretch; gap: 8px; height: 100dvh; padding: 24px 16px;
        background: var(--surface); backdrop-filter: none;
        border-bottom: 0; border-right: 1px solid var(--line);
      }
      .brand { padding: 0 14px; margin-bottom: 24px; font-size: 1.2rem; }
      nav { flex-direction: column; margin: 0 0 auto; }
      nav a { gap: 12px; min-height: 44px; }
      .nav-icon { display: inline-flex; }
      .account { display: grid; padding: 14px 14px 6px; border-top: 1px solid var(--line); overflow-wrap: anywhere; }
      .account span { color: var(--muted); font-size: 0.85rem; }
      .logout { justify-content: flex-start; padding: 0 14px; }
      main { width: min(100% - 64px, 1120px); padding: 40px 0 64px; }
    }
  `,
})
export class ShellComponent {
  readonly auth = inject(AuthService);
}
