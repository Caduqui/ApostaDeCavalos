import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, input, model, output, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { catchError, finalize, of } from 'rxjs';

import { ApostasService } from '../../nucleo/apostas.service';
import { CarteiraService } from '../../nucleo/carteira.service';
import { mensagemDeErro } from '../../nucleo/erros';
import { Banca, Moeda, TipoAposta } from '../../nucleo/modelos';
import { MOEDAS, TIPOS_APOSTA } from '../../nucleo/rotulos';

@Component({
  selector: 'app-painel-aposta',
  imports: [CurrencyPipe, FormsModule],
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
  protected readonly tipo = signal<TipoAposta>('WIN');
  protected readonly valor = signal<number | null>(10);
  protected readonly moeda = signal<Moeda>('BRL');
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');
  protected readonly confirmacao = signal('');

  protected readonly explicacao = computed(
    () => TIPOS_APOSTA.find((tipo) => tipo.valor === this.tipo())?.explicacao,
  );

  protected readonly valorEmReais = computed(() => {
    const cotacao = this.moeda() === 'BRL' ? 1 : this.cotacoes()?.cotacoes[this.moeda()];
    return cotacao ? (this.valor() ?? 0) * cotacao : null;
  });

  protected readonly premioEstimado = computed(() => {
    const cavalo = this.banca().cavalos.find((item) => item.numero === this.cavalo());
    const valor = this.valorEmReais();
    return cavalo && valor ? valor * cavalo.retornos[this.tipo()] : null;
  });

  protected enviar(): void {
    const cavalo = this.cavalo();
    const valor = this.valor();
    this.confirmacao.set('');
    if (!cavalo || !valor || valor <= 0) {
      this.erro.set(cavalo ? 'Informe um valor maior que zero.' : 'Escolha um cavalo.');
      return;
    }
    this.erro.set('');
    this.enviando.set(true);
    this.apostas
      .apostar(this.banca().corridaId, { tipo: this.tipo(), selecao: [cavalo], valor, moeda: this.moeda() })
      .pipe(finalize(() => this.enviando.set(false)))
      .subscribe({
        next: (aposta) => {
          this.confirmacao.set(`Aposta registrada em ${aposta.cavalos[0].nome}.`);
          this.apostou.emit();
        },
        error: (erro) => this.erro.set(mensagemDeErro(erro)),
      });
  }
}
