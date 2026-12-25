import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, input, model, output, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { catchError, finalize, of, startWith, switchMap, timer } from 'rxjs';

import { Manta } from '../../componentes/manta';
import { ApostasService } from '../../nucleo/apostas.service';
import { CarteiraService } from '../../nucleo/carteira.service';
import { mensagemDeErro } from '../../nucleo/erros';
import { Banca, Moeda, TipoAposta } from '../../nucleo/modelos';
import { MOEDAS, TIPOS_APOSTA } from '../../nucleo/rotulos';

const ESPERA_ESTIMATIVA_MS = 250;
const VALORES_RAPIDOS = [10, 20, 50, 100];

@Component({
  selector: 'app-painel-aposta',
  imports: [CurrencyPipe, FormsModule, Manta],
  templateUrl: './painel-aposta.html',
  styleUrl: './painel-aposta.scss',
})
export class PainelAposta {
  readonly banca = input.required<Banca>();
  readonly cavalo = model<number | null>(null);
  readonly apostou = output();

  private readonly apostas = inject(ApostasService);
  private readonly carteira = inject(CarteiraService);
  private readonly cotacoes = toSignal(this.carteira.cotacoes().pipe(catchError(() => of(null))));

  protected readonly tipos = TIPOS_APOSTA;
  protected readonly moedas = MOEDAS;
  protected readonly valoresRapidos = VALORES_RAPIDOS;
  protected readonly tipo = signal<TipoAposta>('WIN');
  protected readonly valor = signal<number | null>(10);
  protected readonly moeda = signal<Moeda>('BRL');
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');
  protected readonly confirmacao = signal('');

  protected readonly outros = signal<(number | null)[]>([null, null, null]);
  protected readonly marcados = signal<number[]>([]);
  protected readonly querBox = signal(false);

  protected readonly opcao = computed(() => TIPOS_APOSTA.find((tipo) => tipo.valor === this.tipo())!);
  protected readonly box = computed(() => this.opcao().exotica && this.querBox());

  protected readonly selecao = computed(() => {
    if (this.box()) {
      return this.marcados();
    }
    const escolhidos = [this.cavalo(), ...this.outros()].slice(0, this.opcao().campos.length);
    return escolhidos.filter((numero) => numero !== null);
  });

  private readonly pedido = computed(() => ({
    corridaId: this.banca().corridaId,
    tipo: this.tipo(),
    selecao: this.selecao(),
    box: this.box(),
    completa: this.opcao().exotica && !this.erroDeSelecao(),
  }));

  protected readonly estimativa = toSignal(
    toObservable(this.pedido).pipe(
      switchMap(({ corridaId, completa, ...aposta }) =>
        completa
          ? timer(ESPERA_ESTIMATIVA_MS).pipe(
              switchMap(() => this.apostas.estimar(corridaId, aposta)),
              catchError(() => of(null)),
              startWith(null),
            )
          : of(null),
      ),
    ),
    { initialValue: null },
  );

  protected readonly valorEmReais = computed(() => {
    const cotacao = this.moeda() === 'BRL' ? 1 : this.cotacoes()?.cotacoes[this.moeda()];
    return cotacao ? (this.valor() ?? 0) * cotacao : null;
  });

  protected readonly custo = computed(() => {
    const valor = this.valorEmReais();
    const combinacoes = this.estimativa()?.combinacoes;
    return valor && combinacoes ? valor * combinacoes : null;
  });

  protected readonly retornos = computed(() => {
    const valor = this.valorEmReais();
    const tipo = this.tipo();
    const cavalo = this.banca().cavalos.find((item) => item.numero === this.cavalo());
    if (!valor) {
      return [];
    }
    if (tipo === 'WIN' || tipo === 'PLACE' || tipo === 'SHOW') {
      return cavalo ? [valor * cavalo.retornos[tipo]] : [];
    }
    const estimativa = this.estimativa();
    return estimativa
      ? [...new Set([estimativa.retornoMinimo, estimativa.retornoMaximo])].map((retorno) => valor * retorno)
      : [];
  });

  protected escolherOutro(indice: number, numero: number | null): void {
    this.outros.update((outros) => outros.map((atual, i) => (i === indice ? numero : atual)));
  }

  protected alternar(numero: number): void {
    this.marcados.update((marcados) =>
      marcados.includes(numero) ? marcados.filter((item) => item !== numero) : [...marcados, numero],
    );
  }

  protected enviar(): void {
    const valor = this.valor();
    const erro = this.erroDeSelecao() || (!valor || valor <= 0 ? 'Informe um valor maior que zero.' : '');
    this.confirmacao.set('');
    if (erro || !valor) {
      this.erro.set(erro);
      return;
    }
    this.erro.set('');
    this.enviando.set(true);
    this.apostas
      .apostar(this.banca().corridaId, {
        tipo: this.tipo(),
        selecao: this.selecao(),
        box: this.box(),
        valor,
        moeda: this.moeda(),
      })
      .pipe(finalize(() => this.enviando.set(false)))
      .subscribe({
        next: (aposta) => {
          this.confirmacao.set(`Aposta registrada em ${aposta.cavalos.map((item) => item.nome).join(', ')}.`);
          this.apostou.emit();
        },
        error: (erro) => this.erro.set(mensagemDeErro(erro)),
      });
  }

  private erroDeSelecao(): string {
    const selecao = this.selecao();
    const minimo = this.opcao().campos.length;
    if (selecao.length < minimo) {
      return minimo === 1
        ? 'Escolha um cavalo.'
        : `Escolha ${this.box() ? 'pelo menos ' : ''}${minimo} cavalos.`;
    }
    return new Set(selecao).size < selecao.length ? 'Escolha cavalos diferentes.' : '';
  }
}
