import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { autenticacaoInterceptor } from './autenticacao.interceptor';
import { SessaoService } from './sessao.service';

describe('SessaoService', () => {
  let servico: SessaoService;
  let http: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([autenticacaoInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    });
    servico = TestBed.inject(SessaoService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function entrar(): void {
    servico.entrar('ana@teste.com', 'senha-forte').subscribe();
    http
      .expectOne('/api/apostas/sessoes')
      .flush({ token: 'abc', usuario: { id: 1, nome: 'Ana', email: 'ana@teste.com' } });
  }

  it('guarda a sessão e envia o token nas próximas chamadas', () => {
    entrar();
    TestBed.inject(HttpClient).get('/api/apostas/carteira').subscribe();

    const requisicao = http.expectOne('/api/apostas/carteira');
    expect(servico.usuario()?.nome).toBe('Ana');
    expect(requisicao.request.headers.get('Authorization')).toBe('Bearer abc');
  });

  it('encerra a sessão e pede login quando o token vence', () => {
    entrar();
    const navegar = spyOn(TestBed.inject(Router), 'navigate');
    TestBed.inject(HttpClient)
      .get('/api/apostas/carteira')
      .subscribe({ error: () => undefined });
    http
      .expectOne('/api/apostas/carteira')
      .flush({ codigo: 'NAO_AUTENTICADO' }, { status: 401, statusText: 'Unauthorized' });

    expect(servico.usuario()).toBeNull();
    expect(navegar).toHaveBeenCalledWith(['/entrar'], { queryParams: { voltar: '/' } });
  });
});
