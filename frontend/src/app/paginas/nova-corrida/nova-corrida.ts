import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { catchError, finalize, of } from 'rxjs';

import { CorridasService } from '../../nucleo/corridas.service';
import { mensagemDeErro } from '../../nucleo/erros';

const MINUTOS_ATE_LARGADA = 10;
const MINIMO_CAVALOS = 6;
const MAXIMO_CAVALOS = 10;

@Component({
  selector: 'app-nova-corrida',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './nova-corrida.html',
  styleUrl: './nova-corrida.scss',
})
export class NovaCorridaPagina {
  private readonly corridas = inject(CorridasService);
  private readonly router = inject(Router);

  protected readonly cavalos = toSignal(this.corridas.listarCavalos().pipe(catchError(() => of([]))), {
    initialValue: [],
  });
  protected readonly quantidades = [6, 7, 8, 9, 10];
  protected readonly sortear = signal(true);
  protected readonly escolhidos = signal<ReadonlySet<number>>(new Set());
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');
  protected readonly escolhaInvalida = computed(
    () =>
      !this.sortear() && (this.escolhidos().size < MINIMO_CAVALOS || this.escolhidos().size > MAXIMO_CAVALOS),
  );

  protected readonly formulario = inject(FormBuilder).nonNullable.group({
    nome: ['', Validators.required],
    local: ['', Validators.required],
    distancia: [1600, [Validators.required, Validators.min(800), Validators.max(4000)]],
    largada: [horarioLocal(MINUTOS_ATE_LARGADA), Validators.required],
    quantidade: [8],
  });

  protected alternarCavalo(id: number): void {
    this.escolhidos.update((atuais) => {
      const novos = new Set(atuais);
      if (!novos.delete(id)) {
        novos.add(id);
      }
      return novos;
    });
  }

  protected invalido(campo: 'nome' | 'local' | 'distancia' | 'largada'): boolean {
    const controle = this.formulario.controls[campo];
    return controle.touched && controle.invalid;
  }

  protected enviar(): void {
    this.formulario.markAllAsTouched();
    if (this.formulario.invalid || this.escolhaInvalida()) {
      this.erro.set(this.escolhaInvalida() ? 'Escolha de 6 a 10 cavalos.' : '');
      return;
    }
    const { nome, local, distancia, largada, quantidade } = this.formulario.getRawValue();
    const largadaPrevista = new Date(largada).toISOString();
    const elenco = this.sortear() ? { quantidade } : { cavaloIds: [...this.escolhidos()] };
    this.erro.set('');
    this.enviando.set(true);
    this.corridas
      .criar({ nome, local, distancia, largadaPrevista, ...elenco })
      .pipe(finalize(() => this.enviando.set(false)))
      .subscribe({
        next: (corrida) => this.router.navigate(['/corridas', corrida.id]),
        error: (erro) => this.erro.set(mensagemDeErro(erro)),
      });
  }
}

function horarioLocal(minutos: number): string {
  const agora = new Date();
  agora.setMinutes(agora.getMinutes() + minutos - agora.getTimezoneOffset());
  return agora.toISOString().slice(0, 16);
}
