import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { EMPTY, Subject, catchError, merge, of, switchMap, tap, timer } from 'rxjs';

import { CarteiraService } from './carteira.service';
import { Notificacao } from './modelos';
import { SessaoService } from './sessao.service';

const INTERVALO_MS = 4000;
const URL = '/api/apostas/notificacoes';

@Injectable({ providedIn: 'root' })
export class NotificacoesService {
  private readonly http = inject(HttpClient);
  private readonly carteira = inject(CarteiraService);
  private readonly recarga = new Subject<void>();
  private maiorId = 0;

  private readonly todas = toSignal(
    toObservable(inject(SessaoService).token).pipe(
      switchMap((token) =>
        token ? merge(timer(0, INTERVALO_MS), this.recarga).pipe(switchMap(() => this.buscar())) : of([]),
      ),
    ),
    { initialValue: [] },
  );

  readonly novas = computed(() => this.todas().filter((notificacao) => !notificacao.lida));

  marcarLidas(): void {
    this.http
      .post(`${URL}/lidas`, {})
      .pipe(catchError(() => EMPTY))
      .subscribe(() => this.recarga.next());
  }

  private buscar() {
    return this.http.get<Notificacao[]>(URL).pipe(
      tap((notificacoes) => this.atualizarSaldo(notificacoes[0]?.id ?? 0)),
      catchError(() => EMPTY),
    );
  }

  private atualizarSaldo(id: number): void {
    if (id > this.maiorId) {
      this.maiorId = id;
      this.carteira.atualizar();
    }
  }
}
