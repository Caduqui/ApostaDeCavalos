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
    apostas = jasmine.createSpyObj('ApostasService', ['apostar', 'estimar']);
    apostas.estimar.and.returnValue(of({ combinacoes: 2, retornoMinimo: 3, retornoMaximo: 4 }));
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

  async function escolherTipo(indice: number): Promise<void> {
    tela.nativeElement.querySelectorAll('input[name=tipo]')[indice].click();
    await tela.whenStable();
  }

  async function enviar(): Promise<void> {
    tela.nativeElement.querySelector('.fecho button').click();
    await tela.whenStable();
  }

  it('exige um cavalo', async () => {
    await enviar();

    expect(tela.nativeElement.querySelector('[role=alert]').textContent).toContain('Escolha um cavalo');
    expect(apostas.apostar).not.toHaveBeenCalled();
  });

  it('estima o retorno na moeda escolhida e envia a aposta', async () => {
    await escolher('cavalo0', 2);
    await escolherTipo(1);
    await escolher('moeda', 1);

    expect(tela.nativeElement.querySelector('.premio').textContent).toContain('175,00');

    await enviar();
    expect(apostas.apostar).toHaveBeenCalledWith(7, {
      tipo: 'PLACE',
      selecao: [2],
      box: false,
      valor: 10,
      moeda: 'USD',
    });
    expect(tela.nativeElement.querySelector('[role=status]').textContent).toContain('Relâmpago');
  });

  it('envia a exótica na ordem escolhida e recusa cavalo repetido', async () => {
    await escolherTipo(3);
    await escolher('cavalo0', 2);
    await escolher('cavalo1', 2);
    await enviar();
    expect(tela.nativeElement.querySelector('[role=alert]').textContent).toContain('cavalos diferentes');

    await escolher('cavalo1', 1);
    await enviar();
    expect(apostas.apostar.calls.mostRecent().args[1]).toEqual(
      jasmine.objectContaining({ tipo: 'EXACTA', selecao: [2, 1], box: false }),
    );
  });

  it('mostra o custo total e a faixa de retorno do Box', async () => {
    await escolherTipo(3);
    tela.nativeElement.querySelector('[name=box]').click();
    await tela.whenStable();
    for (const caixa of tela.nativeElement.querySelectorAll('.combinacao input')) {
      caixa.click();
    }
    await tela.whenStable();
    await new Promise((pronto) => setTimeout(pronto, 300));
    await tela.whenStable();

    expect(tela.nativeElement.querySelector('.custo').textContent).toContain('20,00');
    expect(tela.nativeElement.querySelector('.premio').textContent).toMatch(/30,00\s+a\s+R\$\s*40,00/);

    await enviar();
    expect(apostas.apostar.calls.mostRecent().args[1]).toEqual(
      jasmine.objectContaining({ tipo: 'EXACTA', selecao: [1, 2], box: true }),
    );
  });
});
