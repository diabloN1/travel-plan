import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideCompass, lucideShieldCheck, lucideUsers } from '@ng-icons/lucide';

@Component({
  selector: 'app-home-feature-card',
  standalone: true,
  imports: [NgIcon],
  providers: [provideIcons({ lucideCompass, lucideShieldCheck, lucideUsers })],
  template: `
    <article
      class="h-full rounded-2xl border border-border/70 bg-card p-6 transition duration-300 hover:border-primary/30 hover:shadow-lg hover:shadow-black/[0.03] sm:p-7"
    >
      <div
        class="mb-7 flex size-11 items-center justify-center rounded-xl bg-primary/8 text-primary"
      >
        <ng-icon [name]="icon()" class="size-5" />
      </div>
      <p class="mb-2 text-[11px] font-semibold uppercase tracking-[0.16em] text-primary">
        {{ eyebrow() }}
      </p>
      <h3 class="max-w-xs text-xl font-semibold leading-snug tracking-tight text-foreground">
        {{ title() }}
      </h3>
      <p class="mt-3 text-sm leading-6 text-muted-foreground">{{ description() }}</p>
    </article>
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FeatureCardComponent {
  readonly icon = input.required<string>();
  readonly eyebrow = input.required<string>();
  readonly title = input.required<string>();
  readonly description = input.required<string>();
}
