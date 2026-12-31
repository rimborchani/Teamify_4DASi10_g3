import { Component, inject } from '@angular/core';
import { ThemeService } from '../core/theme.service';

@Component({
  selector: 'app-theme-toggle',
  template: `<button (click)="theme.basculer()" [attr.aria-label]="theme.sombre() ? 'Mode clair' : 'Mode sombre'">{{ theme.sombre() ? '☼' : '☾' }}</button>`,
  styles: `button { background: none; border: 0; color: var(--craie); opacity: .6; font-size: 1.3rem; cursor: pointer; }
           button:hover { opacity: 1; }`,
})
export class ThemeToggleComponent { theme = inject(ThemeService); }
