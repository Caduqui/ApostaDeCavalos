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
