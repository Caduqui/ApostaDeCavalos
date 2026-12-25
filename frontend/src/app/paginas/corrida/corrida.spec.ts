import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID, signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { ApostasService } from '../../nucleo/apostas.service';
import { CarteiraService } from '../../nucleo/carteira.service';
import { CorridasService } from '../../nucleo/corridas.service';
import { Banca, CorridaDetalhada } from '../../nucleo/modelos';
import { SessaoService } from '../../nucleo/sessao.service';
import { TabelasService } from '../../nucleo/tabelas.service';
import { CorridaPagina } from './corrida';

const CAVALO = { sexo: 'MACHO', idade: 5, corridas: 10, vitorias: 3, mediaPosicoes: 2 };
const JOCKEY = { nome: 'Ana', corridas: 10, vitorias: 1 };
const CORRIDA = {
  id: 7,
  nome: 'Páreo',
  estado: 'AGENDADA',
  largadaPrevista: '2030-01-01T12:00:00Z',
  participantes: [
    { numero: 1, cavalo: { ...CAVALO, nome: 'Trovão' }, jockey: JOCKEY },
    { numero: 2, cavalo: { ...CAVALO, nome: 'Relâmpago' }, jockey: JOCKEY },
  ],
} as unknown as CorridaDetalhada;

function banca(oddDoSegundo: string, retorno: number): Banca {
  return {
    corridaId: 7,
    estado: 'ABERTA',
    total: 10000,
    tabela: { id: 1, nome: 'Padrão' },
    favorito: 1,
    azarao: 2,
    cavalos: [
      { numero: 1, nome: 'Trovão', odd: '1-1', premio: 4, retornos: { WIN: 2, PLACE: 1.5, SHOW: 1.25 } },
      {
        numero: 2,
        nome: 'Relâmpago',
        odd: oddDoSegundo,
        premio: retorno * 2,
        retornos: { WIN: retorno, PLACE: 2, SHOW: 1.5 },
      },
    ],
  };
}

describe('CorridaPagina', () => {
  let apostas: jasmine.SpyObj<ApostasService>;
  let tela: ComponentFixture<CorridaPagina>;

  beforeEach(async () => {
    registerLocaleData(localePt);
    apostas = jasmine.createSpyObj('ApostasService', ['consultarBanca', 'estimar', 'apostar']);
    apostas.consultarBanca.and.returnValue(of(banca('5-1', 6)));
    TestBed.configureTestingModule({
      imports: [CorridaPagina],
      providers: [
        provideRouter([]),
        { provide: LOCALE_ID, useValue: 'pt-BR' },
        { provide: ApostasService, useValue: apostas },
        { provide: CarteiraService, useValue: { cotacoes: () => of(null) } },
        { provide: CorridasService, useValue: { detalhar: () => of(CORRIDA) } },
        { provide: SessaoService, useValue: { usuario: () => ({ nome: 'Ana' }), token: signal('abc') } },
        {
          provide: TabelasService,
          useValue: { listar: () => of([{ id: 1, nome: 'Padrão' }]), associar: () => of(null) },
        },
      ],
    });
    tela = TestBed.createComponent(CorridaPagina);
    tela.componentRef.setInput('id', 7);
    await esperar();
  });

  async function esperar(): Promise<void> {
    tela.detectChanges();
    await new Promise((pronto) => setTimeout(pronto, 20));
    tela.detectChanges();
  }

  it('escolhe o cavalo pela odd', async () => {
    tela.nativeElement.querySelectorAll('.escolher')[1].click();
    await esperar();

    expect(tela.nativeElement.querySelector('tr.escolhido').textContent).toContain('Relâmpago');
    expect(tela.nativeElement.querySelector('tr.escolhido').textContent).toContain('chance de 17%');
    expect(tela.nativeElement.querySelector('.premio').textContent).toContain('60,00');
  });

  it('marca a odd que mudou desde a abertura da página', async () => {
    expect(tela.nativeElement.querySelector('.mudou')).toBeNull();

    apostas.consultarBanca.and.returnValue(of(banca('4-1', 5)));
    tela.nativeElement.querySelector('.tabela-odds select').dispatchEvent(new Event('change'));
    await esperar();

    const mudou = tela.nativeElement.querySelectorAll('.mudou');
    expect(mudou.length).toBe(1);
    expect(mudou[0].textContent).toContain('4-1');
    expect(mudou[0].textContent).toContain('era 5-1');
  });
});
