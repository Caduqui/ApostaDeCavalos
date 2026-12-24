import { EstadoCorrida } from './modelos';

export const ROTULO_ESTADO: Record<EstadoCorrida, string> = {
  AGENDADA: 'Agendada',
  EM_ANDAMENTO: 'Ao vivo',
  FINALIZADA: 'Finalizada',
};
