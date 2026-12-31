import { Component, DestroyRef, computed, inject, signal } from '@angular/core';

import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import { NgIcon, provideIcons } from '@ng-icons/core';
import {
  lucidePlus,
  lucideSearch,
  lucideMapPin,
  lucideUsers,
  lucideCompass,
  lucidePencil,
  lucideTrash2,
  lucideChevronLeft,
  lucideChevronRight,
  lucideX,
  lucideLoaderCircle,
  lucideRefreshCw,
} from '@ng-icons/lucide';

import { ZardButtonComponent } from '@/shared/components/button/button.component';
import { ZardInputComponent } from '@/shared/components/input/input.component';
import { ZardTableImports } from '@/shared/components/table/table.imports';
import { ZardDialogImports } from '@/shared/components/dialog/dialog.imports';
import { ZardTextareaComponent } from '@/shared/components/textarea/textarea.component';

import { TravelService } from '@/core/service/internal/travel.service';
import { DestinationService } from '@/core/service/internal/destination.service';

import { TravelRequest, TravelResponse } from '@/core/model/travel.model';
import { DestinationResponse } from '@/core/model/destination.model';
import { Page } from '@/core/model/page.model';
import { DashboardLayoutComponent } from '@/shared/layout/dashboard-layout/dashboard-layout.component';
import { MANAGER_NAVIGATION } from '../manager.navigation';
import { AuthService } from '@/core/service/internal/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-travel-management',
  standalone: true,
  imports: [
    DatePipe,
    ReactiveFormsModule,
    NgIcon,
    ZardButtonComponent,
    ZardInputComponent,
    ZardTableImports,
    ZardDialogImports,
    DashboardLayoutComponent,
    ZardTextareaComponent,
  ],
  templateUrl: './travel-management.component.html',
  viewProviders: [
    provideIcons({
      lucidePlus,
      lucideSearch,
      lucideMapPin,
      lucideUsers,
      lucideCompass,
      lucidePencil,
      lucideTrash2,
      lucideChevronLeft,
      lucideChevronRight,
      lucideX,
      lucideLoaderCircle,
      lucideRefreshCw,
    }),
  ],
})
export class TravelManagementComponent {
  readonly navigation = MANAGER_NAVIGATION;

  private readonly travelService = inject(TravelService);
  private readonly destinationService = inject(DestinationService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  // State
  readonly pageData = signal<Page<TravelResponse> | null>(null);
  readonly destinations = signal<DestinationResponse[]>([]);

  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);

  readonly searchQuery = signal('');

  readonly dialogVisible = signal(false);
  readonly editingTravel = signal<TravelResponse | null>(null);

  readonly selectedDestinationIds = signal<string[]>([]);

  // Computed values
  readonly travels = computed(() => this.pageData()?.content ?? []);

  readonly totalTravels = computed(() => this.pageData()?.totalElements ?? 0);

  readonly totalSeats = computed(() =>
    this.travels().reduce((total, travel) => total + travel.maxSeats, 0),
  );

  readonly filteredTravels = computed(() => {
    const query = this.searchQuery().trim().toLowerCase();

    if (!query) return this.travels();

    return this.travels().filter((travel) => travel.title.toLowerCase().includes(query));
  });

  readonly currentPage = computed(() => (this.pageData()?.number ?? 0) + 1);

  readonly totalPages = computed(() => this.pageData()?.totalPages ?? 0);

  readonly form = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.maxLength(100)]],
    description: ['', [Validators.maxLength(1000)]],
    maxSeats: [10, [Validators.required, Validators.min(1), Validators.max(1000000)]],
  });

  constructor() {
    this.loadTravels();
    this.loadDestinations();
  }

  // --------------------------------------------------
  // API
  // --------------------------------------------------

  loadTravels(page = 0): void {
    this.loading.set(true);
    this.error.set(null);

    this.travelService
      .getMyTravels(page, 10, 'createdAt,desc')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (response) => {
          this.pageData.set(response);
          this.loading.set(false);
        },
        error: () => {
          this.error.set('Unable to load your travels. Please try again.');
          this.loading.set(false);
        },
      });
  }

  private loadDestinations(): void {
    this.destinationService
      .getMyDestinations(0, 100, 'name,asc')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (response) => {
          this.destinations.set(response.content);
        },
      });
  }

  // --------------------------------------------------
  // CREATE / EDIT
  // --------------------------------------------------

  openCreateDialog(): void {
    this.editingTravel.set(null);
    this.selectedDestinationIds.set([]);

    this.form.reset({
      title: '',
      description: '',
      maxSeats: 10,
    });

    this.dialogVisible.set(true);
  }

  openEditDialog(travel: TravelResponse): void {
    this.editingTravel.set(travel);

    this.form.reset({
      title: travel.title,
      description: travel.description ?? '',
      maxSeats: travel.maxSeats,
    });

    this.selectedDestinationIds.set(travel.destinations.map((destination) => destination.id));

    this.dialogVisible.set(true);
  }

  toggleDestination(id: string): void {
    this.selectedDestinationIds.update((current) =>
      current.includes(id) ? current.filter((item) => item !== id) : [...current, id],
    );
  }

  isDestinationSelected(id: string): boolean {
    return this.selectedDestinationIds().includes(id);
  }

  saveTravel(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const request: TravelRequest = {
      ...this.form.getRawValue(),
      description: this.form.controls.description.value || null,
      destinationsIds: this.selectedDestinationIds(),
    };

    this.saving.set(true);

    const editing = this.editingTravel();

    const operation = editing
      ? this.travelService.update(editing.id, request)
      : this.travelService.create(request);

    operation.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.saving.set(false);
        this.dialogVisible.set(false);
        this.loadTravels(editing ? (this.pageData()?.number ?? 0) : 0);
      },
      error: () => {
        this.saving.set(false);
        this.error.set('Unable to save the travel. Please try again.');
      },
    });
  }

  // --------------------------------------------------
  // DELETE
  // --------------------------------------------------

  deleteTravel(travel: TravelResponse): void {
    const confirmed = window.confirm(`Are you sure you want to delete "${travel.title}"?`);

    if (!confirmed) return;

    this.travelService
      .delete(travel.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          const page = this.pageData();

          if (page && page.content.length === 1 && page.number > 0) {
            this.loadTravels(page.number - 1);
          } else {
            this.loadTravels(page?.number ?? 0);
          }
        },
        error: () => {
          this.error.set('Unable to delete this travel.');
        },
      });
  }

  // --------------------------------------------------
  // PAGINATION
  // --------------------------------------------------

  previousPage(): void {
    const page = this.pageData();

    if (page && !page.first) {
      this.loadTravels(page.number - 1);
    }
  }

  nextPage(): void {
    const page = this.pageData();

    if (page && !page.last) {
      this.loadTravels(page.number + 1);
    }
  }

  refresh(): void {
    this.loadTravels(this.pageData()?.number ?? 0);
    this.loadDestinations();
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/auth']);
  }
}
