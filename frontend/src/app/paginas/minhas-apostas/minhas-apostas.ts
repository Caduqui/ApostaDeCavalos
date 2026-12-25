import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, of, switchMap, timer } from 'rxjs';

import { Manta } from '../../componentes/manta';
import { ApostasService } from '../../nucleo/apostas.service';
import { ROTULO_APOSTA, ROTULO_ESTADO_APOSTA } from '../../nucleo/rotulos';

const INTERVALO_ATUALIZACAO_MS = 5000;

@Component({
  selector: 'app-minhas-apostas',
  imports: [CurrencyPipe, DatePipe, Manta, RouterLink],
  templateUrl: './minhas-apostas.html',
  styleUrl: './minhas-apostas.scss',
})
export class MinhasApostas {
  private readonly servico = inject(ApostasService);

  protected readonly rotulos = ROTULO_APOSTA;
  protected readonly rotulosEstado = ROTULO_ESTADO_APOSTA;
  protected readonly apostas = toSignal(
    timer(0, INTERVALO_ATUALIZACAO_MS).pipe(
      switchMap(() => this.servico.listar().pipe(catchError(() => of(null)))),
    ),
  );
}
