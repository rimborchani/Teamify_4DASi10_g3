
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable, forkJoin } from 'rxjs';

import { Etudiant, EtudiantsService } from '../../core/etudiants.service';

import {
    Classe,
    Cours,
    Demande,
    Equipe,
    GroupesService,
    Projet,
    Version
} from './groupes.service';

@Component({
    selector: 'app-groupes',
    standalone: true,
    imports: [FormsModule],
    templateUrl: './groupes.component.html',
    styleUrl: './groupes.component.css'
})
export class GroupesComponent {

    private api = inject(GroupesService);
    private etudiantsApi = inject(EtudiantsService);

    etudiants = signal<Etudiant[]>([]);
    onglet = signal<'classes' | 'projets' | 'groupes'>('classes');
    erreur = signal('');

    cours = signal<Cours[]>([]);
    classes = signal<Classe[]>([]);
    projets = signal<Projet[]>([]);
    demandes = signal<Demande[]>([]);
    versions = signal<Version[]>([]);

    c = {
        code: '',
        nom: '',
        enseignantId: ''
    };

    cl = {
        nom: '',
        anneeUniversitaire: '2026-2027',
        courseId: ''
    };

    p = {
        titre: '',
        dateLimite: '',
        tailleEquipeMin: 2,
        tailleEquipeMax: 4,
        classeId: ''
    };

    d = {
        projetId: '',
        demandeur: ''
    };

    constructor() {
        this.etudiantsApi.lister().subscribe({
            next: (liste) => this.etudiants.set(liste),
            error: () => this.erreur.set(
                'Noms indisponibles : vérifiez le service de profiling.'
            )
        });

        this.charger();
    }

    // Retourner le nom complet d'un étudiant
    nom(id: string): string {
        const etudiant = this.etudiants().find(e => e.id === id);

        return etudiant
            ? `${etudiant.prenom} ${etudiant.nom}`
            : id;
    }

    // Retourner les étudiants qui ne sont pas encore inscrits
    nonInscrits(classe: Classe): Etudiant[] {
        return this.etudiants().filter(
            e => !classe.etudiantIds.includes(e.id)
        );
    }

    // Charger les données depuis le backend
    charger(): void {
        forkJoin({
            cours: this.api.get<Cours[]>('courses'),
            classes: this.api.get<Classe[]>('courses/classes'),
            projets: this.api.get<Projet[]>('courses/projets'),
            demandes: this.api.get<Demande[]>('groups/demandes'),
            versions: this.api.get<Version[]>('groups/versions')
        }).subscribe({
            next: (resultat) => {
                this.cours.set(resultat.cours);
                this.classes.set(resultat.classes);
                this.projets.set(resultat.projets);
                this.demandes.set(resultat.demandes);
                this.versions.set(resultat.versions);
            },
            error: (e) => this.afficher(e)
        });
    }

    // Ajouter un élément
    ajouter(url: string, corps: unknown = {}): void {
        this.executer(this.api.post(url, corps));
    }

    // Supprimer un élément
    supprimer(url: string): void {
        if (confirm('Confirmer la suppression ?')) {
            this.executer(this.api.delete(url));
        }
    }

    // Retrouver un projet
    projet(id: string): Projet | undefined {
        return this.projets().find(p => p.id === id);
    }

    // Retrouver le nom d'une classe
    classeNom(id: string): string {
        const classe = this.classes().find(c => c.id === id);
        return classe ? classe.nom : id;
    }

    // Retrouver la classe associée à un projet
    classeDuProjet(projetId: string): Classe | undefined {
        const projet = this.projet(projetId);

        return this.classes().find(
            c => c.id === projet?.classeId
        );
    }

    // Récupérer les versions d'une demande
    versionsDe(demandeId: string): Version[] {
        return this.versions().filter(
            v => v.demandeId === demandeId
        );
    }

    // Étudiants qui ne sont affectés à aucune équipe
    libres(demande: Demande, version: Version): string[] {
        const etudiantsAffectes = new Set(
            version.equipes.flatMap(e => e.etudiantIds)
        );

        const etudiantsClasse =
            this.classeDuProjet(demande.projetId)?.etudiantIds ?? [];

        return etudiantsClasse.filter(
            id => !etudiantsAffectes.has(id)
        );
    }

    // Générer une répartition équilibrée
    generer(demande: Demande): void {
        const projet = this.projet(demande.projetId);

        const etudiants =
            this.classeDuProjet(demande.projetId)?.etudiantIds ?? [];

        if (!projet || etudiants.length === 0) {
            this.erreur.set(
                'Projet ou classe introuvable, ou classe vide.'
            );
            return;
        }

        if (
            projet.tailleEquipeMin < 1 ||
            projet.tailleEquipeMax < projet.tailleEquipeMin
        ) {
            this.erreur.set('Les tailles des équipes sont invalides.');
            return;
        }

        const nombreEquipes = Math.ceil(
            etudiants.length / projet.tailleEquipeMax
        );

        if (
            nombreEquipes === 0 ||
            Math.floor(etudiants.length / nombreEquipes) <
            projet.tailleEquipeMin
        ) {
            this.erreur.set(
                'Répartition impossible avec ce nombre d’étudiants et ces tailles d’équipe.'
            );
            return;
        }

        const equipes = Array.from(
            { length: nombreEquipes },
            (_, i) => ({
                nom: `Équipe ${i + 1}`,
                embleme: null,
                etudiantIds: etudiants.filter(
                    (_, j) => j % nombreEquipes === i
                )
            })
        );

        this.ajouter('groups/versions', {
            demandeId: demande.id,
            source: 'MANUELLE',
            equipes
        });
    }

    // Déplacer un étudiant vers une autre équipe
    deplacer(
        version: Version,
        source: Equipe,
        idEtudiant: string,
        equipeCibleId: string
    ): void {
        if (!equipeCibleId) {
            return;
        }

        this.ajouter(
            `groups/versions/${version.id}/deplacer`,
            {
                idEtudiant,
                equipeSourceId: source.id,
                equipeCibleId
            }
        );
    }

    // Exécuter une requête puis actualiser les données
    private executer(requete: Observable<unknown>): void {
        this.erreur.set('');

        requete.subscribe({
            next: () => this.charger(),
            error: (e) => this.afficher(e)
        });
    }

    // Afficher les erreurs du backend
    private afficher(e: HttpErrorResponse): void {
        this.erreur.set(
            e.error?.message ??
            e.error?.detail ??
            `Erreur ${e.status} : requête refusée ou service indisponible.`
        );
    }
}
