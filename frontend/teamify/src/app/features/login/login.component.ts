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
      <label>E-mail <input type="email" name="email" [(ngModel)]="email" required></label>
      <label>Mot de passe <input type="password" name="motDePasse" [(ngModel)]="motDePasse" required></label>
      @if (erreur()) { <p class="erreur">{{ erreur() }}</p> }
      <button class="btn">Se connecter</button>
    </form>`,
  styles: `
    :host { display: grid; place-items: center; min-height: 100vh; padding: 1rem; }
    .coin { position: fixed; top: .5rem; right: 1rem; }
    form { display: flex; flex-direction: column; gap: .8rem; width: min(380px, 100%); animation: apparition .5s ease; }
    h1, p { margin: 0; text-align: center; }
    label { display: flex; flex-direction: column; }
    .erreur { color: var(--rouge); }`,
})
export class LoginComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
  email = '';
  motDePasse = '';
  erreur = signal('');

  async connecter() {
    this.erreur.set('');
    try {
      await this.auth.login(this.email, this.motDePasse);
      this.router.navigateByUrl('/profil');
    } catch (e: any) {
      this.erreur.set(e.status === 401 ? 'E-mail ou mot de passe incorrect.' : 'Service indisponible.');
    }
  }
}
