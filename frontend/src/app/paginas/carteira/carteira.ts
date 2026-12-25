import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Subject, catchError, finalize, of, startWith, switchMap, timer } from 'rxjs';

import { CarteiraService } from '../../nucleo/carteira.service';
import { mensagemDeErro } from '../../nucleo/erros';
import { Moeda } from '../../nucleo/modelos';
import { MOEDAS, ROTULO_LANCAMENTO } from '../../nucleo/rotulos';

const INTERVALO_COTACAO_MS = 30_000;

@Component({
  selector: 'app-carteira',
  imports: [CurrencyPipe, DatePipe, DecimalPipe, FormsModule],
  templateUrl: './carteira.html',
  styleUrl: './carteira.scss',
})
export class Carteira {
  protected readonly carteira = inject(CarteiraService);
  private readonly recarga = new Subject<void>();

  protected readonly moedas = MOEDAS;
  protected readonly rotulos = ROTULO_LANCAMENTO;

  protected readonly extrato = toSignal(
    this.recarga.pipe(
      startWith(undefined),
      switchMap(() => this.carteira.extrato().pipe(catchError(() => of(null)))),
    ),
  );
  protected readonly cotacoes = toSignal(
    timer(0, INTERVALO_COTACAO_MS).pipe(
      switchMap(() => this.carteira.cotacoes().pipe(catchError(() => of(null)))),
    ),
  );

  protected readonly valor = signal<number | null>(100);
  protected readonly moeda = signal<Moeda>('BRL');
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');

  protected readonly quantia = signal<number | null>(1);
  protected readonly de = signal<Moeda>('USD');
  protected readonly para = signal<Moeda>('BRL');
  protected readonly convertido = computed(() => {
    const cotacoes = this.cotacoes()?.cotacoes;
    const origem = cotacoes?.[this.de()];
    const destino = cotacoes?.[this.para()];
    return origem && destino ? ((this.quantia() ?? 0) * origem) / destino : null;
  });

  protected depositar(): void {
    const valor = this.valor();
    if (!valor || valor <= 0) {
      this.erro.set('Informe um valor maior que zero.');
      return;
    }
    this.erro.set('');
    this.enviando.set(true);
    this.carteira
      .depositar(valor, this.moeda())
      .pipe(finalize(() => this.enviando.set(false)))
      .subscribe({
        next: () => this.recarga.next(),
        error: (erro) => this.erro.set(mensagemDeErro(erro)),
      });
  }

  protected inverter(): void {
    const origem = this.de();
    this.de.set(this.para());
    this.para.set(origem);
  }
}
