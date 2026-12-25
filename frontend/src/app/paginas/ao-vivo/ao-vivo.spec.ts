import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Subject, of } from 'rxjs';

import { ApostasService } from '../../nucleo/apostas.service';
import { CorridasService } from '../../nucleo/corridas.service';
import { Aposta, Banca, CorridaDetalhada, EstadoCorrida, Quadro } from '../../nucleo/modelos';
import { SessaoService } from '../../nucleo/sessao.service';
import { TransmissaoService } from '../../nucleo/transmissao.service';
import { AoVivo } from './ao-vivo';

describe('AoVivo', () => {
  let quadros: Subject<Quadro>;
  let tela: ComponentFixture<AoVivo>;

  beforeEach(async () => {
    registerLocaleData(localePt);
    quadros = new Subject();
    const aposta = {
      id: 1,
      corridaId: 7,
      tipo: 'WIN',
      cavalos: [],
      custo: 10,
      premio: 60,
      estado: 'GANHA',
    } as unknown as Aposta;
    TestBed.configureTestingModule({
      imports: [AoVivo],
      providers: [
        provideRouter([]),
        { provide: LOCALE_ID, useValue: 'pt-BR' },
        { provide: TransmissaoService, useValue: { acompanhar: () => quadros } },
        { provide: CorridasService, useValue: { detalhar: () => of({ nome: 'Páreo' } as CorridaDetalhada) } },
        {
          provide: ApostasService,
          useValue: {
            consultarBanca: () => of({ estado: 'PAGA' } as Banca),
            listar: () => of([aposta, { ...aposta, id: 2, corridaId: 8 }]),
          },
        },
        { provide: SessaoService, useValue: { usuario: () => ({ nome: 'Ana' }) } },
      ],
    });
    tela = TestBed.createComponent(AoVivo);
    tela.componentRef.setInput('id', 7);
    await tela.whenStable();
  });

  async function emitir(estado: EstadoCorrida): Promise<void> {
    quadros.next({
      corridaId: 7,
      estado,
      cavalos: [
        { numero: 1, nome: 'Trovão', progresso: 40, posicao: 2 },
        { numero: 2, nome: 'Relâmpago', progresso: 60, posicao: 1 },
      ],
    });
    await tela.whenStable();
    await new Promise((pronto) => setTimeout(pronto, 5));
    await tela.whenStable();
  }

  it('ordena os cavalos pela posição do momento', async () => {
    await emitir('EM_ANDAMENTO');

    const nomes = [...tela.nativeElement.querySelectorAll('ol li span:last-child')].map((e) => e.textContent);
    expect(nomes.filter((nome) => nome.length > 2)).toEqual(['Relâmpago', 'Trovão']);
    expect(tela.nativeElement.textContent).not.toContain('Suas apostas');
  });

  it('mostra o valor ganho só das apostas desta corrida', async () => {
    await emitir('FINALIZADA');

    expect(tela.nativeElement.querySelector('.total').textContent).toContain('60,00');
    expect(tela.nativeElement.querySelectorAll('.resultado li').length).toBe(1);
  });
});
