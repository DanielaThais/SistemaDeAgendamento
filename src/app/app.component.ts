import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { ToastService } from './shared/toast.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  template: `
    <router-outlet />
    <div class="toast-area" role="status" aria-live="polite">
      @if (toast.message(); as message) {
        <div class="toast">{{ message }}</div>
      }
    </div>
  `,
  styles: `
    .toast-area {
      position: fixed; inset-inline: 16px; top: calc(16px + env(safe-area-inset-top));
      display: flex; justify-content: center; pointer-events: none; z-index: 20;
    }
    .toast {
      padding: 12px 18px; border-radius: var(--radius);
      background: var(--text); color: var(--bg); box-shadow: var(--shadow-up);
      font-weight: 500;
      transition: opacity 220ms var(--ease-out), translate 220ms var(--ease-out);
      @starting-style { opacity: 0; translate: 0 -12px; }
    }
  `,
})
export class AppComponent {
  readonly toast = inject(ToastService);
}
