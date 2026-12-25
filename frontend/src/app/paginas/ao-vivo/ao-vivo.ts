import { CurrencyPipe } from '@angular/common';
import { Component, computed, effect, inject, input, numberAttribute, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, filter, finalize, of, retry, switchMap, take, timer } from 'rxjs';

import { IconeCavalo } from '../../componentes/icone-cavalo';
import { Manta } from '../../componentes/manta';
import { ApostasService } from '../../nucleo/apostas.service';
import { CorridasService } from '../../nucleo/corridas.service';
import { mensagemDeErro } from '../../nucleo/erros';
import { Aposta } from '../../nucleo/modelos';
import { ROTULO_APOSTA, ROTULO_ESTADO, ROTULO_ESTADO_APOSTA } from '../../nucleo/rotulos';
import { SessaoService } from '../../nucleo/sessao.service';
import { TransmissaoService } from '../../nucleo/transmissao.service';

const INTERVALO_PAGAMENTO_MS = 1000;
const TENTATIVAS_PAGAMENTO = 30;

@Component({
  selector: 'app-ao-vivo',
  imports: [CurrencyPipe, IconeCavalo, Manta, RouterLink],
  templateUrl: './ao-vivo.html',
  styleUrl: './ao-vivo.scss',
})
export class AoVivo {
  readonly id = input.required({ transform: numberAttribute });

  private readonly corridas = inject(CorridasService);
  private readonly apostas = inject(ApostasService);
  private readonly transmissao = inject(TransmissaoService);

  protected readonly sessao = inject(SessaoService);
  protected readonly rotulos = ROTULO_ESTADO;
  protected readonly rotulosAposta = ROTULO_APOSTA;
  protected readonly rotulosEstadoAposta = ROTULO_ESTADO_APOSTA;
  protected readonly erro = signal('');
  protected readonly largando = signal(false);
  protected readonly minhasApostas = signal<Aposta[] | null>(null);

  protected readonly corrida = toSignal(
    toObservable(this.id).pipe(
      switchMap((id) => this.corridas.detalhar(id).pipe(catchError(() => of(undefined)))),
    ),
  );

  protected readonly quadro = toSignal(
    toObservable(this.id).pipe(
      switchMap((id) => this.transmissao.acompanhar(id)),
      catchError(() => {
        this.erro.set('A transmissão não está disponível. Volte para a corrida e tente de novo.');
        return of(null);
      }),
    ),
  );

  protected readonly classificacao = computed(() =>
    [...(this.quadro()?.cavalos ?? [])].sort((a, b) => (a.posicao ?? a.numero) - (b.posicao ?? b.numero)),
  );

  protected readonly totalGanho = computed(() =>
    (this.minhasApostas() ?? []).reduce((total, aposta) => total + aposta.premio, 0),
  );

  private readonly finalizada = computed(() => this.quadro()?.estado === 'FINALIZADA');

  constructor() {
    effect(() => {
      if (this.finalizada() && this.sessao.usuario()) {
        this.carregarResultado();
      }
    });
  }

  protected largar(): void {
    this.erro.set('');
    this.largando.set(true);
    this.corridas
      .largar(this.id())
      .pipe(finalize(() => this.largando.set(false)))
      .subscribe({ error: (erro) => this.erro.set(mensagemDeErro(erro)) });
  }

  private carregarResultado(): void {
    const id = this.id();
    timer(0, INTERVALO_PAGAMENTO_MS)
      .pipe(
        take(TENTATIVAS_PAGAMENTO),
        switchMap(() => this.apostas.consultarBanca(id)),
        retry({ count: 3, delay: INTERVALO_PAGAMENTO_MS }),
        filter((banca) => banca.estado === 'PAGA'),
        take(1),
        switchMap(() => this.apostas.listar()),
        catchError(() => of([])),
      )
      .subscribe((apostas) =>
        this.minhasApostas.set(
          apostas.filter((aposta) => aposta.corridaId === id).sort((a, b) => b.premio - a.premio),
        ),
      );
  }
}
