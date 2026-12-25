import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { Banca, NovaTabela, Tabela } from './modelos';

const URL = '/api/apostas/tabelas';

@Injectable({ providedIn: 'root' })
export class TabelasService {
  private readonly http = inject(HttpClient);

  listar(): Observable<Tabela[]> {
    return this.http.get<Tabela[]>(URL);
  }

  salvar(tabela: NovaTabela, id: number | null): Observable<Tabela> {
    return id === null ? this.http.post<Tabela>(URL, tabela) : this.http.put<Tabela>(`${URL}/${id}`, tabela);
  }

  associar(corridaId: number, tabelaId: number): Observable<Banca> {
    return this.http.put<Banca>(`/api/apostas/corridas/${corridaId}/tabela`, { tabelaId });
  }
}
