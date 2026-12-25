import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

import { Sessao } from './modelos';

const CHAVE = 'berranteiro.sessao';

@Injectable({ providedIn: 'root' })
export class SessaoService {
  private readonly http = inject(HttpClient);
  private readonly sessao = signal<Sessao | null>(lerSessao());

  readonly usuario = computed(() => this.sessao()?.usuario ?? null);
  readonly token = computed(() => this.sessao()?.token ?? null);

  entrar(email: string, senha: string): Observable<Sessao> {
    return this.http.post<Sessao>('/api/apostas/sessoes', { email, senha }).pipe(tap((s) => this.guardar(s)));
  }

  cadastrar(nome: string, email: string, senha: string): Observable<Sessao> {
    return this.http
      .post<Sessao>('/api/apostas/usuarios', { nome, email, senha })
      .pipe(tap((s) => this.guardar(s)));
  }

  sair(): void {
    localStorage.removeItem(CHAVE);
    this.sessao.set(null);
  }

  private guardar(sessao: Sessao): void {
    localStorage.setItem(CHAVE, JSON.stringify(sessao));
    this.sessao.set(sessao);
  }
}

function lerSessao(): Sessao | null {
  try {
    return JSON.parse(localStorage.getItem(CHAVE) ?? 'null');
  } catch {
    return null;
  }
}
