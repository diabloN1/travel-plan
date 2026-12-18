import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideArrowUpRight, lucideMapPin } from '@ng-icons/lucide';

export interface HomeDestination {
  name: string;
  location: string;
  category: string;
  image: string;
  imageAlt: string;
  description: string;
}

@Component({
  selector: 'app-home-destination-card',
  standalone: true,
  imports: [NgIcon],
  providers: [provideIcons({ lucideArrowUpRight, lucideMapPin })],
  template: `
    <article
      class="group overflow-hidden rounded-2xl border border-border/70 bg-card shadow-sm transition duration-300 hover:-translate-y-1 hover:shadow-xl hover:shadow-black/5"
    >
      <div class="relative aspect-[5/4] overflow-hidden bg-muted">
        <img
          [src]="destination().image"
          [alt]="destination().imageAlt"
          loading="lazy"
          class="h-full w-full object-cover transition duration-700 group-hover:scale-105"
        />
        <span
          class="absolute left-4 top-4 rounded-full border border-white/25 bg-black/25 px-3 py-1.5 text-[11px] font-semibold tracking-wide text-white backdrop-blur-md"
        >
          {{ destination().category }}
        </span>
        <span
          class="absolute bottom-4 right-4 flex size-10 items-center justify-center rounded-full bg-white text-slate-900 shadow-lg transition duration-300 group-hover:rotate-45"
        >
          <ng-icon name="lucideArrowUpRight" class="size-4" />
        </span>
      </div>
      <div class="space-y-3 p-5 sm:p-6">
        <div class="flex items-center gap-1.5 text-xs font-medium text-muted-foreground">
          <ng-icon name="lucideMapPin" class="size-3.5" />
          {{ destination().location }}
        </div>
        <h3 class="text-xl font-semibold tracking-tight text-foreground">
          {{ destination().name }}
        </h3>
        <p class="text-sm leading-6 text-muted-foreground">{{ destination().description }}</p>
      </div>
    </article>
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DestinationCardComponent {
  readonly destination = input.required<HomeDestination>();
}
