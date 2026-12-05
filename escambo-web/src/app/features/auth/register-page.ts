import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { toErrorMessage } from '../../core/api/error-message';
import { AuthService } from '../../core/auth/auth-service';
import { CategoryStore } from '../../core/catalog/category-store';
import { Alert } from '../../shared/alert';
import { CuPipe } from '../../shared/cu.pipe';
import { splitList } from '../../shared/text';

@Component({
  selector: 'app-register-page',
  imports: [ReactiveFormsModule, RouterLink, Alert, CuPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section class="panel narrow">
      <h1>Participar do Escambo</h1>
      @if (store.rules(); as rules) {
        <p class="muted">
          Você começa com 0 CU e pode ficar até {{ -rules.baseCreditLimit | cu }} enquanto oferece seus serviços.
          O limite sobe para {{ -rules.trustedCreditLimit | cu }} depois de {{ rules.tradesToTrust }} trocas bem avaliadas.
        </p>
      }
      <form class="form" [formGroup]="form" (ngSubmit)="submit()" novalidate>
        <label class="field"><span>Nome</span><input type="text" formControlName="name" autocomplete="name" /></label>
        <label class="field"><span>Bairro</span><input type="text" formControlName="neighborhood" /></label>
        <label class="field">
          <span>Habilidades (separadas por vírgula)</span>
          <input type="text" formControlName="skills" placeholder="Ex.: hidráulica, bolos, aulas de violão" />
        </label>
        <label class="field"><span>Telefone (opcional)</span><input type="tel" formControlName="phone" autocomplete="tel" /></label>
        <label class="field"><span>E-mail</span><input type="email" formControlName="email" autocomplete="email" /></label>
        <label class="field">
          <span>Senha</span><input type="password" formControlName="password" autocomplete="new-password" />
          <small class="muted">Mínimo de 10 caracteres, com letras e números.</small>
        </label>
        <app-alert [message]="error()" />
        <button type="submit" class="button button--block" [disabled]="form.invalid || loading()">
          {{ loading() ? 'Criando…' : 'Criar conta' }}
        </button>
      </form>
      <p class="small muted">Já participa? <a routerLink="/entrar">Entrar</a></p>
    </section>
  `,
})
export class RegisterPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly store = inject(CategoryStore);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly form = inject(NonNullableFormBuilder).group({
    name: ['', [Validators.required, Validators.maxLength(60)]],
    neighborhood: ['', [Validators.required, Validators.maxLength(60)]],
    skills: [''],
    phone: [''],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(10)]],
  });

  protected submit(): void {
    const value = this.form.getRawValue();
    this.loading.set(true);
    this.error.set(null);
    this.auth
      .register({ ...value, phone: value.phone || null, skills: splitList(value.skills) })
      .subscribe({
        next: () => void this.router.navigate(['/minhas-ofertas']),
        error: (err: unknown) => {
          this.error.set(toErrorMessage(err));
          this.loading.set(false);
        },
      });
  }
}
