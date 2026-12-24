import { Routes } from '@angular/router';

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
  { path: '**', redirectTo: 'corridas' },
];
