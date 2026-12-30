import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Subject, catchError, debounceTime, firstValueFrom, map, of, switchMap } from 'rxjs';

interface Cours { id: string; code: string; name: string; }
interface Option { valeur: string; libelle: string; }
interface Critere { critere: string; label: string; options: Option[]; }
interface Etudiant { id: string; nom: string; prenom: string; cgpa?: number | null; }
interface Recherche {
  existe: boolean; nom?: string; annee?: string; nombreEtudiants?: number;
  doublon?: boolean; suggestions: string[]; panne?: string;
}
interface Resultat {
  id: number; idClasse: string; nombreEtudiants: number; nombreGroupes: number;
  scoreEquilibre: number; avertissements: string[];
}
interface Membre { idEtudiant: string; nom: string; prenom: string; }
interface Groupe { numeroGroupe: number; membres: Membre[]; }

const API = '/api/ml';
const SAISIE = '\u005f\u005fsaisie\u005f\u005f';

@Component({
  selector: 'app-ml',
  template: `
    <h2>Générer les équipes</h2>

    @if (erreur()) { <p class="erreur" role="alert">{{ erreur() }}</p> }

    <section>
      <h3>1. Classe</h3>
      <div class="ligne">
        <label>Cours
          <select #c (change)="idCours.set(c.value)">
            <option value="">Choisir un cours…</option>
            @for (co of cours(); track co.id) {
              <option [value]="co.id">{{ co.code }} — {{ co.name }}</option>
            }
          </select>
        </label>
        <label>Classe
          <input #cl [value]="classe()" (input)="changerClasse(cl.value)" placeholder="Exemple : 4DAS10"
            autocomplete="off" aria-describedby="etat-classe" [attr.aria-invalid]="classeAbsente()"
            [class.invalide]="classeAbsente()" [class.valide]="classeValide()">
        </label>
        <button class="btn" type="button" [disabled]="occupe() || !classeValide()" (click)="importer()">
          Importer les étudiants
        </button>
        @if (!cours().length && !occupe()) {
          <button class="lien" type="button" (click)="charger()">Recharger les cours</button>
        }
      </div>
      <div id="etat-classe" aria-live="polite">
        @if (verification()) {
          <p class="avis">Recherche de la classe…</p>
        } @else if (recherche(); as r) {
          @if (r.panne) {
            <p class="erreur">Vérification impossible : {{ r.panne }}
              <button class="lien" type="button" (click)="changerClasse(classe())">Réessayer</button></p>
          } @else if (r.doublon) {
            <p class="erreur">Plusieurs classes s'appellent « {{ r.nom }} ». Corrigez les noms dans Course.</p>
          } @else if (r.existe) {
            <p class="ok">✓ Classe {{ r.nom }} trouvée ({{ r.annee }}, {{ r.nombreEtudiants }} étudiants)</p>
          } @else {
            <p class="erreur" role="alert">La classe « {{ classe().trim() }} » n'existe pas. Vérifiez le nom.
              @if (r.suggestions.length) {
                <br>Vouliez-vous dire :
                @for (n of r.suggestions; track n) {
                  <button class="lien" type="button" (click)="changerClasse(n)">{{ n }}</button>
                }
              }
            </p>
          }
        }
      </div>
      @if (etudiants().length) {
        <p>{{ etudiants().length }} étudiants importés :</p>
        <ul class="puces">
          @for (e of etudiants(); track e.id) { <li>{{ e.prenom }} {{ e.nom }}</li> }
        </ul>
      }
    </section>

    <section>
      <h3>2. Critères</h3>
      <div class="grille">
        @for (cr of criteres(); track cr.critere) {
          <label>{{ cr.label }}
            <select #s (change)="choisir(cr.critere, s.value)">
              <option value="">— Ne pas utiliser —</option>
              @for (o of cr.options; track o.valeur) { <option [value]="o.valeur">{{ o.libelle }}</option> }
            </select>
            @if (choix()[cr.critere] === saisie) {
              <input #v (input)="saisir(cr.critere, v.value)" placeholder="Votre valeur">
            }
          </label>
        }
      </div>
    </section>

    <button class="btn" type="button" [disabled]="occupe() || !classeValide()" (click)="generer()">
      {{ occupe() ? 'Veuillez patienter…' : 'Générer les équipes' }}
    </button>

    @if (resultat(); as r) {
      <section class="resultat" aria-live="polite">
        <h3>{{ r.nombreGroupes }} équipe(s) pour {{ r.nombreEtudiants }} étudiants</h3>
        <p>Classe {{ r.idClasse }} · Équilibre : <b>{{ pourcent(r.scoreEquilibre) }} %</b></p>
        @for (a of r.avertissements; track $index) { <p class="avis">{{ a }}</p> }
        <div class="grille">
          @for (g of groupes(); track g.numeroGroupe) {
            <article>
              <h4>Équipe {{ g.numeroGroupe }}</h4>
              <ul>
                @for (m of g.membres; track m.idEtudiant) { <li>{{ m.prenom }} {{ m.nom }}</li> }
              </ul>
            </article>
          }
        </div>
      </section>
    }`,
  styles: `
    section { margin-bottom: 1.5rem; }
    h3 { margin: 0 0 .6rem; }
    h4 { margin: 0 0 .4rem; color: var(--rouge); }
    label { display: flex; flex-direction: column; gap: .2rem; }
    select { font: inherit; color: var(--craie); background: var(--board); border: 2px dashed var(--trait);
      border-radius: 8px; padding: .4rem; max-width: 100%; }
    select:focus { border-color: var(--rouge); outline: 0; }
    .ligne { display: flex; flex-wrap: wrap; gap: 1.2rem; align-items: flex-end; }
    .grille { display: grid; grid-template-columns: repeat(auto-fill, minmax(min(100%, 240px), 1fr)); gap: 1rem; }
    .puces { list-style: none; display: flex; flex-wrap: wrap; gap: .5rem; padding: 0; margin: 0; }
    .puces li { border: 1px solid var(--trait); border-radius: 8px; padding: .1rem .7rem; }
    article { border: 2px dashed var(--trait); border-radius: 10px; padding: .9rem; }
    article ul { margin: 0; padding-left: 1.2rem; }
    .resultat { margin-top: 1.5rem; }
    .erreur { color: var(--rouge); border: 2px dashed var(--rouge); border-radius: 8px; padding: .5rem .9rem; }
    .invalide { border-color: var(--rouge); }
    .valide, .ok { border-color: #3fa66b; }
    .ok { color: #3fa66b; margin: .6rem 0; }
    #etat-classe .erreur { margin: .6rem 0; }
    .avis { opacity: .75; margin: .3rem 0; }
    .lien { font: inherit; color: var(--rouge); background: none; border: 0; cursor: pointer; text-decoration: underline; }`,
})
export class MlComponent implements OnInit {
  private http = inject(HttpClient);
  readonly saisie = SAISIE;

  cours = signal<Cours[]>([]);
  criteres = signal<Critere[]>([]);
  etudiants = signal<Etudiant[]>([]);
  resultat = signal<Resultat | null>(null);
  groupes = signal<Groupe[]>([]);

  idCours = signal('');
  classe = signal('');
  choix = signal<Record<string, string>>({});
  valeurs = signal<Record<string, string>>({});
  min = signal(3);
  cible = signal(4);
  max = signal(6);

  recherche = signal<Recherche | null>(null);
  verification = signal(false);
  classeValide = computed(() => !!this.recherche()?.existe && !this.recherche()?.doublon);
  classeAbsente = computed(() => !!this.recherche() && !this.recherche()?.panne && !this.classeValide());
  private saisies = new Subject<string>();

  occupe = signal(false);
  erreur = signal('');

  constructor() {
    // Attendre une pause de 400 ms, puis ne garder que la réponse de la dernière saisie
    this.saisies.pipe(
      debounceTime(400),
      switchMap(nom => nom
        ? this.http.get<Recherche>(API + '/classes/search', { params: { nom } }).pipe(
            catchError(e => of({ existe: false, suggestions: [], panne: this.message(e) })))
        : of(null)),
      map(r => r as Recherche | null),
      takeUntilDestroyed(),
    ).subscribe(r => { this.recherche.set(r); this.verification.set(false); });
  }

  ngOnInit() { this.charger(); }

  charger() {
    return this.executer(async () => {
      this.criteres.set(await firstValueFrom(this.http.get<Critere[]>(API + '/criteria')));
      this.cours.set(await firstValueFrom(this.http.get<Cours[]>(API + '/courses')));
    });
  }

  changerClasse(classe: string) {
    this.classe.set(classe);
    this.etudiants.set([]);
    this.recherche.set(null);
    this.verification.set(!!classe.trim());
    this.saisies.next(classe.trim());
  }
  choisir(critere: string, valeur: string) { this.choix.update(c => ({ ...c, [critere]: valeur })); }
  saisir(critere: string, valeur: string) { this.valeurs.update(v => ({ ...v, [critere]: valeur })); }
  pourcent(score: number) { return Math.round(score * 100); }

  importer() {
    this.etudiants.set([]);
    return this.executer(async () => {
      const classe = encodeURIComponent(this.classe().trim());
      this.etudiants.set(await firstValueFrom(this.http.get<Etudiant[]>(API + '/classes/' + classe + '/students')));
    });
  }

  generer() {
    const cours = this.cours().find(c => c.id === this.idCours());
    const criteres = Object.entries(this.choix()).filter(([, choix]) => choix)
      .map(([critere, choix]) => ({ critere, choix, saisie: choix === SAISIE ? this.valeurs()[critere] ?? '' : '' }));
    if (!cours) return this.erreur.set('Choisissez un cours.');
    if (!criteres.length) return this.erreur.set('Choisissez au moins un critère.');

    this.resultat.set(null);
    this.executer(async () => {
      const r = await firstValueFrom(this.http.post<Resultat>(API + '/generate-groups', {
        idClasse: this.classe().trim(), idCours: cours.id, cours: cours.code + ' — ' + cours.name, criteres,
        tailleMin: this.min(), tailleCible: this.cible(), tailleMax: this.max(),
      }));
      this.groupes.set(await firstValueFrom(this.http.get<Groupe[]>(API + '/results/' + r.id + '/groups')));
      this.resultat.set(r);
    });
  }

  private async executer(action: () => Promise<void>) {
    this.occupe.set(true);
    this.erreur.set('');
    try { await action(); }
    catch (e) { this.erreur.set(this.message(e)); }
    finally { this.occupe.set(false); }
  }

  // ML renvoie { erreur } ou, si le formulaire est invalide, { champ: [messages] }.
  private message(e: unknown): string {
    if (!(e instanceof HttpErrorResponse)) return 'Une erreur est survenue.';
    if (typeof e.error?.erreur === 'string') return e.error.erreur;
    if (e.status === 400 && e.error) return this.textes(e.error).join(' ');
    return 'Service ML indisponible. Vérifiez Eureka, la Gateway et ML, puis réessayez.';
  }

  private textes(v: unknown): string[] {
    return typeof v === 'string' ? [v] : v && typeof v === 'object' ? Object.values(v).flatMap(x => this.textes(x)) : [];
  }
}

