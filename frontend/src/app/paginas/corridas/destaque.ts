import { DatePipe } from '@angular/common';
import { Component, computed, inject, input } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, distinctUntilChanged, map, of, switchMap, timer } from 'rxjs';

import { Manta } from '../../componentes/manta';
import { ApostasService } from '../../nucleo/apostas.service';
import { Corrida } from '../../nucleo/modelos';
import { ROTULO_ESTADO } from '../../nucleo/rotulos';
import { tempoAteLargada } from '../../nucleo/tempo';

const INTERVALO_ATUALIZACAO_MS = 5000;
const QUANTOS_FAVORITOS = 4;

@Component({
  selector: 'app-destaque',
  imports: [DatePipe, Manta, RouterLink],
  templateUrl: './destaque.html',
  styleUrl: './destaque.scss',
})
export class Destaque {
  readonly corrida = input.required<Corrida>();

  private readonly apostas = inject(ApostasService);

  protected readonly selo = computed(() => {
    const { estado, largadaPrevista } = this.corrida();
    return (estado === 'AGENDADA' && tempoAteLargada(largadaPrevista)) || ROTULO_ESTADO[estado];
  });
  protected readonly aoVivo = computed(() => this.corrida().estado === 'EM_ANDAMENTO');
  protected readonly banca = toSignal(
    toObservable(this.corrida).pipe(
      map((corrida) => corrida.id),
      distinctUntilChanged(),
      switchMap((id) =>
        timer(0, INTERVALO_ATUALIZACAO_MS).pipe(
          switchMap(() => this.apostas.consultarBanca(id).pipe(catchError(() => of(null)))),
        ),
      ),
    ),
  );
  protected readonly favoritos = computed(() =>
    [...(this.banca()?.cavalos ?? [])]
      .sort((a, b) => a.retornos.WIN - b.retornos.WIN)
      .slice(0, QUANTOS_FAVORITOS),
  );
}
