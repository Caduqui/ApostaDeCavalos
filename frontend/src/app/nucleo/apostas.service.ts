import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';

import { CarteiraService } from './carteira.service';
import { Aposta, Banca, Estimativa, NovaAposta } from './modelos';

@Injectable({ providedIn: 'root' })
export class ApostasService {
  private readonly http = inject(HttpClient);
  private readonly carteira = inject(CarteiraService);

  consultarBanca(corridaId: number): Observable<Banca> {
    return this.http.get<Banca>(`/api/apostas/corridas/${corridaId}/odds`);
  }

  listar(): Observable<Aposta[]> {
    return this.http.get<Aposta[]>('/api/apostas/apostas');
  }

  estimar(corridaId: number, aposta: Pick<NovaAposta, 'tipo' | 'selecao' | 'box'>): Observable<Estimativa> {
    return this.http.get<Estimativa>(`/api/apostas/corridas/${corridaId}/estimativas`, {
      params: { tipo: aposta.tipo, selecao: aposta.selecao.join(','), box: aposta.box },
    });
  }

  apostar(corridaId: number, aposta: NovaAposta): Observable<Aposta> {
    return this.http
      .post<Aposta>(`/api/apostas/corridas/${corridaId}/apostas`, aposta)
      .pipe(tap(() => this.carteira.atualizar()));
  }
}
