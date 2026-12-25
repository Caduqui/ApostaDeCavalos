import { Component, inject, signal } from '@angular/core';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';

import { mensagemDeErro } from '../../nucleo/erros';
import { LinhaOdds, Tabela } from '../../nucleo/modelos';
import { TabelasService } from '../../nucleo/tabelas.service';

const LINHA_INICIAL: LinhaOdds = { numerador: 1, denominador: 1, premio: 4 };

@Component({
  selector: 'app-tabelas',
  imports: [ReactiveFormsModule],
  templateUrl: './tabelas.html',
  styleUrl: './tabelas.scss',
})
export class Tabelas {
  private readonly servico = inject(TabelasService);
  private readonly fb = inject(FormBuilder).nonNullable;

  protected readonly tabelas = signal<Tabela[]>([]);
  protected readonly editando = signal<number | null>(null);
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');
  protected readonly confirmacao = signal('');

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

  protected editar(tabela: Tabela): void {
    this.editando.set(tabela.id);
    this.preencher(tabela.nome, tabela.linhas);
  }

  protected criar(): void {
    const modelo = this.tabelas().find((tabela) => tabela.padrao);
    this.editando.set(null);
    this.preencher('', modelo?.linhas ?? [LINHA_INICIAL]);
  }

  protected adicionarLinha(): void {
    this.linhas.push(this.criarLinha(this.linhas.at(-1)?.getRawValue() ?? LINHA_INICIAL));
  }

  protected salvar(): void {
    this.confirmacao.set('');
    this.formulario.markAllAsTouched();
    if (this.formulario.invalid) {
      this.erro.set('Preencha o nome e use odds inteiras a partir de 1 e prêmios acima de 2,00.');
      return;
    }
    this.erro.set('');
    this.enviando.set(true);
    this.servico
      .salvar(this.formulario.getRawValue(), this.editando())
      .pipe(finalize(() => this.enviando.set(false)))
      .subscribe({
        next: (tabela) => {
          this.editar(tabela);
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
          this.editar(tabelas[0]);
        }
      },
      error: (erro) => this.erro.set(mensagemDeErro(erro)),
    });
  }

  private preencher(nome: string, linhas: LinhaOdds[]): void {
    this.erro.set('');
    this.confirmacao.set('');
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
