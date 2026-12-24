import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { ApostasService } from '../../nucleo/apostas.service';
import { CarteiraService } from '../../nucleo/carteira.service';
import { Aposta, Banca } from '../../nucleo/modelos';
import { PainelAposta } from './painel-aposta';

const BANCA: Banca = {
  corridaId: 7,
  estado: 'ABERTA',
  total: 10000,
  tabela: { id: 1, nome: 'Padrão' },
  favorito: 1,
  azarao: 2,
  cavalos: [
    { numero: 1, nome: 'Trovão', odd: '1-1', premio: 4, retornos: { WIN: 2, PLACE: 1.5, SHOW: 1.25 } },
    { numero: 2, nome: 'Relâmpago', odd: '5-1', premio: 12, retornos: { WIN: 6, PLACE: 3.5, SHOW: 2.25 } },
  ],
};

describe('PainelAposta', () => {
  let apostas: jasmine.SpyObj<ApostasService>;
  let tela: ComponentFixture<PainelAposta>;

  beforeEach(async () => {
    registerLocaleData(localePt);
    apostas = jasmine.createSpyObj('ApostasService', ['apostar']);
    apostas.apostar.and.returnValue(of({ cavalos: [{ numero: 2, nome: 'Relâmpago' }] } as Aposta));
    TestBed.configureTestingModule({
      imports: [PainelAposta],
      providers: [
        { provide: LOCALE_ID, useValue: 'pt-BR' },
        { provide: ApostasService, useValue: apostas },
        {
          provide: CarteiraService,
          useValue: { cotacoes: () => of({ cotacoes: { BRL: 1, USD: 5, EUR: 6 }, atualizadaEm: null }) },
        },
      ],
    });
    tela = TestBed.createComponent(PainelAposta);
    tela.componentRef.setInput('banca', BANCA);
    await tela.whenStable();
  });

  async function escolher(nome: string, indice: number): Promise<void> {
    const campo = tela.nativeElement.querySelector(`select[name=${nome}]`) as HTMLSelectElement;
    campo.selectedIndex = indice;
    campo.dispatchEvent(new Event('change'));
    await tela.whenStable();
  }

  async function enviar(): Promise<void> {
    tela.nativeElement.querySelector('button').click();
    await tela.whenStable();
  }

  it('exige um cavalo', async () => {
    await enviar();

    expect(tela.nativeElement.querySelector('[role=alert]').textContent).toContain('Escolha um cavalo');
    expect(apostas.apostar).not.toHaveBeenCalled();
  });

  it('estima o retorno na moeda escolhida e envia a aposta', async () => {
    await escolher('cavalo', 2);
    await escolher('tipo', 1);
    await escolher('moeda', 1);

    expect(tela.nativeElement.querySelector('.premio').textContent).toContain('175,00');

    await enviar();
    expect(apostas.apostar).toHaveBeenCalledWith(7, { tipo: 'PLACE', selecao: [2], valor: 10, moeda: 'USD' });
    expect(tela.nativeElement.querySelector('[role=status]').textContent).toContain('Relâmpago');
  });
});
