import { Aposta, EstadoCorrida, Lancamento, Moeda, TipoAposta } from './modelos';

export const ROTULO_ESTADO: Record<EstadoCorrida, string> = {
  AGENDADA: 'Agendada',
  EM_ANDAMENTO: 'Ao vivo',
  FINALIZADA: 'Finalizada',
};

export interface OpcaoAposta {
  valor: TipoAposta;
  rotulo: string;
  explicacao: string;
  campos: string[];
  exotica: boolean;
}

export const TIPOS_APOSTA: OpcaoAposta[] = [
  { valor: 'WIN', rotulo: 'Win', explicacao: 'Ganha se chegar em 1º', campos: ['Cavalo'], exotica: false },
  {
    valor: 'PLACE',
    rotulo: 'Place',
    explicacao: 'Ganha se chegar em 1º ou 2º',
    campos: ['Cavalo'],
    exotica: false,
  },
  {
    valor: 'SHOW',
    rotulo: 'Show',
    explicacao: 'Ganha se chegar em 1º, 2º ou 3º',
    campos: ['Cavalo'],
    exotica: false,
  },
  {
    valor: 'EXACTA',
    rotulo: 'Exacta',
    explicacao: 'Acerte 1º e 2º na ordem',
    campos: ['1º lugar', '2º lugar'],
    exotica: true,
  },
  {
    valor: 'QUINELLA',
    rotulo: 'Quinella',
    explicacao: 'Acerte os dois primeiros em qualquer ordem',
    campos: ['Um cavalo', 'Outro cavalo'],
    exotica: true,
  },
  {
    valor: 'TRIFECTA',
    rotulo: 'Trifecta',
    explicacao: 'Acerte 1º, 2º e 3º na ordem',
    campos: ['1º lugar', '2º lugar', '3º lugar'],
    exotica: true,
  },
  {
    valor: 'SUPERFECTA',
    rotulo: 'Superfecta',
    explicacao: 'Acerte 1º, 2º, 3º e 4º na ordem',
    campos: ['1º lugar', '2º lugar', '3º lugar', '4º lugar'],
    exotica: true,
  },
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
