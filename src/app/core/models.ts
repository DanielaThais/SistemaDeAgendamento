export interface Usuario {
  id: number;
  email: string;
  nome: string;
  telefone: string;
}

export interface NovoUsuario {
  nome: string;
  email: string;
  telefone: string;
  senha: string;
}

export interface Servico {
  id: number;
  nome: string;
  valor: number;
  duracaoMinutos: number;
}

export interface Profissional {
  id: number;
  nome: string;
}

export type StatusAgendamento = 'PENDENTE' | 'CONFIRMADO' | 'CANCELADO' | 'CONCLUIDO';

export interface Agendamento {
  id: number;
  servico: string;
  profissional: string;
  inicioEm: string;
  previsaoTermino: string;
  status: StatusAgendamento;
}
