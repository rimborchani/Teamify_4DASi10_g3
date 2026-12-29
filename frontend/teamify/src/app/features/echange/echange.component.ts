import { Component, computed, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Etudiant, EtudiantsService } from '../../core/etudiants.service';
import { Appariement, Demande, EchangeService, Question, Quiz, Session } from './echange.service';
import {COMPETENCES} from "../profil/competence";

@Component({
  selector: 'app-echange',
  template: `
    <h2>Échange de compétences</h2>
    <p>Je suis :
      <select (change)="changer($any($event.target).value)">
        @for (e of etudiants(); track e.id) { <option [value]="e.id">{{ e.prenom }} {{ e.nom }}</option> }
      </select>
      <button class="puce" (click)="charger()">Actualiser</button>
    </p>
    @if (erreur()) { <p class="erreur">{{ erreur() }}</p> }
    @if (info()) { <p class="info">{{ info() }}</p> }

    <div class="grille">
        <section><h3>Choisissez la compétence à apprendre</h3>
            <select #apprendre>
                <option value="">Choisir une compétence…</option>
                @for (c of competences; track c) { <option [value]="c">{{ c }}</option> }
            </select>
        </section>
      <section><h3>Choisissez la compétence à offrir</h3>
          <select #offrir>
              <option value="">Choisir une compétence…</option>
              @for (c of miennes().length ? miennes() : competences; track c) { <option [value]="c">{{ c }}</option> }
          </select>
      </section>
    </div>
    <button class="btn" [disabled]="!moi()" (click)="creer(apprendre.value, offrir.value)">Trouver un partenaire</button>

    <div class="grille">
      <section><h3>Mes demandes</h3>
        @for (d of mesDemandes(); track d.id) {
          <article>Apprendre <b>{{ d.competenceRecherchee }}</b> · Offrir <b>{{ d.competenceProposee }}</b><br>{{ d.statut }}</article>
        } @empty { <p>Aucune demande.</p> }
      </section>

      <section><h3>Vos correspondances actuelles</h3>
        @for (m of mesAppariements(); track m.id) {
          <article><b>Correspondance n° {{ m.id }}</b> ({{ m.scoreCompatibilite }} %) · {{ m.statut }}<br>
            Vous apprenez : {{ moiDans(m).competenceRecherchee }} · Vous offrez : {{ moiDans(m).competenceProposee }}<br>
            @if (m.statut === 'PROPOSE') {
              <button class="puce" (click)="agir(api.repondre(m.id, 'confirmer'))">Confirmer</button>
              <button class="puce" (click)="agir(api.repondre(m.id, 'refuser'))">Refuser</button>
            }
            @if (m.statut === 'CONFIRME') {
              <input #date type="datetime-local">
              <button class="puce" (click)="planifier(m.id, date.value)">Planifier la session</button>
            }
          </article>
        } @empty { <p>Aucune correspondance.</p> }
      </section>

      <section><h3>Mes sessions</h3>
        @for (s of mesSessions(); track s.id) {
          <article><b>Session n° {{ s.id }}</b> · {{ s.statut }}<br>{{ s.dateProgrammee.replace('T', ' ') }}<br>
            @if (s.statut === 'PROGRAMMEE') { <button class="puce" (click)="agir(api.terminer(s.id))">Terminer</button> }
          </article>
        } @empty { <p>Aucune session.</p> }
      </section>

      <section><h3>Vos quiz actuels</h3>
        @for (q of mesQuiz(); track q.id) {
          <article><b>{{ q.competenceTestee }}</b> · {{ q.statut }}
            @if (q.score !== null) { · {{ q.score }} % }
            @if (q.statut === 'A_PASSER') { <button class="puce" (click)="ouvrir(q.id)">Ouvrir</button> }
          </article>
        } @empty { <p>Aucun quiz.</p> }
      </section>
    </div>

    @if (questions().length) {
      <section>
        @for (q of questions(); track q.id; let i = $index) {
          <article><b>{{ q.enonce }}</b><br>
            @for (o of q.options; track $index) {
              <label><input type="radio" [name]="'q' + q.id" (change)="repondreQuestion(i, $index)"> {{ o }}</label><br>
            }
          </article>
        }
        <button class="btn" [disabled]="nbReponses() < questions().length" (click)="valider()">Valider le quiz</button>
      </section>
    }`,
  styles: `
    .grille { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 1.5rem; margin: 1rem 0; }
    .puce { font: inherit; color: var(--craie); background: none; border: 2px solid var(--trait); border-radius: 20px; padding: .2rem .9rem; margin: .25rem; cursor: pointer; transition: .2s; }
    .puce.choisi { background: var(--rouge); border-color: var(--rouge); color: #fff; }
    .puce:disabled { opacity: .3; cursor: default; }
    article { border: 2px dashed var(--trait); border-radius: 8px; padding: .6rem .9rem; margin-bottom: .6rem; }
    input { margin-right: .5rem; }
    select { font: inherit; color: var(--craie); background: var(--board); border: 2px solid var(--trait); border-radius: 8px; }
    .erreur { color: var(--rouge); }
    .info { animation: apparition .4s ease; }`,
})
export class EchangeComponent {
  api = inject(EchangeService);
  private profils = inject(EtudiantsService);
  etudiants = signal<Etudiant[]>([]);
  moi = signal('');
  demandes = signal<Demande[]>([]);
  appariements = signal<Appariement[]>([]);
  sessions = signal<Session[]>([]);
  quiz = signal<Quiz[]>([]);
  miennes = signal<string[]>([]);
  questions = signal<Question[]>([]);
  nbReponses = signal(0);
  erreur = signal('');
  info = signal('');
  private reponses: number[] = [];
  private quizOuvert = 0;
    competences = COMPETENCES;

  mesDemandes = computed(() => this.demandes().filter(d => d.idEtudiant === this.moi()));
  mesAppariements = computed(() => this.appariements().filter(m => this.concerne(m)));
  mesSessions = computed(() => this.sessions().filter(s => this.concerne(s.appariement)));
  mesQuiz = computed(() => this.quiz().filter(q => q.idEtudiant === this.moi()));
  connues = computed(() => [...new Set(this.demandes().map(d => d.competenceProposee))]);

  constructor() { this.chargerEtudiants(); }

  private chargerEtudiants() {
    this.profils.lister().subscribe({
      next: l => {
        this.etudiants.set(l);
        if (l.length) { this.moi.set(l[0].id); this.charger(); }
        else this.erreur.set('Aucun étudiant dans la base du service profiling.');
      },
      error: e => this.echec(e),
    });
  }

  private concerne = (m: Appariement) => m.demandeA.idEtudiant === this.moi() || m.demandeB.idEtudiant === this.moi();
  moiDans(m: Appariement) { return m.demandeA.idEtudiant === this.moi() ? m.demandeA : m.demandeB; }

  changer(id: string) { this.moi.set(id); this.questions.set([]); this.info.set(''); this.charger(); }

  charger() {
    if (!this.moi()) { this.chargerEtudiants(); return; }
    this.erreur.set('');
    this.lire(this.api.demandes(), v => this.demandes.set(v));
    this.lire(this.api.appariements(), v => this.appariements.set(v));
    this.lire(this.api.sessions(), v => this.sessions.set(v));
    this.lire(this.api.quiz(), v => this.quiz.set(v));
    this.miennes.set([]);
    // facultatif : si profiling est arrêté, on saisit la compétence à la main
    this.api.competences(this.moi()).subscribe({ next: v => this.miennes.set(v.map(c => c.nom)), error: () => {} });
  }

  private lire<T>(source: Observable<T>, ok: (v: T) => void) {
    source.subscribe({ next: ok, error: e => this.echec(e) });
  }

  private echec(e: HttpErrorResponse) {
    this.info.set('');
    this.erreur.set(`Erreur ${e.status} : ${e.error?.message ?? 'serveur indisponible ou demande refusée'}`);
  }

  agir(action: Observable<unknown>) {
    this.erreur.set('');
    this.info.set('Veuillez patienter…');
    action.subscribe({ next: () => { this.info.set('Opération réussie.'); this.charger(); }, error: e => this.echec(e) });
  }

  creer(apprendre: string, offrir: string) {
    if (!apprendre.trim() || !offrir.trim()) { this.erreur.set('Remplissez les deux compétences.'); return; }
    this.agir(this.api.creerDemande({ idEtudiant: this.moi(), competenceRecherchee: apprendre.trim(), competenceProposee: offrir.trim(), niveauPropose: 3 }));
  }

  planifier(id: number, date: string) {
    if (!date) { this.erreur.set('Choisissez une date.'); return; }
    this.agir(this.api.planifier(id, { dateProgrammee: date, mode: 'PRESENTIEL' }));
  }

  ouvrir(id: number) {
    this.quizOuvert = id;
    this.reponses = [];
    this.nbReponses.set(0);
    this.questions.set([]);
    this.info.set('Chargement des questions…');
    this.api.generer(id).subscribe({
      next: () => this.lire(this.api.questions(id), v => { this.questions.set(v); this.info.set(v.length ? '' : 'Aucune question disponible.'); }),
      error: e => this.echec(e),
    });
  }

  repondreQuestion(i: number, choix: number) {
    this.reponses[i] = choix;
    this.nbReponses.set(this.reponses.filter(r => r !== undefined).length);
  }

  valider() {
    this.agir(this.api.passer(this.quizOuvert, this.reponses));
    this.questions.set([]);
  }
}
