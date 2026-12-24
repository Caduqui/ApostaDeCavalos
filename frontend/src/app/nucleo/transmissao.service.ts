import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { Quadro } from './modelos';

@Injectable({ providedIn: 'root' })
export class TransmissaoService {
  acompanhar(corridaId: number): Observable<Quadro> {
    return new Observable((assinante) => {
      const fonte = new EventSource(`/api/corridas/corridas/${corridaId}/ao-vivo`);
      fonte.onmessage = (evento) => {
        const quadro: Quadro = JSON.parse(evento.data);
        assinante.next(quadro);
        if (quadro.estado === 'FINALIZADA') {
          assinante.complete();
        }
      };
      fonte.onerror = () => {
        if (fonte.readyState === EventSource.CLOSED) {
          assinante.error(new Error('Transmissão encerrada'));
        }
      };
      return () => fonte.close();
    });
  }
}
