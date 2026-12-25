import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { Tabela } from '../../nucleo/modelos';
import { TabelasService } from '../../nucleo/tabelas.service';
import { Tabelas } from './tabelas';

const PADRAO: Tabela = {
  id: 1,
  nome: 'Padrão',
  padrao: true,
  linhas: [
    { numerador: 1, denominador: 1, premio: 4 },
    { numerador: 5, denominador: 1, premio: 12 },
  ],
};

describe('Tabelas', () => {
  let servico: jasmine.SpyObj<TabelasService>;
  let tela: ComponentFixture<Tabelas>;

  beforeEach(async () => {
    registerLocaleData(localePt);
    servico = jasmine.createSpyObj('TabelasService', ['listar', 'salvar']);
    servico.listar.and.returnValue(of([PADRAO]));
    servico.salvar.and.returnValue(of({ ...PADRAO, id: 2, nome: 'Nova', padrao: false }));
    TestBed.configureTestingModule({
      imports: [Tabelas],
      providers: [
        { provide: LOCALE_ID, useValue: 'pt-BR' },
        { provide: TabelasService, useValue: servico },
      ],
    });
    tela = TestBed.createComponent(Tabelas);
    await tela.whenStable();
  });

  async function clicar(texto: string): Promise<void> {
    const botoes = [...tela.nativeElement.querySelectorAll('button')] as HTMLButtonElement[];
    botoes.find((botao) => (botao.ariaLabel ?? botao.textContent?.trim()) === texto)?.click();
    await tela.whenStable();
  }

  it('abre em leitura, com chance e retorno de cada odd', () => {
    expect(tela.nativeElement.querySelector('form')).toBeNull();

    const linhas = [...tela.nativeElement.querySelectorAll('tbody tr')] as HTMLElement[];
    expect(linhas.map((linha) => linha.innerText.replace(/\s+/g, ' ').trim())).toEqual([
      '1-1 50% R$ 20,00',
      '5-1 17% R$ 60,00',
    ]);
  });

  it('recalcula o prêmio ao mudar a odd', async () => {
    await clicar('Editar tabela');
    const lucro = tela.nativeElement.querySelector('[formcontrolname=numerador]') as HTMLInputElement;
    lucro.value = '3';
    lucro.dispatchEvent(new Event('input'));
    await clicar('Salvar tabela');

    expect(servico.salvar.calls.mostRecent().args[0].linhas[0]).toEqual({
      numerador: 3,
      denominador: 1,
      premio: 8,
    });
  });

  it('cria uma tabela a partir da padrão', async () => {
    await clicar('Criar tabela');
    const nome = tela.nativeElement.querySelector('[formcontrolname=nome]') as HTMLInputElement;
    nome.value = 'Nova';
    nome.dispatchEvent(new Event('input'));
    await clicar('Salvar tabela');

    expect(servico.salvar).toHaveBeenCalledWith({ nome: 'Nova', linhas: PADRAO.linhas }, null);
  });

  it('altera a tabela aberta e exige nome', async () => {
    await clicar('Editar tabela');
    await clicar('Remover linha 1');
    await clicar('Salvar tabela');
    expect(servico.salvar).toHaveBeenCalledWith({ nome: 'Padrão', linhas: [PADRAO.linhas[1]] }, 1);

    servico.salvar.calls.reset();
    await clicar('Criar tabela');
    await clicar('Salvar tabela');
    expect(servico.salvar).not.toHaveBeenCalled();
  });
});
