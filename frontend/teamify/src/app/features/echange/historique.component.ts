import { Component, computed, inject, input, signal } from '@angular/core';
import { EchangeService, Ligne, Quiz } from './echange.service';

@Component({
    selector: 'app-historique',
    template: `
    <h3>Mon parcours</h3>

    <h4>Compétences apprises</h4>
    @for (c of apprises(); track c) {
      <p>✅ {{ c }}</p>
    } @empty { <p>Aucune pour le moment.</p> }

    <h4>Mes quiz passés</h4>
    @for (q of passes(); track q.id) {
      <button (click)="voir(q)">{{ q.competenceTestee }} · {{ q.score }} %</button>
    } @empty { <p>Aucun quiz passé.</p> }

    @if (choisi(); as c) {
      <h4>{{ c.competenceTestee }} : {{ c.score }} % ({{ c.statut }})</h4>
      @if (erreur()) { <p>{{ erreur() }}</p> }
      @for (l of lignes(); track $index) {
        <article>
          <b>{{ l.enonce }}</b>
          @if (l.choix === null) {
            <p>Réponse non enregistrée</p>
          } @else if (l.choix === l.bonne) {
            <p>✅ {{ l.options[l.choix] }}</p>
          } @else {
            <p>❌ Vous : {{ l.options[l.choix] }}</p>
            <p>✔ Correct : {{ l.options[l.bonne] }}</p>
          }
        </article>
      }
    }
  `,
    styles: `
    button { display: block; width: 100%; text-align: left; margin: .3rem 0;
             padding: .3rem .6rem; font: inherit; color: var(--craie); background: none;
             border: 2px solid var(--trait); border-radius: 8px; cursor: pointer; }
    article { border-bottom: 1px dashed var(--trait); padding: .5rem 0; }
  `
})
export class HistoriqueComponent {
    private api = inject(EchangeService);

    quiz = input<Quiz[]>([]);
    moi = input('');

    passes = computed(() => this.quiz().filter(q => q.statut !== 'A_PASSER'));
    apprises = computed(() => this.passes()
        .filter(q => q.statut === 'VALIDE')
        .map(q => q.competenceTestee)
        .filter((c, i, liste) => liste.indexOf(c) === i));

    choisi = signal<Quiz | null>(null);
    lignes = signal<Ligne[]>([]);
    erreur = signal('');

    voir(q: Quiz) {
        this.choisi.set(q);
        this.lignes.set([]);
        this.erreur.set('');
        this.api.correction(q.id, this.moi()).subscribe({
            next: l => this.lignes.set(l),
            error: () => this.erreur.set('Correction indisponible.')
        });
    }
}
