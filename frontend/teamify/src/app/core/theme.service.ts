import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  readonly sombre = signal(localStorage.getItem('theme') !== 'clair');
  constructor() { this.appliquer(); }
  basculer() { this.sombre.update(v => !v); this.appliquer(); }
  private appliquer() {
    const t = this.sombre() ? 'sombre' : 'clair';
    document.documentElement.dataset['theme'] = t;
    localStorage.setItem('theme', t);
  }
}
