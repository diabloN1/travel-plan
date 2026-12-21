import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import {
  lucideArrowRight,
  lucideArrowUpRight,
  lucideCompass,
  lucideGlobe,
  lucideMapPin,
  lucideShieldCheck,
  lucideSparkles,
  lucideUsers,
} from '@ng-icons/lucide';

import { AuthService } from '@/core/service/internal/auth.service';
import { ZardButtonComponent } from '@/shared/components/button/button.component';
import { DestinationCardComponent } from './components/destination-card/destination-card.component';
import { FeatureCardComponent } from './components/feature-card/feature-card.component';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
    RouterLink,
    NgIcon,
    ZardButtonComponent,
    DestinationCardComponent,
    FeatureCardComponent,
  ],
  providers: [
    provideIcons({
      lucideArrowRight,
      lucideArrowUpRight,
      lucideCompass,
      lucideGlobe,
      lucideMapPin,
      lucideShieldCheck,
      lucideSparkles,
      lucideUsers,
    }),
  ],
  templateUrl: './home.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HomeComponent {
  private readonly auth = inject(AuthService);

  readonly isAuthenticated = this.auth.isAuthenticated;
  readonly isManager = this.auth.isTravelManager;
  readonly accountAction = computed(() =>
    this.isManager() ? '/manager/dashboard' : '/#destinations',
  );
  readonly accountActionLabel = computed(() =>
    this.isManager() ? 'Open workspace' : 'Explore destinations',
  );

  readonly destinations = [
    {
      name: 'The blue coast',
      location: 'Saïdia, Morocco',
      category: 'Coastal escape',
      image:
        'https://images.unsplash.com/photo-1500375592092-40eb2168fd21?auto=format&fit=crop&w=1100&q=85',
      imageAlt: 'Turquoise sea meeting a bright sandy coast',
      description: 'Slow mornings, clear water and the easy rhythm of the Mediterranean.',
    },
    {
      name: 'The blue city',
      location: 'Chefchaouen, Morocco',
      category: 'Culture & discovery',
      image:
        'https://images.unsplash.com/photo-1539020140153-e479b8c22e70?auto=format&fit=crop&w=1100&q=85',
      imageAlt: 'Blue painted streets in a mountain town',
      description: 'Wander quiet lanes, discover local craft and take in the Rif mountains.',
    },
    {
      name: 'Desert horizons',
      location: 'Merzouga, Morocco',
      category: 'Adventure',
      image:
        'https://images.unsplash.com/photo-1509316785289-025f5b846b35?auto=format&fit=crop&w=1100&q=85',
      imageAlt: 'Golden desert dunes stretching into the distance',
      description: 'Follow the dunes into wide-open landscapes and unforgettable sunsets.',
    },
  ];

  readonly features = [
    {
      icon: 'lucideCompass',
      eyebrow: 'For every kind of traveler',
      title: 'Find a place that feels like yours.',
      description:
        'Explore inspiring places and experiences, from a slow coastal break to a new adventure.',
    },
    {
      icon: 'lucideUsers',
      eyebrow: 'For travel managers',
      title: 'Bring your experiences to life.',
      description:
        'Create destinations and shape the experiences you want more people to discover.',
    },
    {
      icon: 'lucideShieldCheck',
      eyebrow: 'A smoother journey',
      title: 'Keep the important details together.',
      description: 'A clear place to discover destinations and manage your travel experience.',
    },
  ];
}
