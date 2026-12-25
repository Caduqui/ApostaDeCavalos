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
  {
    path: 'apostas',
    title: 'Minhas apostas · Berranteiro',
    canActivate: [exigirSessao],
    loadComponent: () => import('./paginas/minhas-apostas/minhas-apostas').then((m) => m.MinhasApostas),
  },
  {
    path: 'carteira',
    title: 'Carteira · Berranteiro',
    canActivate: [exigirSessao],
    loadComponent: () => import('./paginas/carteira/carteira').then((m) => m.Carteira),
  },
  {
    path: 'odds',
    title: 'Tabelas de odds · Berranteiro',
    canActivate: [exigirSessao],
    loadComponent: () => import('./paginas/tabelas/tabelas').then((m) => m.Tabelas),
  },
  { path: '**', redirectTo: 'corridas' },
];
