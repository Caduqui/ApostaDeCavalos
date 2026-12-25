import { CurrencyPipe, DatePipe, DecimalPipe, PercentPipe } from '@angular/common';
import { Component, computed, inject, input, linkedSignal, numberAttribute, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { Router, RouterLink } from '@angular/router';
import { catchError, combineLatest, finalize, forkJoin, map, of, retry, switchMap, timer } from 'rxjs';

import { Manta } from '../../componentes/manta';
import { ApostasService } from '../../nucleo/apostas.service';
import { CorridasService } from '../../nucleo/corridas.service';
import { mensagemDeErro } from '../../nucleo/erros';
import { Banca, CorridaDetalhada } from '../../nucleo/modelos';
import { ROTULO_ESTADO } from '../../nucleo/rotulos';
import { SessaoService } from '../../nucleo/sessao.service';
import { TabelasService } from '../../nucleo/tabelas.service';
import { PainelAposta } from './painel-aposta';

const INTERVALO_ATUALIZACAO_MS = 5000;
const VALOR_EXEMPLO = 10;
const ESPERA_BANCA = { count: 4, delay: 400 };

interface Resultado {
  corrida: CorridaDetalhada | null;
  banca: Banca | null;
  erro: string;
}

@Component({
  selector: 'app-corrida',
  imports: [CurrencyPipe, DatePipe, DecimalPipe, Manta, PainelAposta, PercentPipe, RouterLink],
  templateUrl: './corrida.html',
  styleUrl: './corrida.scss',
})
export class CorridaPagina {
  readonly id = input.required({ transform: numberAttribute });

  private readonly corridas = inject(CorridasService);
  private readonly apostas = inject(ApostasService);
  private readonly router = inject(Router);
  private readonly servicoTabelas = inject(TabelasService);
  private readonly recarga = signal(0);

  protected readonly sessao = inject(SessaoService);
  protected readonly rotulos = ROTULO_ESTADO;
  protected readonly escolhido = signal<number | null>(null);
  protected readonly porOdd = signal(false);
  protected readonly largando = signal(false);
  protected readonly erro = signal('');

  protected readonly tabelas = toSignal(
    toObservable(this.sessao.token).pipe(
      switchMap((token) => (token ? this.servicoTabelas.listar().pipe(catchError(() => of([]))) : of([]))),
    ),
    { initialValue: [] },
  );

  protected readonly resultado = toSignal(
    combineLatest([toObservable(this.id), toObservable(this.recarga)]).pipe(
      switchMap(([id]) => timer(0, INTERVALO_ATUALIZACAO_MS).pipe(switchMap(() => this.carregar(id)))),
    ),
  );

  private readonly bancaAoAbrir = linkedSignal<Banca | null, Banca | null>({
    source: () => this.resultado()?.banca ?? null,
    computation: (banca, anterior) =>
      anterior?.value && anterior.value.corridaId === this.id() ? anterior.value : banca,
  });

  protected readonly exemplo = computed(() => {
    const banca = this.resultado()?.banca;
    const numero = this.escolhido() ?? banca?.favorito;
    return banca?.cavalos.find((cavalo) => cavalo.numero === numero);
  });

  protected readonly linhas = computed(() => {
    const { corrida, banca } = this.resultado() ?? {};
    const oddsAoAbrir = new Map(this.bancaAoAbrir()?.cavalos.map((cavalo) => [cavalo.numero, cavalo.odd]));
    const linhas = (corrida?.participantes ?? []).map((participante) => {
      const cavaloBanca = banca?.cavalos.find((cavalo) => cavalo.numero === participante.numero);
      const oddAoAbrir = oddsAoAbrir.get(participante.numero);
      return {
        ...participante,
        odd: cavaloBanca?.odd,
        oddAnterior: oddAoAbrir !== cavaloBanca?.odd ? oddAoAbrir : undefined,
        retorno: cavaloBanca && cavaloBanca.retornos.WIN * VALOR_EXEMPLO,
        chance: cavaloBanca && 1 / cavaloBanca.retornos.WIN,
        favorito: banca?.favorito === participante.numero,
        azarao: banca?.azarao === participante.numero,
      };
    });
    const porOdd = this.porOdd() && corrida?.estado === 'AGENDADA';
    return linhas.sort(
      (a, b) =>
        (porOdd ? (a.retorno ?? 0) - (b.retorno ?? 0) : 0) ||
        (a.posicaoFinal ?? a.numero) - (b.posicaoFinal ?? b.numero),
    );
  });

  protected atualizar(): void {
    this.recarga.update((valor) => valor + 1);
  }

  protected irParaAposta(): void {
    document.getElementById('aposta')?.scrollIntoView({ block: 'start' });
  }

  protected trocarTabela(evento: Event): void {
    const tabelaId = Number((evento.target as HTMLSelectElement).value);
    this.erro.set('');
    this.servicoTabelas.associar(this.id(), tabelaId).subscribe({
      next: () => this.atualizar(),
      error: (erro) => this.erro.set(mensagemDeErro(erro)),
    });
  }

  protected largar(): void {
    this.erro.set('');
    this.largando.set(true);
    this.corridas
      .largar(this.id())
      .pipe(finalize(() => this.largando.set(false)))
      .subscribe({
        next: () => this.router.navigate(['/corridas', this.id(), 'ao-vivo']),
        error: (erro) => this.erro.set(mensagemDeErro(erro)),
      });
  }

  private carregar(id: number) {
    return forkJoin({
      corrida: this.corridas.detalhar(id),
      banca: this.apostas.consultarBanca(id).pipe(
        retry(ESPERA_BANCA),
        catchError(() => of(null)),
      ),
    }).pipe(
      map((dados): Resultado => ({ ...dados, erro: '' })),
      catchError((erro) => of<Resultado>({ corrida: null, banca: null, erro: mensagemDeErro(erro) })),
    );
  }
}
