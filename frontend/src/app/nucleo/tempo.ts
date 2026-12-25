const MINUTO_MS = 60_000;

/* Acima de um dia a data já basta, então devolve vazio. */
export function tempoAteLargada(largada: string, agora = Date.now()): string {
  const minutos = Math.ceil((Date.parse(largada) - agora) / MINUTO_MS);
  if (minutos <= 0) {
    return 'Larga em instantes';
  }
  if (minutos < 60) {
    return `Larga em ${minutos} min`;
  }
  const horas = Math.floor(minutos / 60);
  return horas < 24 ? `Larga em ${horas} h ${minutos % 60} min` : '';
}
