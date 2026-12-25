import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID, signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { CarteiraService } from '../../nucleo/carteira.service';
import { Lancamento } from '../../nucleo/modelos';
import { Carteira } from './carteira';

const DEPOSITO: Lancamento = {
  id: 1,
  tipo: 'DEPOSITO',
  descricao: 'Depósito',
  valor: 50,
  saldoApos: 50,
  moeda: 'USD',
  valorOriginal: 10,
  cotacao: 5,
  criadoEm: '2030-01-01T12:00:00Z',
};

describe('Carteira', () => {
  let servico: jasmine.SpyObj<CarteiraService>;
  let tela: ComponentFixture<Carteira>;

  beforeEach(async () => {
    registerLocaleData(localePt);
    servico = jasmine.createSpyObj('CarteiraService', ['extrato', 'cotacoes', 'depositar'], {
      saldo: signal(50),
    });
    servico.extrato.and.returnValue(of([DEPOSITO]));
    servico.cotacoes.and.returnValue(of({ cotacoes: { BRL: 1, USD: 5, EUR: 6 }, atualizadaEm: null }));
    servico.depositar.and.returnValue(of(DEPOSITO));
    TestBed.configureTestingModule({
      imports: [Carteira],
      providers: [
        { provide: LOCALE_ID, useValue: 'pt-BR' },
        { provide: CarteiraService, useValue: servico },
      ],
    });
    tela = TestBed.createComponent(Carteira);
    await esperar();
  });

  async function esperar(): Promise<void> {
    await tela.whenStable();
    await new Promise((pronto) => setTimeout(pronto, 5));
    await tela.whenStable();
  }

  it('mostra saldo, extrato com a cotação usada e conversão', () => {
    const texto = tela.nativeElement.textContent;

    expect(tela.nativeElement.querySelector('.saldo').textContent).toContain('50,00');
    expect(texto).toContain('a 5,0000');
    expect(tela.nativeElement.querySelector('output').textContent).toContain('5,00');
  });

  it('deposita e recarrega o extrato', async () => {
    tela.nativeElement.querySelector('form button').click();
    await esperar();

    expect(servico.depositar).toHaveBeenCalledWith(100, 'BRL');
    expect(servico.extrato).toHaveBeenCalledTimes(2);
  });
});
