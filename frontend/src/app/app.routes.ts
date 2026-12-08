import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: 'entrar',
    title: 'Entrar · Agenda',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/auth.component').then((m) => m.AuthComponent),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./features/shell/shell.component').then((m) => m.ShellComponent),
    children: [
      {
        path: '',
        title: 'Meus agendamentos · Agenda',
        loadComponent: () =>
          import('./features/appointments/appointments.component').then((m) => m.AppointmentsComponent),
      },
      {
        path: 'agendar',
        title: 'Novo agendamento · Agenda',
        loadComponent: () => import('./features/booking/booking.component').then((m) => m.BookingComponent),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
