import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth/auth-service';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <a class="skip-link" href="#conteudo">Pular para o conteúdo</a>
    <header class="topbar">
      <div class="container topbar__inner">
        <a class="brand" routerLink="/" aria-label="Escambo — vitrine">
          <span class="brand__coin" aria-hidden="true">CU</span>
          <span><strong>Escambo</strong></span>
        </a>
        <nav class="nav" aria-label="Principal">
          <a routerLink="/" routerLinkActive="is-active" [routerLinkActiveOptions]="{ exact: true }">Vitrine</a>
          @if (auth.isAuthenticated()) {
            <a routerLink="/carteira" routerLinkActive="is-active">Carteira</a>
            <a routerLink="/trocas" routerLinkActive="is-active">Trocas</a>
            <a routerLink="/minhas-ofertas" routerLinkActive="is-active">Minhas ofertas</a>
            <a routerLink="/perfil" routerLinkActive="is-active">Perfil</a>
            @if (auth.isAdmin()) {
              <a routerLink="/admin" routerLinkActive="is-active">Admin</a>
            }
            <button type="button" class="link-button" (click)="logout()">Sair</button>
          } @else {
            <a routerLink="/entrar" routerLinkActive="is-active">Entrar</a>
            <a class="button button--small" routerLink="/cadastro">Participar</a>
          }
        </nav>
      </div>
    </header>
    <main id="conteudo" class="container main">
      <router-outlet />
    </main>
    <footer class="footer">
      <div class="container">
        <p class="small muted">
          Coin Unidos (CU) só circula dentro do Escambo: não é dinheiro, não é conta bancária e não pode ser comprado
          nem trocado por reais.
        </p>
      </div>
    </footer>
  `,
})
export class Shell {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected logout(): void {
    this.auth.logout();
    void this.router.navigate(['/']);
  }
}
