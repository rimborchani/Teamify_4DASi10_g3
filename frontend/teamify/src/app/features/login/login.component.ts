import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { ThemeToggleComponent } from '../../shared/theme-toggle.component';

@Component({
  selector: 'app-login',
  imports: [FormsModule, ThemeToggleComponent],
  template: `
    <app-theme-toggle class="coin" />
    <form class="tableau" (ngSubmit)="connecter()">
      <h1>Teamify</h1>
      <p>Apprenez ensemble, partagez vos compétences.</p>
        <label>Nom <input name="nom" [(ngModel)]="nom" required></label>
        <label>Identifiant <input name="identifiant" [(ngModel)]="identifiant" required></label>
      @if (erreur()) { <p class="erreur">Identifiants incorrects.</p> }
      <button class="btn">Se connecter</button>
      
    </form>`,
  styles: `
    :host { display: grid; place-items: center; min-height: 100vh; padding: 1rem; }
    .coin { position: fixed; top: .5rem; right: 1rem; }
    form { display: flex; flex-direction: column; gap: .8rem; width: min(380px, 100%); animation: apparition .5s ease; }
    h1, p { margin: 0; text-align: center; }
    label { display: flex; flex-direction: column; }
    .erreur { color: var(--rouge); }
    details { font-size: .9rem; opacity: .8; }`,
})
export class LoginComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
    nom = ''; identifiant = '';
    erreur = signal(false);
    async connecter() {
        this.erreur.set(false);
        try {
            if (await this.auth.login(this.nom, this.identifiant)) this.router.navigateByUrl('/profil');
            else this.erreur.set(true);
        } catch {
            this.erreur.set(true);
        }
    }
}
