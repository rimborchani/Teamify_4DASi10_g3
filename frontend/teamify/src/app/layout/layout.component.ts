import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { ThemeToggleComponent } from '../shared/theme-toggle.component';

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ThemeToggleComponent],
  template: `
    <header><span class="logo">Teamify</span>
      <div><app-theme-toggle /><button class="sortie" (click)="sortir()">Déconnexion</button></div>
    </header>
    <div class="corps">
      <nav>
        @for (l of liens; track l.url) { <a [routerLink]="l.url" routerLinkActive="actif">{{ l.nom }}</a> }
      </nav>
      <main class="tableau"><router-outlet /></main>
    </div>`,
  styles: `
    :host { display: flex; flex-direction: column; height: 100vh; }
    header { display: flex; justify-content: space-between; align-items: center; padding: .4rem 1.2rem; }
    header div { display: flex; gap: .8rem; align-items: center; }
    .logo { font-family: Schoolbell, cursive; font-size: 1.4rem; color: var(--rouge); }
    .sortie { background: none; border: 0; color: var(--craie); opacity: .6; font: inherit; cursor: pointer; }
    .corps { flex: 1; display: flex; gap: 1rem; padding: 0 1rem 1rem; min-height: 0; }
    nav { width: 190px; display: flex; flex-direction: column; gap: .3rem; }
    nav a { color: var(--craie); text-decoration: none; padding: .5rem .8rem; border: 2px dashed transparent; border-radius: 8px; transition: .25s; }
    nav a:hover { transform: translateX(4px); }
    nav a.actif { border-color: var(--rouge); color: var(--rouge); }
    main { flex: 1; overflow: auto; }
    @media (max-width: 700px) { .corps { flex-direction: column; } nav { width: auto; flex-direction: row; overflow-x: auto; flex-shrink: 0; } }`,
})
export class LayoutComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
  liens = [
    { url: 'profil', nom: 'Profil' }, { url: 'groupes', nom: 'Groupes' }, { url: 'gamification', nom: 'Gamification' },
    { url: 'echange', nom: 'Échange de compétences' }, { url: 'feedback', nom: 'Retours' },
    { url: 'analytique', nom: 'Analytique' }, { url: 'ml', nom: 'Apprentissage auto (ML)' },
  ];
  sortir() { this.auth.logout(); this.router.navigateByUrl('/connexion'); }
}
