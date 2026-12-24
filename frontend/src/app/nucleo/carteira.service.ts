import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { EMPTY, Observable, catchError } from 'rxjs';

import { Cotacoes } from './modelos';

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
}
