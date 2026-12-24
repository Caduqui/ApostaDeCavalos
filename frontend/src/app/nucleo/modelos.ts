export interface Usuario {
  id: number;
  nome: string;
  email: string;
}

export interface Sessao {
  token: string;
  usuario: Usuario;
}

export type EstadoCorrida = 'AGENDADA' | 'EM_ANDAMENTO' | 'FINALIZADA';

export interface Corrida {
  id: number;
  nome: string;
  local: string;
  distancia: number;
  largadaPrevista: string;
  estado: EstadoCorrida;
  iniciadaEm: string | null;
  finalizadaEm: string | null;
  quantidadeCavalos: number;
}

export interface Cavalo {
  id: number;
  nome: string;
  sexo: 'MACHO' | 'FEMEA';
  idade: number;
  corridas: number;
  vitorias: number;
  derrotas: number;
  mediaPosicoes: number;
}

export interface Jockey {
  id: number;
  nome: string;
  pais: string | null;
  idade: number;
  corridas: number;
  vitorias: number;
}

export interface Participante {
  numero: number;
  posicaoFinal: number | null;
  cavalo: Cavalo;
  jockey: Jockey;
}

export interface CorridaDetalhada extends Corrida {
  participantes: Participante[];
}

export interface NovaCorrida {
  nome: string;
  local: string;
  distancia: number;
  largadaPrevista: string;
  quantidade?: number;
  cavaloIds?: number[];
}

export type Moeda = 'BRL' | 'USD' | 'EUR';

export type TipoSimples = 'WIN' | 'PLACE' | 'SHOW';

export type TipoExotica = 'EXACTA' | 'QUINELLA' | 'TRIFECTA' | 'SUPERFECTA';

export type TipoAposta = TipoSimples | TipoExotica;

export interface CavaloBanca {
  numero: number;
  nome: string;
  odd: string;
  premio: number;
  retornos: Record<TipoSimples, number>;
}

export interface Banca {
  corridaId: number;
  estado: 'ABERTA' | 'FECHADA' | 'PAGA';
  total: number;
  tabela: { id: number; nome: string };
  favorito: number;
  azarao: number;
  cavalos: CavaloBanca[];
}

export interface NovaAposta {
  tipo: TipoAposta;
  selecao: number[];
  box: boolean;
  valor: number;
  moeda: Moeda;
}

export interface Estimativa {
  combinacoes: number;
  retornoMinimo: number;
  retornoMaximo: number;
}

export interface Aposta {
  id: number;
  corridaId: number;
  corrida: string;
  tipo: TipoAposta;
  box: boolean;
  combinacoes: number;
  cavalos: { numero: number; nome: string }[];
  valor: number;
  custo: number;
  estado: 'PENDENTE' | 'GANHA' | 'PERDIDA' | 'ESTORNADA';
  premio: number;
  criadaEm: string;
}

export interface Cotacoes {
  cotacoes: Partial<Record<Moeda, number>>;
  atualizadaEm: string | null;
}

export interface CavaloQuadro {
  numero: number;
  nome: string;
  progresso: number;
  posicao: number | null;
}

export interface Quadro {
  corridaId: number;
  estado: EstadoCorrida;
  cavalos: CavaloQuadro[];
}

export interface Notificacao {
  id: number;
  corridaId: number;
  mensagem: string;
  valor: number;
  lida: boolean;
  criadaEm: string;
}

export interface Lancamento {
  id: number;
  tipo: 'DEPOSITO' | 'APOSTA' | 'PREMIO' | 'ESTORNO';
  descricao: string;
  valor: number;
  saldoApos: number;
  moeda: Moeda;
  valorOriginal: number;
  cotacao: number;
  criadoEm: string;
}

export interface LinhaOdds {
  numerador: number;
  denominador: number;
  premio: number;
}

export interface NovaTabela {
  nome: string;
  linhas: LinhaOdds[];
}

export interface Tabela extends NovaTabela {
  id: number;
  padrao: boolean;
}
