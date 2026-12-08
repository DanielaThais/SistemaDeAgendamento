import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { API_URL } from './api.config';
import { AuthService } from './auth.service';

/** Envia o token em toda chamada à API e encerra a sessão quando ele não vale mais. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const publica = req.method === 'POST' && [`${API_URL}/usuario`, `${API_URL}/usuario/login`].includes(req.url);

  if (publica || !req.url.startsWith(API_URL) || !auth.token) {
    return next(req);
  }

  return next(req.clone({ setHeaders: { Authorization: `Bearer ${auth.token}` } })).pipe(
    catchError((erro: HttpErrorResponse) => {
      if (erro.status === 401) auth.sair();
      return throwError(() => erro);
    }),
  );
};
