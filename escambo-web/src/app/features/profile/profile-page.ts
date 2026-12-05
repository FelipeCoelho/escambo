import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { toErrorMessage } from '../../core/api/error-message';
import { AuthService } from '../../core/auth/auth-service';
import { Alert } from '../../shared/alert';
import { splitList } from '../../shared/text';

@Component({
  selector: 'app-profile-page',
  imports: [ReactiveFormsModule, RouterLink, Alert],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <h1>Meu perfil</h1>
    <form class="panel form narrow" [formGroup]="form" (ngSubmit)="save()" novalidate>
      <label class="field"><span>Nome</span><input type="text" formControlName="name" /></label>
      <label class="field"><span>Bairro</span><input type="text" formControlName="neighborhood" /></label>
      <label class="field"><span>Habilidades (separadas por vírgula)</span><input type="text" formControlName="skills" /></label>
      <label class="field"><span>Telefone (opcional)</span><input type="tel" formControlName="phone" /></label>
      <app-alert [message]="error()" />
      <app-alert [message]="saved() ? 'Perfil atualizado.' : null" tone="success" />
      <button type="submit" class="button" [disabled]="form.invalid">Salvar</button>
      @if (auth.member(); as member) {
        <a class="small" [routerLink]="['/membros', member.id]">Ver meu perfil público</a>
      }
    </form>
  `,
})
export class ProfilePage {
  protected readonly auth = inject(AuthService);
  protected readonly saved = signal(false);
  protected readonly error = signal<string | null>(null);
  private readonly member = this.auth.member();
  protected readonly form = inject(NonNullableFormBuilder).group({
    name: [this.member?.name ?? '', [Validators.required, Validators.maxLength(60)]],
    neighborhood: [this.member?.neighborhood ?? '', [Validators.required, Validators.maxLength(60)]],
    skills: [(this.member?.skills ?? []).join(', ')],
    phone: [this.member?.phone ?? ''],
  });

  protected save(): void {
    const value = this.form.getRawValue();
    this.saved.set(false);
    this.auth.updateProfile({ ...value, phone: value.phone || null, skills: splitList(value.skills) }).subscribe({
      next: () => this.saved.set(true),
      error: (err: unknown) => this.error.set(toErrorMessage(err)),
    });
  }
}
