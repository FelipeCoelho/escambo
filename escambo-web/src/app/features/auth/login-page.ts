import { ChangeDetectionStrategy, Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { toErrorMessage } from '../../core/api/error-message';
import { AuthService } from '../../core/auth/auth-service';
import { Alert } from '../../shared/alert';

@Component({
  selector: 'app-login-page',
  imports: [ReactiveFormsModule, RouterLink, Alert],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section class="panel narrow">
      <h1>Entrar</h1>
      <form class="form" [formGroup]="form" (ngSubmit)="submit()" novalidate>
        <label class="field"><span>E-mail</span><input type="email" formControlName="email" autocomplete="email" /></label>
        <label class="field">
          <span>Senha</span><input type="password" formControlName="password" autocomplete="current-password" />
        </label>
        <app-alert [message]="error()" />
        <button type="submit" class="button button--block" [disabled]="form.invalid || loading()">
          {{ loading() ? 'Entrando…' : 'Entrar' }}
        </button>
      </form>
      <p class="small muted">Ainda não participa? <a routerLink="/cadastro">Criar conta</a></p>
    </section>
  `,
})
export class LoginPage {
  readonly returnUrl = input('/');
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly form = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  protected submit(): void {
    const { email, password } = this.form.getRawValue();
    this.loading.set(true);
    this.error.set(null);
    this.auth.login(email, password).subscribe({
      next: () => void this.router.navigateByUrl(this.safeReturnUrl()),
      error: (err: unknown) => {
        this.error.set(toErrorMessage(err));
        this.loading.set(false);
      },
    });
  }

  /** Evita open redirect: só caminhos internos. */
  private safeReturnUrl(): string {
    const target = this.returnUrl();
    return target.startsWith('/') && !target.startsWith('//') ? target : '/';
  }
}
