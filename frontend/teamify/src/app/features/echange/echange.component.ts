import { Component, computed, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Observable, catchError, forkJoin, of } from 'rxjs';
import { Etudiant, EtudiantsService } from '../../core/etudiants.service';
import {
    Appariement,
    Demande,
    EchangeService,
    Question,
    Quiz,
    Session
} from './echange.service';
import { HistoriqueComponent } from './historique.component';

@Component({
    selector: 'app-echange',
    imports: [HistoriqueComponent],
    template: `
    <div class="page">
    <div>
    <h2>Échange de compétences</h2>

    <p>
      Connecté : <b>{{ nomDe(moi()) }}</b>
      <button class="puce" (click)="charger()">Actualiser</button>
    </p>

    @if (erreur()) {
      <p class="erreur">{{ erreur() }}</p>
    }

    @if (info()) {
      <p class="info">{{ info() }}</p>
    }

    <div class="grille">
      <section>
        <h3>Choisissez la compétence à apprendre</h3>
        <select #apprendre>
          <option value="">Choisir une compétence…</option>
          @for (c of proposees(); track c) {
            <option [value]="c">{{ c }}</option>
          }
        </select>
      </section>

      <section>
        <h3>Choisissez la compétence à offrir</h3>
        <select #offrir>
          <option value="">Choisir une compétence…</option>
          @for (c of miennes(); track c) {
            <option [value]="c">{{ c }}</option>
          }
        </select>
      </section>
    </div>

    <button
      class="btn"
      [disabled]="!moi()"
      (click)="creer(apprendre.value, offrir.value)">
      Trouver un partenaire
    </button>

    <div class="grille">

      <!-- MES DEMANDES -->
      <section>
        <h3>Mes demandes</h3>

        @for (d of mesDemandes(); track d.id) {
          <article>
            Apprendre <b>{{ d.competenceRecherchee }}</b>
            · Offrir <b>{{ d.competenceProposee }}</b>
            <br>
            {{ d.statut }}
          </article>
        } @empty {
          <p>Aucune demande.</p>
        }
      </section>

      <!-- MES APPARIEMENTS -->
      <section>
        <h3>Vos correspondances actuelles</h3>

        @for (m of mesAppariements(); track m.id) {
          <article>
            <b>Correspondance n° {{ m.id }}</b>
            ({{ m.scoreCompatibilite }} %) · {{ m.statut }}
            <br>

            Vous apprenez :
            {{ moiDans(m).competenceRecherchee }}
            · Vous offrez :
            {{ moiDans(m).competenceProposee }}
            <br>

            Partenaire : {{ nomDe(partenaire(m)) }}
            @if (equipeCommune(partenaire(m)); as equipe) {
              <br><b class="coequipier">★ Votre coéquipier ({{ equipe }}) : prioritaire</b>
            }
            <br>

            @if (m.statut === 'PROPOSE') {

              @if (jAiAccepte(m)) {
                <i>En attente de votre partenaire…</i>
              } @else {
                <button
                  class="puce"
                  (click)="agir(api.repondre(m.id, 'confirmer', moi()))">
                  Confirmer
                </button>
              }

              <button
                class="puce"
                (click)="agir(api.repondre(m.id, 'refuser', moi()))">
                Refuser
              </button>
            }

            @if (m.statut === 'CONFIRME' && !aUneSession(m.id)) {
              <br>
              <input #date type="datetime-local">

              <button
                class="puce"
                (click)="planifier(m.id, date.value)">
                Proposer cette date
              </button>
            }
          </article>
        } @empty {
          <p>Aucune correspondance.</p>
        }
      </section>

      <!-- MES SESSIONS -->
      <section>
        <h3>Mes sessions</h3>

        @for (s of mesSessions(); track s.id) {
          <article>
            <b>Session n° {{ s.id }}</b>
            · {{ s.statut }}
            <br>

            {{ s.dateProgrammee.replace('T', ' ') }}
            <br>

            @if (s.statut === 'PROPOSEE') {
              Proposée par {{ nomDe(s.proposePar) }}
              <br>

              @if (s.proposePar !== moi()) {
                <button
                  class="puce"
                  (click)="agir(api.agirSession(s.id, 'accepter', moi()))">
                  Accepter
                </button>

                <button
                  class="puce"
                  (click)="agir(api.agirSession(s.id, 'annuler', moi()))">
                  Refuser
                </button>
              } @else {
                <button
                  class="puce"
                  (click)="agir(api.agirSession(s.id, 'annuler', moi()))">
                  Retirer
                </button>
              }
            }

            @if (s.statut === 'PROGRAMMEE') {
              <button
                class="puce"
                [disabled]="!datePassee(s)"
                title="Disponible après la date de la session"
                (click)="agir(api.agirSession(s.id, 'terminer', moi()))">
                Terminer
              </button>

              <button
                class="puce"
                (click)="agir(api.agirSession(s.id, 'annuler', moi()))">
                Annuler
              </button>
            }

            @if (s.statut === 'PROPOSEE' || s.statut === 'PROGRAMMEE') {
              <br>
              <input #nouvelle type="datetime-local">
              <button class="puce" (click)="modifier(s.id, nouvelle.value)">
                Modifier la date
              </button>
            }

            @if (s.statut === 'ANNULEE') {
              <button class="puce" (click)="supprimer(s.id)">Supprimer</button>
            }
          </article>
        } @empty {
          <p>Aucune session.</p>
        }
      </section>

      <!-- MES QUIZ -->
      <section>
        <h3>Vos quiz actuels</h3>

        @for (q of mesQuiz(); track q.id) {
          <article>
            <b>{{ q.competenceTestee }}</b>
            · {{ q.statut }}

            @if (q.score !== null) {
              · {{ q.score }} %
            }

            @if (q.statut === 'A_PASSER') {
              <button class="puce" (click)="ouvrir(q.id)">
                Ouvrir
              </button>
            }
          </article>
        } @empty {
          <p>Aucun quiz.</p>
        }
      </section>

    </div>

    <!-- QUESTIONS DU QUIZ -->
    @if (questions().length) {
      <section>
        @for (q of questions(); track q.id; let i = $index) {
          <article>
            <b>{{ q.enonce }}</b>
            <br>

            @for (o of q.options; track $index) {
              <label>
                <input
                  type="radio"
                  [name]="'q' + q.id"
                  (change)="repondreQuestion(i, $index)">
                {{ o }}
              </label>
              <br>
            }
          </article>
        }

        <button
          class="btn"
          [disabled]="nbReponses() < questions().length"
          (click)="valider()">
          Valider le quiz
        </button>
      </section>
    }
    </div>

    <app-historique [quiz]="mesQuiz()" [moi]="moi()" />
    </div>
  `,

    styles: `
    .page {
      display: grid;
      grid-template-columns: minmax(0, 1fr) 300px;
      gap: 1.5rem;
      align-items: start;
    }

    @media (max-width: 900px) {
      .page { grid-template-columns: 1fr; }
    }

    .grille {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
      gap: 1.5rem;
      margin: 1rem 0;
    }

    .puce {
      font: inherit;
      color: var(--craie);
      background: none;
      border: 2px solid var(--trait);
      border-radius: 20px;
      padding: .2rem .9rem;
      margin: .25rem;
      cursor: pointer;
      transition: .2s;
    }

    .puce.choisi {
      background: var(--rouge);
      border-color: var(--rouge);
      color: #fff;
    }

    .puce:disabled {
      opacity: .3;
      cursor: default;
    }

    article {
      border: 2px dashed var(--trait);
      border-radius: 8px;
      padding: .6rem .9rem;
      margin-bottom: .6rem;
    }

    input {
      margin-right: .5rem;
    }

    select {
      font: inherit;
      color: var(--craie);
      background: var(--board);
      border: 2px solid var(--trait);
      border-radius: 8px;
    }

    .erreur {
      color: var(--rouge);
    }

    .coequipier {
      color: var(--rouge);
    }

    .info {
      animation: apparition .4s ease;
    }
  `
})
export class EchangeComponent {

    api = inject(EchangeService);

    private profils = inject(EtudiantsService);

    etudiants = signal<Etudiant[]>([]);

    moi = signal<string>(
        JSON.parse(sessionStorage.getItem('etudiant') ?? '{}').id ?? ''
    );

    demandes = signal<Demande[]>([]);
    appariements = signal<Appariement[]>([]);
    sessions = signal<Session[]>([]);
    quiz = signal<Quiz[]>([]);
    equipes = signal<{ affectations: { idEtudiant: string; idEquipe: string; nomEquipe: string }[] }[]>([]);

    equipeCommune(id: string): string | null {
        for (const e of this.equipes()) {
            const mien = e.affectations.find(a => a.idEtudiant === this.moi());
            if (mien && e.affectations.some(a => a.idEtudiant === id && a.idEquipe === mien.idEquipe)) {
                return mien.nomEquipe;
            }
        }
        return null;
    }

    miennes = signal<string[]>([]);
    questions = signal<Question[]>([]);

    nbReponses = signal(0);

    erreur = signal('');
    info = signal('');

    private reponses: number[] = [];
    private quizOuvert = 0;

    // compétences des autres étudiants (profiling), sans les miennes
    proposees = signal<string[]>([]);

    // FILTRAGE DES DONNÉES

    mesDemandes = computed(() =>
        this.demandes().filter(d => d.idEtudiant === this.moi())
    );

    mesAppariements = computed(() =>
        this.appariements().filter(m => this.concerne(m))
    );

    mesSessions = computed(() =>
        this.sessions().filter(s => this.concerne(s.appariement))
    );

    mesQuiz = computed(() =>
        this.quiz().filter(q => q.idEtudiant === this.moi())
    );

    connues = computed(() =>
        [...new Set(this.demandes().map(d => d.competenceProposee))]
    );

    constructor() {
        this.chargerEtudiants();
    }

    // CHARGEMENT DES ÉTUDIANTS

    private chargerEtudiants() {
        this.profils.lister().subscribe({
            next: l => {
                this.etudiants.set(l);
                this.charger();
            },
            error: e => this.echec(e)
        });
    }

    // VÉRIFICATION DE L'APPARIEMENT

    private concerne = (m: Appariement) =>
        m.demandeA.idEtudiant === this.moi() ||
        m.demandeB.idEtudiant === this.moi();

    moiDans(m: Appariement) {
        return m.demandeA.idEtudiant === this.moi()
            ? m.demandeA
            : m.demandeB;
    }

    // NOM DE L'ÉTUDIANT

    nomDe(id: string | null): string {
        if (!id) {
            return '…';
        }

        const etudiant = this.etudiants().find(
            etudiant => etudiant.id === id
        );

        return etudiant
            ? `${etudiant.prenom} ${etudiant.nom}`
            : '…';
    }

    // PARTENAIRE

    partenaire(m: Appariement) {
        return m.demandeA.idEtudiant === this.moi()
            ? m.demandeB.idEtudiant
            : m.demandeA.idEtudiant;
    }

    // EST-CE QUE J'AI DÉJÀ ACCEPTÉ ?

    jAiAccepte(m: Appariement) {
        return (
            m.demandeA.idEtudiant === this.moi()
                ? m.accepteA
                : m.accepteB
        ) === true;
    }

    // VÉRIFIER SI UNE SESSION EXISTE

    aUneSession(id: number) {
        return this.sessions().some(
            s => s.appariement.id === id && s.statut !== 'ANNULEE'
        );
    }

    // CHARGEMENT DES DONNÉES

    charger() {
        this.erreur.set('');

        this.lire(
            this.api.demandes(),
            v => this.demandes.set(v)
        );

        this.lire(
            this.api.appariements(),
            v => this.appariements.set(v)
        );

        this.lire(
            this.api.sessions(),
            v => this.sessions.set(v)
        );

        this.lire(
            this.api.quiz(),
            v => this.quiz.set(v)
        );

        this.lire(
            this.api.equipes(),
            v => this.equipes.set(v)
        );

        this.chargerCompetences();
    }

    // COMPÉTENCES DEPUIS PROFILING

    private chargerCompetences() {
        this.miennes.set([]);
        this.proposees.set([]);

        // one request per student; a failing one counts as an empty list
        forkJoin(
            this.etudiants().map(e =>
                this.api.competences(e.id).pipe(catchError(() => of([])))
            )
        ).subscribe(listes => {
            const miennes: string[] = [];
            const autres = new Map<string, string>(); // lowercase -> name

            listes.forEach((liste, i) => {
                for (const c of liste) {
                    if (this.etudiants()[i].id === this.moi()) {
                        miennes.push(c.nom);
                    } else {
                        autres.set(c.nom.trim().toLowerCase(), c.nom.trim());
                    }
                }
            });

            for (const nom of miennes) {
                autres.delete(nom.trim().toLowerCase());
            }

            this.miennes.set(miennes);
            this.proposees.set([...autres.values()].sort());
        });
    }

    // LECTURE DES DONNÉES

    private lire<T>(
        source: Observable<T>,
        ok: (v: T) => void
    ) {
        source.subscribe({
            next: ok,
            error: e => this.echec(e)
        });
    }

    // GESTION DES ERREURS

    private echec(e: HttpErrorResponse) {
        this.info.set('');

        this.erreur.set(
            `Erreur ${e.status} : ${
                e.error?.message ??
                'serveur indisponible ou demande refusée'
            }`
        );
    }

    // ACTIONS API

    agir(action: Observable<unknown>) {
        this.erreur.set('');
        this.info.set('Veuillez patienter…');

        action.subscribe({
            next: () => {
                this.info.set('Opération réussie.');
                this.charger();
            },
            error: e => this.echec(e)
        });
    }

    // CRÉER UNE DEMANDE

    creer(apprendre: string, offrir: string) {
        if (!apprendre.trim() || !offrir.trim()) {
            this.erreur.set('Remplissez les deux compétences.');
            return;
        }

        this.agir(
            this.api.creerDemande({
                idEtudiant: this.moi(),
                competenceRecherchee: apprendre.trim(),
                competenceProposee: offrir.trim(),
                niveauPropose: 3
            })
        );
    }

    // PLANIFIER UNE SESSION

    planifier(id: number, date: string) {
        if (!date) {
            this.erreur.set('Choisissez une date.');
            return;
        }

        this.agir(
            this.api.planifier(id, this.moi(), {
                dateProgrammee: date,
                mode: 'PRESENTIEL'
            })
        );
    }

    // MODIFIER / SUPPRIMER UNE SESSION

    datePassee(s: Session) {
        return new Date(s.dateProgrammee) <= new Date();
    }

    modifier(id: number, date: string) {
        if (!date) {
            this.erreur.set('Choisissez une date.');
            return;
        }

        this.agir(
            this.api.modifierSession(id, this.moi(), { dateProgrammee: date })
        );
    }

    supprimer(id: number) {
        if (confirm('Supprimer cette session annulée ?')) {
            this.agir(this.api.supprimerSession(id, this.moi()));
        }
    }

    // OUVRIR UN QUIZ

    ouvrir(id: number) {
        this.quizOuvert = id;

        this.reponses = [];

        this.nbReponses.set(0);
        this.questions.set([]);

        this.info.set('Chargement des questions…');

        this.api.generer(id).subscribe({
            next: () => {
                this.lire(
                    this.api.questions(id),
                    v => {
                        this.questions.set(v);
                        this.info.set(
                            v.length ? '' : 'Aucune question disponible.'
                        );
                    }
                );
            },
            error: e => this.echec(e)
        });
    }

    // RÉPONDRE AUX QUESTIONS

    repondreQuestion(i: number, choix: number) {
        this.reponses[i] = choix;

        this.nbReponses.set(
            this.reponses.filter(r => r !== undefined).length
        );
    }

    // VALIDER LE QUIZ

    valider() {
        this.agir(
            this.api.passer(this.quizOuvert, this.reponses)
        );

        this.questions.set([]);
    }
}