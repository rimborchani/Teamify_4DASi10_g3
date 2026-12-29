import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { Profil, Role } from './profil.models';
import { ProfilService } from './profil.service';

@Component({
  selector: 'app-profil',
  standalone: true,
  imports: [DatePipe, DecimalPipe],
  templateUrl: './profil.component.html',
  styleUrl: './profil.component.css',
})
export class ProfilComponent implements OnInit {
  private readonly service = inject(ProfilService);

  readonly profil = signal<Profil | null>(null);
  readonly erreur = signal(false);
  readonly photoCassee = signal(false);
  readonly niveaux = [1, 2, 3, 4, 5];
  readonly roles: Record<Role, string> = {
    ETUDIANT: 'Étudiant',
    ENSEIGNANT: 'Enseignant',
    ADMINISTRATEUR: 'Administrateur',
  };

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.erreur.set(false);
    this.photoCassee.set(false);
    this.service.getMonProfil().subscribe({
      next: (p) => this.profil.set(p),
      error: () => this.erreur.set(true),
    });
  }

  initiales(p: Profil): string {
    return `${p.prenom?.[0] ?? ''}${p.nom?.[0] ?? ''}`.toUpperCase();
  }
}
