import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';

import { ApostasService } from '../../nucleo/apostas.service';
import { CorridasService } from '../../nucleo/corridas.service';
import { Corrida } from '../../nucleo/modelos';
import { SessaoService } from '../../nucleo/sessao.service';
import { Corridas } from './corridas';

const CORRIDA: Corrida = {
  id: 1,
  nome: 'Prêmio Teste',
  local: 'Pista',
  distancia: 1600,
  largadaPrevista: '2030-01-01T12:00:00Z',
  estado: 'AGENDADA',
  iniciadaEm: null,
  finalizadaEm: null,
  quantidadeCavalos: 8,
};

describe('Corridas', () => {
  let servico: jasmine.SpyObj<CorridasService>;
  let tela: ComponentFixture<Corridas>;

  beforeEach(() => {
    registerLocaleData(localePt);
    servico = jasmine.createSpyObj('CorridasService', ['listar']);
    servico.listar.and.returnValue(of([CORRIDA]));
    TestBed.configureTestingModule({
      imports: [Corridas],
      providers: [
        provideRouter([]),
        { provide: LOCALE_ID, useValue: 'pt-BR' },
        { provide: CorridasService, useValue: servico },
        { provide: ApostasService, useValue: { consultarBanca: () => of(null) } },
        { provide: SessaoService, useValue: { usuario: () => ({ nome: 'Ana' }) } },
      ],
    });
  });

  async function abrir(): Promise<HTMLElement> {
    tela = TestBed.createComponent(Corridas);
    await esperar();
    return tela.nativeElement;
  }

  async function esperar(): Promise<void> {
    tela.detectChanges();
    await new Promise((pronto) => setTimeout(pronto, 5));
    tela.detectChanges();
  }

  it('lista as corridas', async () => {
    const pagina = await abrir();

    expect(pagina.textContent).toContain('Prêmio Teste');
    expect(pagina.textContent).toContain('Agendada');
  });

  it('destaca a próxima largada e deixa as finalizadas por último', async () => {
    servico.listar.and.returnValue(
      of([
        { ...CORRIDA, id: 3, nome: 'Depois', largadaPrevista: '2030-01-02T12:00:00Z' },
        {
          ...CORRIDA,
          id: 2,
          nome: 'Encerrada',
          estado: 'FINALIZADA',
          largadaPrevista: '2029-01-01T12:00:00Z',
        },
        CORRIDA,
      ]),
    );
    const pagina = await abrir();

    expect(pagina.querySelector('app-destaque h2')?.textContent).toBe('Prêmio Teste');
    expect([...pagina.querySelectorAll('li h2')].map((titulo) => titulo.textContent?.trim())).toEqual([
      'Depois',
      'Encerrada',
    ]);
  });

  it('filtra pelas corridas apostadas', async () => {
    const pagina = await abrir();
    pagina.querySelector<HTMLInputElement>('input[type=checkbox]')?.click();
    await esperar();

    expect(servico.listar).toHaveBeenCalledWith({ estado: null, soMinhas: true });
  });

  it('avisa quando o servidor não responde', async () => {
    servico.listar.and.returnValue(throwError(() => new Error('fora do ar')));
    const pagina = await abrir();

    expect(pagina.querySelector('[role=alert]')?.textContent).toContain('Tente de novo');
  });
});
