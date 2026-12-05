import { Routes } from '@angular/router';
import { adminGuard, authGuard } from './core/auth/auth-guards';

export const routes: Routes = [
  { path: '', title: 'Escambo', loadComponent: () => import('./features/showcase/showcase-page').then((m) => m.ShowcasePage) },
  { path: 'entrar', title: 'Entrar', loadComponent: () => import('./features/auth/login-page').then((m) => m.LoginPage) },
  { path: 'cadastro', title: 'Participar', loadComponent: () => import('./features/auth/register-page').then((m) => m.RegisterPage) },
  { path: 'ofertas/:id', title: 'Oferta', loadComponent: () => import('./features/offer/offer-page').then((m) => m.OfferPage) },
  { path: 'membros/:id', title: 'Membro', loadComponent: () => import('./features/profile/member-page').then((m) => m.MemberPage) },
  {
    path: 'carteira',
    title: 'Carteira',
    canActivate: [authGuard],
    loadComponent: () => import('./features/wallet/wallet-page').then((m) => m.WalletPage),
  },
  {
    path: 'trocas',
    title: 'Trocas',
    canActivate: [authGuard],
    loadComponent: () => import('./features/trades/trades-page').then((m) => m.TradesPage),
  },
  {
    path: 'trocas/:id',
    title: 'Troca',
    canActivate: [authGuard],
    loadComponent: () => import('./features/trades/trade-page').then((m) => m.TradePage),
  },
  {
    path: 'minhas-ofertas',
    title: 'Minhas ofertas',
    canActivate: [authGuard],
    loadComponent: () => import('./features/my-offers/my-offers-page').then((m) => m.MyOffersPage),
  },
  {
    path: 'perfil',
    title: 'Perfil',
    canActivate: [authGuard],
    loadComponent: () => import('./features/profile/profile-page').then((m) => m.ProfilePage),
  },
  {
    path: 'admin',
    title: 'Administração',
    canActivate: [authGuard, adminGuard],
    loadComponent: () => import('./features/admin/admin-page').then((m) => m.AdminPage),
  },
  { path: '**', redirectTo: '' },
];
