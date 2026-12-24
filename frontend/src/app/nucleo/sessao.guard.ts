import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { SessaoService } from './sessao.service';

export const exigirSessao: CanActivateFn = (_rota, estado) =>
  inject(SessaoService).usuario()
    ? true
    : inject(Router).createUrlTree(['/entrar'], { queryParams: { voltar: estado.url } });
