import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { Etudiant, EtudiantsService } from '../../core/etudiants.service';
import { Classe, Cours, Demande, Equipe, GroupesService, Projet, Version } from './groupes.service';

@Component({
    selector: 'app-groupes',
    imports: [FormsModule],
    templateUrl: './groupes.component.html',
    styleUrl: './groupes.component.css',
})
export class GroupesComponent {
    private api = inject(GroupesService);

    etudiants = signal<Etudiant[]>([]);
    onglet = signal<'classes' | 'projets' | 'groupes'>('classes');
    erreur = signal('');
    journal = signal<string[]>([]);
    groupesMl = signal<{ numeroGroupe: number; membres: { idEtudiant: string }[] }[]>([]);
    recues = signal<{ id_etudiant: string; nom_equipe: string; version_id: string }[]>([]);
    cours = signal<Cours[]>([]);
    classes = signal<Classe[]>([]);
    projets = signal<Projet[]>([]);
    demandes = signal<Demande[]>([]);
    versions = signal<Version[]>([]);

    c = { code: '', nom: '', enseignantId: '' };
    cl = { nom: '', anneeUniversitaire: '2026-2027', courseId: '' };
    p = { titre: '', dateLimite: '', tailleEquipeMin: 2, tailleEquipeMax: 4, classeId: '' };
    d = { projetId: '', demandeur: '' };

    constructor() {
        inject(EtudiantsService).lister().subscribe({
            next: l => this.etudiants.set(l),
            error: () => this.erreur.set('Noms indisponibles : vérifiez le service de profiling.'),
        });
        this.charger();
    }

    nom(id: string) {
        const e = this.etudiants().find(x => x.id === id);
        return e ? `${e.prenom} ${e.nom}` : id;
    }

    nonInscrits(c: Classe) { return this.etudiants().filter(e => !c.etudiantIds.includes(e.id)); }

    /** Chaque liste se charge seule : un service en panne ne bloque pas les autres. */
    charger() {
        const lire = <T>(url: string, cible: { set(v: T): void }) =>
            this.api.get<T>(url).subscribe({ next: v => cible.set(v), error: e => this.afficher(e) });
        lire('courses', this.cours);
        lire('courses/classes', this.classes);
        lire('courses/projets', this.projets);
        lire('groups/demandes', this.demandes);
        lire('groups/versions', this.versions);
    }

    recuesDe(versionId: string) { return this.recues().filter(a => a.version_id === versionId); }
    classeNom(id: string) { return this.classes().find(x => x.id === id)?.nom ?? id; }

    ajouter(url: string, corps: unknown = {}) {
        let note = 'Action enregistrée.';
        if (url.endsWith('/etudiants')) {
            note = 'SYNCHRONE : MS3 a vérifié l’étudiant auprès du profiling.';
        } else if (url.endsWith('/publier')) {
            note = 'ASYNCHRONE : messages envoyés à RabbitMQ (groupesQueue, gamificationQueue, teamify.events).';
        }
        this.executer(this.api.post(url, corps), note);
    }

    supprimer(url: string) {
        if (confirm('Confirmer la suppression ?')) this.executer(this.api.delete(url), 'Suppression effectuée.');
    }

    projet(id: string) { return this.projets().find(p => p.id === id); }
    classeDuProjet(projetId: string) { return this.classes().find(c => c.id === this.projet(projetId)?.classeId); }
    versionsDe(demandeId: string) { return this.versions().filter(v => v.demandeId === demandeId); }

    /** Étudiants de la classe qui ne sont dans aucune équipe de la version. */
    libres(d: Demande, v: Version) {
        const pris = new Set(v.equipes.flatMap(e => e.etudiantIds));
        return (this.classeDuProjet(d.projetId)?.etudiantIds ?? []).filter(id => !pris.has(id));
    }

    /** Répartit la classe en équipes équilibrées respectant la taille du projet. */
    generer(d: Demande) {
        const p = this.projet(d.projetId);
        const ids = this.classeDuProjet(d.projetId)?.etudiantIds ?? [];
        const n = p ? Math.ceil(ids.length / p.tailleEquipeMax) : 0;
        if (!p || !n || Math.floor(ids.length / n) < p.tailleEquipeMin) {
            this.erreur.set('Répartition impossible avec ce nombre d’étudiants et ces tailles d’équipe.');
            return;
        }
        const equipes = Array.from({ length: n }, (_, i) => ({
            nom: `Équipe ${i + 1}`, embleme: null, etudiantIds: ids.filter((_, j) => j % n === i),
        }));
        this.ajouter('groups/versions', { demandeId: d.id, source: 'MANUELLE', equipes });
    }

    deplacer(v: Version, source: Equipe, idEtudiant: string, equipeCibleId: string) {
        if (equipeCibleId) {
            this.ajouter(`groups/versions/${v.id}/deplacer`, { idEtudiant, equipeSourceId: source.id, equipeCibleId });
        }
    }

    /** Synchrone : MS3 interroge le service ML et attend sa réponse. */
    consulterMl(id: string) {
        if (!id) return;
        this.erreur.set('');
        this.groupesMl.set([]);
        this.api.get<{ numeroGroupe: number; membres: { idEtudiant: string }[] }[]>(`groups/ml/results/${id}/groups`)
            .subscribe({ next: g => this.groupesMl.set(g), error: e => this.afficher(e) });
    }

    /** Lit ce que le service analytics a reçu par RabbitMQ. */
    voirRecues() {
        this.erreur.set('');
        this.api.get<{ id_etudiant: string; nom_equipe: string; version_id: string }[]>('analytics/affectations')
            .subscribe({ next: l => this.recues.set(l), error: e => this.afficher(e) });
    }

    private executer(requete: Observable<unknown>, note: string) {
        this.erreur.set('');
        this.journal.set([]);
        requete.subscribe({
            next: () => {
                this.journal.set([note]);
                this.charger();
            },
            error: e => this.afficher(e),
        });
    }

    private afficher(e: HttpErrorResponse) {
        this.erreur.set(e.error?.message ?? e.error?.detail ?? `Erreur ${e.status} : requête refusée ou service indisponible.`);
    }
}