import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { UserService } from '@/core/service/internal/user.service';
import { AuthService } from '@/core/service/internal/auth.service';
import { UpdateProfileRequest } from '@/core/model/profile.model';
import { DashboardLayoutComponent } from '@/shared/layout/dashboard-layout/dashboard-layout.component';
import { ProfileFormComponent } from '@/shared/components/profile-form/profile-form.component';
import { ZardButtonComponent } from '@/shared/components/button/button.component';
import { ZardSonnerService } from '@/shared/components/sonner/sonner.service';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideUserRound, lucideCamera } from '@ng-icons/lucide';
import { MANAGER_NAVIGATION } from '../manager.navigation';

@Component({
  selector: 'app-manager-profile',
  standalone: true,
  imports: [DashboardLayoutComponent, ProfileFormComponent, ZardButtonComponent, NgIcon],
  providers: [provideIcons({ lucideUserRound, lucideCamera })],
  templateUrl: './manager-profile.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ManagerProfileComponent {
  private readonly users = inject(UserService);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ZardSonnerService);

  readonly user = this.users.current;
  readonly navigation = MANAGER_NAVIGATION;
  readonly saving = signal(false);
  readonly uploading = signal(false);
  readonly loadFailed = signal(false);

  constructor() {
    this.users.getCurrent().pipe(takeUntilDestroyed()).subscribe({
      error: () => {
        this.loadFailed.set(true);
        this.toast.error('Unable to load your profile.');
      },
    });
  }

  saveProfile(request: UpdateProfileRequest): void {
    if (this.saving() || this.uploading()) return;
    this.saving.set(true);
    this.users.updateProfile(request).subscribe({
      next: () => {
        this.saving.set(false);
        this.toast.success('Profile updated.');
      },
      error: () => {
        this.saving.set(false);
        this.toast.error('Unable to update your profile.');
      },
    });
  }

  selectAvatar(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = '';
    if (!file || this.uploading() || this.saving()) return;
    if (!file.type.startsWith('image/')) {
      this.toast.error('Please select an image.');
      return;
    }
    this.uploading.set(true);
    this.users.updateAvatar(file).subscribe({
      next: () => {
        this.uploading.set(false);
        this.toast.success('Profile picture updated.');
      },
      error: () => {
        this.uploading.set(false);
        this.toast.error('Unable to update your profile picture.');
      },
    });
  }

  logout(): void {
    this.auth.logout();
  }
}
