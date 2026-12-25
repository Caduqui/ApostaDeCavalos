import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Observable, catchError, map, of, switchMap, timer } from 'rxjs';

import { CorridasService, FiltroCorridas } from '../../nucleo/corridas.service';
import { mensagemDeErro } from '../../nucleo/erros';
import { Corrida, EstadoCorrida } from '../../nucleo/modelos';
import { ROTULO_ESTADO } from '../../nucleo/rotulos';
import { SessaoService } from '../../nucleo/sessao.service';
import { tempoAteLargada } from '../../nucleo/tempo';
import { Destaque } from './destaque';

const INTERVALO_ATUALIZACAO_MS = 5000;
const ORDEM_ESTADO: EstadoCorrida[] = ['EM_ANDAMENTO', 'AGENDADA', 'FINALIZADA'];

interface Resultado {
  corridas: Corrida[];
  erro: string;
}

@Component({
  selector: 'app-corridas',
  imports: [DatePipe, Destaque, RouterLink],
  templateUrl: './corridas.html',
  styleUrl: './corridas.scss',
})
export class Corridas {
  private readonly servico = inject(CorridasService);

  protected readonly sessao = inject(SessaoService);
  protected readonly rotulos = ROTULO_ESTADO;
  protected readonly faltam = tempoAteLargada;
  protected readonly opcoes: { valor: EstadoCorrida | null; rotulo: string }[] = [
    { valor: null, rotulo: 'Todas' },
    { valor: 'AGENDADA', rotulo: 'Agendadas' },
    { valor: 'EM_ANDAMENTO', rotulo: 'Ao vivo' },
    { valor: 'FINALIZADA', rotulo: 'Finalizadas' },
  ];

  protected readonly estado = signal<EstadoCorrida | null>(null);
  protected readonly soMinhas = signal(false);
  protected readonly filtrando = computed(() => this.estado() !== null || this.soMinhas());

  private readonly filtro = computed<FiltroCorridas>(() => ({
    estado: this.estado(),
    soMinhas: this.soMinhas(),
  }));

  protected readonly resultado = toSignal(
    toObservable(this.filtro).pipe(
      switchMap((filtro) => timer(0, INTERVALO_ATUALIZACAO_MS).pipe(switchMap(() => this.carregar(filtro)))),
    ),
  );

  private readonly ordenadas = computed(() => [...(this.resultado()?.corridas ?? [])].sort(compararCorridas));

  protected readonly destaque = computed(() => {
    const primeira = this.ordenadas()[0];
    return primeira && primeira.estado !== 'FINALIZADA' ? primeira : null;
  });
  protected readonly demais = computed(() => this.ordenadas().slice(this.destaque() ? 1 : 0));

  protected limpar(): void {
    this.estado.set(null);
    this.soMinhas.set(false);
  }

  private carregar(filtro: FiltroCorridas): Observable<Resultado> {
    return this.servico.listar(filtro).pipe(
      map((corridas) => ({ corridas, erro: '' })),
      catchError((erro) => of({ corridas: [], erro: mensagemDeErro(erro) })),
    );
  }
}

function compararCorridas(a: Corrida, b: Corrida): number {
  const porEstado = ORDEM_ESTADO.indexOf(a.estado) - ORDEM_ESTADO.indexOf(b.estado);
  const porLargada = Date.parse(a.largadaPrevista) - Date.parse(b.largadaPrevista);
  return porEstado || (a.estado === 'FINALIZADA' ? -porLargada : porLargada);
}
