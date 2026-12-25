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
    servico = jasmine.createSpyObj('TabelasService', ['listar', 'salvar']);
    servico.listar.and.returnValue(of([PADRAO]));
    servico.salvar.and.returnValue(of({ ...PADRAO, id: 2, nome: 'Nova', padrao: false }));
    TestBed.configureTestingModule({
      imports: [Tabelas],
      providers: [{ provide: TabelasService, useValue: servico }],
    });
    tela = TestBed.createComponent(Tabelas);
    await tela.whenStable();
  });

  async function clicar(texto: string): Promise<void> {
    const botoes = [...tela.nativeElement.querySelectorAll('button')] as HTMLButtonElement[];
    botoes.find((botao) => botao.textContent?.trim() === texto)?.click();
    await tela.whenStable();
  }

  it('cria uma tabela a partir da padrão', async () => {
    await clicar('Criar tabela');
    const nome = tela.nativeElement.querySelector('[formcontrolname=nome]') as HTMLInputElement;
    nome.value = 'Nova';
    nome.dispatchEvent(new Event('input'));
    await clicar('Salvar tabela');

    expect(servico.salvar).toHaveBeenCalledWith({ nome: 'Nova', linhas: PADRAO.linhas }, null);
  });

  it('altera a tabela aberta e exige nome', async () => {
    await clicar('×');
    await clicar('Salvar tabela');
    expect(servico.salvar).toHaveBeenCalledWith({ nome: 'Padrão', linhas: [PADRAO.linhas[1]] }, 1);

    servico.salvar.calls.reset();
    await clicar('Criar tabela');
    await clicar('Salvar tabela');
    expect(servico.salvar).not.toHaveBeenCalled();
  });
});
