import { Routes } from '@angular/router';

import { exigirSessao } from './nucleo/sessao.guard';

export const rotas: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'corridas' },
  {
    path: 'entrar',
    title: 'Entrar · Berranteiro',
    loadComponent: () => import('./paginas/entrar/entrar').then((m) => m.Entrar),
  },
  {
    path: 'corridas',
    title: 'Corridas · Berranteiro',
    loadComponent: () => import('./paginas/corridas/corridas').then((m) => m.Corridas),
  },
  {
    path: 'corridas/nova',
    title: 'Nova corrida · Berranteiro',
    canActivate: [exigirSessao],
    loadComponent: () => import('./paginas/nova-corrida/nova-corrida').then((m) => m.NovaCorridaPagina),
  },
  {
    path: 'corridas/:id',
    title: 'Corrida · Berranteiro',
    loadComponent: () => import('./paginas/corrida/corrida').then((m) => m.CorridaPagina),
  },
  {
    path: 'corridas/:id/ao-vivo',
    title: 'Ao vivo · Berranteiro',
    loadComponent: () => import('./paginas/ao-vivo/ao-vivo').then((m) => m.AoVivo),
  },
  { path: '**', redirectTo: 'corridas' },
];
