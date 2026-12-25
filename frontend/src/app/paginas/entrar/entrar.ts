import { Component, computed, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';

import { IconeCavalo } from '../../componentes/icone-cavalo';
import { mensagemDeErro } from '../../nucleo/erros';
import { SessaoService } from '../../nucleo/sessao.service';

const MURAL = [1, 2, 3];

@Component({
  selector: 'app-entrar',
  imports: [IconeCavalo, ReactiveFormsModule],
  templateUrl: './entrar.html',
  styleUrl: './entrar.scss',
})
export class Entrar {
  readonly voltar = input<string>();

  private readonly sessao = inject(SessaoService);
  private readonly router = inject(Router);

  protected readonly mural = MURAL;
  protected readonly cadastrando = signal(false);
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');
  protected readonly titulo = computed(() => (this.cadastrando() ? 'Criar conta' : 'Entrar na conta'));

  protected readonly formulario = inject(FormBuilder).nonNullable.group({
    nome: [''],
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required, Validators.minLength(8)]],
  });

  protected alternar(): void {
    this.cadastrando.update((valor) => !valor);
    this.erro.set('');
    const nome = this.formulario.controls.nome;
    nome.setValidators(this.cadastrando() ? Validators.required : null);
    nome.updateValueAndValidity();
  }

  protected enviar(): void {
    this.formulario.markAllAsTouched();
    if (this.formulario.invalid) {
      return;
    }
    const { nome, email, senha } = this.formulario.getRawValue();
    const envio = this.cadastrando()
      ? this.sessao.cadastrar(nome, email, senha)
      : this.sessao.entrar(email, senha);
    this.erro.set('');
    this.enviando.set(true);
    envio.pipe(finalize(() => this.enviando.set(false))).subscribe({
      next: () => this.router.navigateByUrl(this.voltar() ?? '/corridas'),
      error: (erro) => this.erro.set(mensagemDeErro(erro)),
    });
  }

  protected invalido(campo: 'nome' | 'email' | 'senha'): boolean {
    const controle = this.formulario.controls[campo];
    return controle.touched && controle.invalid;
  }
}
