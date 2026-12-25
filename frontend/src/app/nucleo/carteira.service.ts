import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { EMPTY, Observable, catchError, tap } from 'rxjs';

import { Cotacoes, Lancamento, Moeda } from './modelos';

@Injectable({ providedIn: 'root' })
export class CarteiraService {
  private readonly http = inject(HttpClient);
  private readonly saldoAtual = signal<number | null>(null);

  readonly saldo = this.saldoAtual.asReadonly();

  atualizar(): void {
    this.http
      .get<{ saldo: number }>('/api/apostas/carteira')
      .pipe(catchError(() => EMPTY))
      .subscribe(({ saldo }) => this.saldoAtual.set(saldo));
  }

  cotacoes(): Observable<Cotacoes> {
    return this.http.get<Cotacoes>('/api/apostas/cotacoes');
  }

  extrato(): Observable<Lancamento[]> {
    return this.http.get<Lancamento[]>('/api/apostas/carteira/extrato');
  }

  depositar(valor: number, moeda: Moeda): Observable<Lancamento> {
    return this.http
      .post<Lancamento>('/api/apostas/carteira/depositos', { valor, moeda })
      .pipe(tap(() => this.atualizar()));
  }
}
