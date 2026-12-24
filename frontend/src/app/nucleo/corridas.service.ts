import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, switchMap } from 'rxjs';

import { Cavalo, Corrida, CorridaDetalhada, EstadoCorrida, NovaCorrida } from './modelos';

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

  detalhar(id: number): Observable<CorridaDetalhada> {
    return this.http.get<CorridaDetalhada>(`/api/corridas/corridas/${id}`);
  }

  criar(corrida: NovaCorrida): Observable<CorridaDetalhada> {
    return this.http.post<CorridaDetalhada>('/api/corridas/corridas', corrida);
  }

  largar(id: number): Observable<CorridaDetalhada> {
    return this.http.post<CorridaDetalhada>(`/api/corridas/corridas/${id}/largada`, {});
  }

  listarCavalos(): Observable<Cavalo[]> {
    return this.http.get<Cavalo[]>('/api/corridas/cavalos');
  }

  private buscar(estado: EstadoCorrida | null, ids?: number[]): Observable<Corrida[]> {
    const params = { ...(estado && { estado }), ...(ids && { ids: ids.join(',') }) };
    return this.http.get<Corrida[]>('/api/corridas/corridas', { params });
  }
}
