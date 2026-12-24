import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, switchMap } from 'rxjs';

import { Corrida, EstadoCorrida } from './modelos';

export interface FiltroCorridas {
  estado: EstadoCorrida | null;
  soMinhas: boolean;
}

@Injectable({ providedIn: 'root' })
export class CorridasService {
  private readonly http = inject(HttpClient);

  listar(filtro: FiltroCorridas): Observable<Corrida[]> {
    if (!filtro.soMinhas) {
      return this.buscar(filtro.estado);
    }
    return this.http
      .get<number[]>('/api/apostas/apostas/corridas')
      .pipe(switchMap((ids) => this.buscar(filtro.estado, ids)));
  }

  private buscar(estado: EstadoCorrida | null, ids?: number[]): Observable<Corrida[]> {
    const params = { ...(estado && { estado }), ...(ids && { ids: ids.join(',') }) };
    return this.http.get<Corrida[]>('/api/corridas/corridas', { params });
  }
}
