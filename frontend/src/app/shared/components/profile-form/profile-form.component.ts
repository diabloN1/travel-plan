import { ChangeDetectionStrategy, Component, input, output, effect } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { UserResponse } from '@/core/model/auth.model';
import { UpdateProfileRequest } from '@/core/model/profile.model';
import { ZardInputComponent } from '@/shared/components/input/input.component';
import { ZardButtonComponent } from '@/shared/components/button/button.component';
import { inject } from '@angular/core';

@Component({
  selector: 'app-profile-form',
  standalone: true,
  imports: [ReactiveFormsModule, ZardInputComponent, ZardButtonComponent],
  templateUrl: './profile-form.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProfileFormComponent {
  private readonly fb = inject(FormBuilder);
  readonly user = input.required<UserResponse>();
  readonly saving = input(false);
  readonly save = output<UpdateProfileRequest>();
  readonly form = this.fb.nonNullable.group({
    firstName: [
      '',
      [
        Validators.required,
        Validators.minLength(3),
        Validators.maxLength(25),
        Validators.pattern(/.*\S.*/),
      ],
    ],
    lastName: [
      '',
      [
        Validators.required,
        Validators.minLength(3),
        Validators.maxLength(25),
        Validators.pattern(/.*\S.*/),
      ],
    ],
  });

  private lastProfile: string | null = null;

  constructor() {
    effect(() => {
      const user = this.user();
      const key = JSON.stringify([user.id, user.firstName, user.lastName]);
      if (key !== this.lastProfile) {
        this.lastProfile = key;
        this.form.reset({ firstName: user.firstName, lastName: user.lastName });
      }
    });
  }

  submit(): void {
    if (this.form.invalid || this.saving()) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    const firstName = value.firstName.trim();
    const lastName = value.lastName.trim();
    if (firstName.length < 3 || lastName.length < 3) {
      this.form.controls.firstName.markAsTouched();
      this.form.controls.lastName.markAsTouched();
      return;
    }
    this.save.emit({ firstName, lastName });
  }
}
