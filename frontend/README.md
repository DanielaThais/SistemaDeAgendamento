# Agenda · front-end

Front-end em Angular 17 do [Sistema de Agendamento](https://github.com/DanielaThais/SistemaDeAgendamento).

## Como rodar

1. Suba a API Spring Boot em `http://localhost:8080`.
2. Nesta pasta:

```bash
npm install
npm start
```

3. Abra `http://localhost:4200`.

Para agendar, a API precisa ter ao menos um serviço e um profissional ativos
(`POST /servico` e `POST /profissional`).

## Organização

- `src/app/core`: autenticação (serviço, interceptor, guards) e chamadas à API.
- `src/app/features`: telas de entrada, agendamentos e novo agendamento.
- `src/app/shared`: ícones e avisos.

O expediente usado para montar os horários está em `src/app/features/booking/horarios.ts`.
