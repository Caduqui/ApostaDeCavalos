import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { SessaoService } from './nucleo/sessao.service';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  protected readonly sessao = inject(SessaoService);
  private readonly router = inject(Router);

  protected sair(): void {
    this.sessao.sair();
    this.router.navigate(['/corridas']);
  }
}
