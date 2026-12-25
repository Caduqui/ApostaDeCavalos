import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { NotificacoesService } from '../nucleo/notificacoes.service';

const LIMITE = 3;

@Component({
  selector: 'app-avisos',
  imports: [RouterLink],
  template: `
    <div role="status">
      @if (servico.novas().length) {
        <section>
          <ul>
            @for (aviso of servico.novas().slice(0, limite); track aviso.id) {
              <li>
                <a [routerLink]="['/corridas', aviso.corridaId]">{{ aviso.mensagem }}</a>
              </li>
            }
          </ul>
          @if (servico.novas().length > limite) {
            <p>E mais {{ servico.novas().length - limite }}.</p>
          }
          <button type="button" class="botao botao-secundario" (click)="servico.marcarLidas()">
            Fechar avisos
          </button>
        </section>
      }
    </div>
  `,
  styleUrl: './avisos.scss',
})
export class Avisos {
  protected readonly servico = inject(NotificacoesService);
  protected readonly limite = LIMITE;
}
