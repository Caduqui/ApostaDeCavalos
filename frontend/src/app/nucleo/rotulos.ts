import { Aposta, EstadoCorrida, Lancamento, Moeda, TipoAposta } from './modelos';

export const ROTULO_ESTADO: Record<EstadoCorrida, string> = {
  AGENDADA: 'Agendada',
  EM_ANDAMENTO: 'Ao vivo',
  FINALIZADA: 'Finalizada',
};

export const TIPOS_APOSTA: { valor: TipoAposta; rotulo: string; explicacao: string }[] = [
  { valor: 'WIN', rotulo: 'Win', explicacao: 'Ganha se chegar em 1º' },
  { valor: 'PLACE', rotulo: 'Place', explicacao: 'Ganha se chegar em 1º ou 2º' },
  { valor: 'SHOW', rotulo: 'Show', explicacao: 'Ganha se chegar em 1º, 2º ou 3º' },
];

export const MOEDAS: { valor: Moeda; rotulo: string }[] = [
  { valor: 'BRL', rotulo: 'Real (BRL)' },
  { valor: 'USD', rotulo: 'Dólar (USD)' },
  { valor: 'EUR', rotulo: 'Euro (EUR)' },
];

export const ROTULO_APOSTA = Object.fromEntries(
  TIPOS_APOSTA.map((tipo) => [tipo.valor, tipo.rotulo]),
) as Record<TipoAposta, string>;

export const ROTULO_ESTADO_APOSTA: Record<Aposta['estado'], string> = {
  PENDENTE: 'Pendente',
  GANHA: 'Ganha',
  PERDIDA: 'Perdida',
  ESTORNADA: 'Devolvida',
};

export const ROTULO_LANCAMENTO: Record<Lancamento['tipo'], string> = {
  DEPOSITO: 'Depósito',
  APOSTA: 'Aposta',
  PREMIO: 'Prêmio',
  ESTORNO: 'Devolução',
};
