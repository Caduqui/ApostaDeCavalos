import { CurrencyPipe, PercentPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';

import { mensagemDeErro } from '../../nucleo/erros';
import { LinhaOdds, Tabela } from '../../nucleo/modelos';
import { TabelasService } from '../../nucleo/tabelas.service';

const LINHA_INICIAL: LinhaOdds = { numerador: 1, denominador: 1, premio: 4 };
const APOSTA_BASE = 2;
const VALOR_EXEMPLO = 10;

const GRUPOS = [
  { titulo: 'Favoritos', explicacao: 'O lucro é de até uma vez a aposta', lucroMaximo: 1 },
  { titulo: 'Na disputa', explicacao: 'O lucro é de até 5 vezes a aposta', lucroMaximo: 5 },
  { titulo: 'Azarões', explicacao: 'O lucro passa de 5 vezes a aposta', lucroMaximo: Infinity },
];

@Component({
  selector: 'app-tabelas',
  imports: [CurrencyPipe, PercentPipe, ReactiveFormsModule],
  templateUrl: './tabelas.html',
  styleUrl: './tabelas.scss',
})
export class Tabelas {
  private readonly servico = inject(TabelasService);
  private readonly fb = inject(FormBuilder).nonNullable;

  protected readonly tabelas = signal<Tabela[]>([]);
  protected readonly aberta = signal<Tabela | null>(null);
  protected readonly editando = signal(false);
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');
  protected readonly confirmacao = signal('');

  protected readonly grupos = computed(() => {
    const linhas = (this.aberta()?.linhas ?? []).map(({ numerador, denominador, premio }) => ({
      odd: `${numerador}-${denominador}`,
      lucro: numerador / denominador,
      chance: denominador / (numerador + denominador),
      retorno: (premio / APOSTA_BASE) * VALOR_EXEMPLO,
    }));
    return GRUPOS.map((grupo, i) => ({
      ...grupo,
      linhas: linhas.filter(
        ({ lucro }) => lucro <= grupo.lucroMaximo && lucro > (GRUPOS[i - 1]?.lucroMaximo ?? 0),
      ),
    })).filter((grupo) => grupo.linhas.length);
  });

  protected readonly formulario = this.fb.group({
    nome: ['', Validators.required],
    linhas: this.fb.array([this.criarLinha(LINHA_INICIAL)]),
  });

  constructor() {
    this.carregar();
  }

  protected get linhas(): FormArray<ReturnType<Tabelas['criarLinha']>> {
    return this.formulario.controls.linhas;
  }

  protected abrir(tabela: Tabela): void {
    this.erro.set('');
    this.confirmacao.set('');
    this.aberta.set(tabela);
  }

  protected editar(tabela: Tabela): void {
    this.abrir(tabela);
    this.preencher(tabela.nome, tabela.linhas);
    this.editando.set(true);
  }

  protected criar(): void {
    const modelo = this.tabelas().find((tabela) => tabela.padrao);
    this.erro.set('');
    this.confirmacao.set('');
    this.aberta.set(null);
    this.preencher('', modelo?.linhas ?? [LINHA_INICIAL]);
    this.editando.set(true);
  }

  protected cancelar(): void {
    this.erro.set('');
    this.aberta.update((tabela) => tabela ?? this.tabelas()[0] ?? null);
    this.editando.set(false);
  }

  protected adicionarLinha(): void {
    const { numerador, denominador } = this.linhas.at(-1).getRawValue();
    const linha = this.criarLinha({ ...LINHA_INICIAL, numerador: numerador + denominador, denominador });
    this.recalcular(linha);
    this.linhas.push(linha);
  }

  protected recalcular(linha: ReturnType<Tabelas['criarLinha']>): void {
    const { numerador, denominador } = linha.getRawValue();
    if (numerador > 0 && denominador > 0) {
      linha.controls.premio.setValue(Number((APOSTA_BASE * (1 + numerador / denominador)).toFixed(2)));
    }
  }

  protected salvar(): void {
    this.confirmacao.set('');
    this.formulario.markAllAsTouched();
    if (this.formulario.invalid) {
      this.erro.set(
        'Preencha o nome. Lucro e aposta são números inteiros a partir de 1, e R$ 2 devem virar mais que R$ 2.',
      );
      return;
    }
    this.erro.set('');
    this.enviando.set(true);
    this.servico
      .salvar(this.formulario.getRawValue(), this.aberta()?.id ?? null)
      .pipe(finalize(() => this.enviando.set(false)))
      .subscribe({
        next: (tabela) => {
          this.editando.set(false);
          this.abrir(tabela);
          this.confirmacao.set(`Tabela ${tabela.nome} salva.`);
          this.carregar(false);
        },
        error: (erro) => this.erro.set(mensagemDeErro(erro)),
      });
  }

  private carregar(abrirPrimeira = true): void {
    this.servico.listar().subscribe({
      next: (tabelas) => {
        this.tabelas.set(tabelas);
        if (abrirPrimeira && tabelas.length) {
          this.abrir(tabelas[0]);
        }
      },
      error: (erro) => this.erro.set(mensagemDeErro(erro)),
    });
  }

  private preencher(nome: string, linhas: LinhaOdds[]): void {
    this.formulario.controls.nome.reset(nome);
    this.linhas.clear();
    linhas.forEach((linha) => this.linhas.push(this.criarLinha(linha)));
  }

  private criarLinha(linha: LinhaOdds) {
    const inteiro = [Validators.required, Validators.min(1), Validators.pattern(/^\d+$/)];
    return this.fb.group({
      numerador: [linha.numerador, inteiro],
      denominador: [linha.denominador, inteiro],
      premio: [linha.premio, [Validators.required, Validators.min(2.01)]],
    });
  }
}
