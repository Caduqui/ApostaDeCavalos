import { CurrencyPipe } from '@angular/common';
import { Component, effect, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { IconeCavalo } from './componentes/icone-cavalo';
import { Avisos } from './componentes/avisos';
import { CarteiraService } from './nucleo/carteira.service';
import { SessaoService } from './nucleo/sessao.service';

@Component({
  selector: 'app-root',
  imports: [IconeCavalo, Avisos, CurrencyPipe, RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  protected readonly sessao = inject(SessaoService);
  protected readonly carteira = inject(CarteiraService);
  private readonly router = inject(Router);

  constructor() {
    effect(() => {
      if (this.sessao.token()) {
        this.carteira.atualizar();
      }
    });
  }

  protected sair(): void {
    this.sessao.sair();
    this.router.navigate(['/corridas']);
  }
}
