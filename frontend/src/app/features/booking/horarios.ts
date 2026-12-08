/** Expediente usado para montar os horários. A API ainda não informa disponibilidade. */
export const ABERTURA = 8;
export const FECHAMENTO = 18;
export const INTERVALO_MINUTOS = 30;
const DIAS = 14;

export function proximosDias(agora = new Date()): Date[] {
  return Array.from({ length: DIAS }, (_, i) => new Date(agora.getFullYear(), agora.getMonth(), agora.getDate() + i));
}

/** Horários em que o serviço começa e termina dentro do expediente, sem incluir o passado. */
export function horariosDoDia(dia: Date, duracaoMinutos: number, agora = new Date()): Date[] {
  const horarios: Date[] = [];
  for (let minuto = ABERTURA * 60; minuto + duracaoMinutos <= FECHAMENTO * 60; minuto += INTERVALO_MINUTOS) {
    const horario = new Date(dia.getFullYear(), dia.getMonth(), dia.getDate(), 0, minuto);
    if (horario > agora) horarios.push(horario);
  }
  return horarios;
}

/** Formato do LocalDateTime do backend, sem fuso horário. */
export function paraLocalDateTime(data: Date): string {
  const dois = (n: number) => String(n).padStart(2, '0');
  return `${data.getFullYear()}-${dois(data.getMonth() + 1)}-${dois(data.getDate())}` +
    `T${dois(data.getHours())}:${dois(data.getMinutes())}:00`;
}
