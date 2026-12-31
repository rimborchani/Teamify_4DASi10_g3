import { DatePipe } from '@angular/common';
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { Compte } from '../../core/auth.service';
import { Badge, BadgeObtenu, GamificationService, Niveau, Points, PointsEquipe, Ressource } from './gamification.service';

const CATALOGUES = [
    { cle: 'levels', titre: 'Niveaux', champs: [['nom', 'Nom', 'text'], ['pointsMinimum', 'Points min.', 'number'], ['pointsMaximum', 'Points max.', 'number']] },
    { cle: 'badges', titre: 'Badges', champs: [['nom', 'Nom', 'text'], ['description', 'Description', 'text']] },
    { cle: 'rules', titre: 'Règles', champs: [['nom', 'Nom', 'text'], ['evenement', 'Événement', 'text'], ['pointsAttribues', 'Points', 'number']] },
] as const;

@Component({
    selector: 'app-gamification',
    imports: [DatePipe],
    templateUrl: './gamification.component.html',
    styleUrl: './gamification.component.css',
})
export class GamificationComponent {
    private api = inject(GamificationService);
    moi: Compte = JSON.parse(sessionStorage.getItem('etudiant') ?? '{}');
    estStaff = this.moi.role !== 'ETUDIANT';
    catalogues = CATALOGUES;
    onglets = this.estStaff ? ['Classement', 'Attribuer', 'Configurer'] : ['Mon parcours', 'Classement'];
    onglet = signal(this.onglets[0]);

    chargement = signal(true);
    erreur = signal('');
    succes = signal('');
    regles = signal<any[]>([]);
    niveaux = signal<Niveau[]>([]);
    badges = signal<Badge[]>([]);
    obtenus = signal<BadgeObtenu[]>([]);
    points = signal<Points[]>([]);
    equipes = signal<PointsEquipe[]>([]);
    comptes = signal<Compte[]>([]);
    brouillons: Record<string, any> = { levels: {}, badges: {}, rules: {} };

    etudiants = computed(() => this.comptes().filter(c => c.role === 'ETUDIANT'));
    historique = computed(() => this.points().filter(p => p.studentId === this.moi.id)
        .sort((a, b) => (b.dateAttribution ?? '').localeCompare(a.dateAttribution ?? '')));
    total = computed(() => this.historique().reduce((s, p) => s + (p.points ?? 0), 0));
    echelle = computed(() => [...this.niveaux()].sort((a, b) => a.pointsMinimum - b.pointsMinimum));
    niveau = computed(() => this.echelle().filter(n => this.total() >= n.pointsMinimum).at(-1));
    suivant = computed(() => this.echelle().find(n => n.pointsMinimum > this.total()));
    mesBadges = computed(() => new Map(this.obtenus().filter(o => o.studentId === this.moi.id).map(o => [o.badge.id, o.dateObtention])));
    classement = computed(() => this.classer(this.points().map(p => [p.studentId, p.points])));
    classementEquipes = computed(() => this.classer(this.equipes().map(p => [p.teamId, p.points])));

    profil = signal('Vérification du profil…');
    affectation = signal('');

    constructor() {
        this.charger();
        this.profil.set(`${this.moi.prenom} ${this.moi.nom}`);
        // Asynchrone : les points d'un quiz arrivent par RabbitMQ, on relit donc régulièrement.
        const minuteur = setInterval(() => { if (['Mon parcours', 'Classement'].includes(this.onglet())) this.charger(); }, 5000);
        inject(DestroyRef).onDestroy(() => clearInterval(minuteur));
    }

    verifierAffectation(id: string) {
        this.affectation.set('Appel en cours…');
        this.api.affectation(id.trim()).subscribe({
            next: a => this.affectation.set(`Étudiant ${this.nom(a.idEtudiant)}, équipe ${a.idEquipe}`),
            error: e => this.affectation.set(typeof e.error === 'string' ? e.error : `Appel impossible (${e.status})`),
        });
    }

    private classer(lignes: [string, number][]) {
        const sommes = new Map<string, number>();
        for (const [id, p] of lignes) sommes.set(String(id), (sommes.get(String(id)) ?? 0) + (p ?? 0));
        return [...sommes].map(([id, total]) => ({ id, total })).sort((a, b) => b.total - a.total);
    }

    nom(id: string) {
        if (id === this.moi.id) return `${this.moi.prenom} ${this.moi.nom} (moi)`;
        const c = this.comptes().find(x => x.id === id);
        return c ? `${c.prenom} ${c.nom}` : `Étudiant ${id.slice(0, 6)}`;
    }

    liste(cle: string): any[] {
        return cle === 'levels' ? this.echelle() : cle === 'badges' ? this.badges() : this.regles();
    }

    charger() {
        this.api.tout().subscribe(d => {
            this.regles.set(d.rules ?? []);
            this.niveaux.set(d.levels ?? []);
            this.badges.set(d.badges ?? []);
            this.obtenus.set(d.obtenus ?? []);
            this.points.set(d.points ?? []);
            this.equipes.set(d.equipes ?? []);
            this.comptes.set(d.comptes ?? []);
            const echecs = this.api.echecs.filter(e => !e.startsWith('/api/admin/'));
            this.erreur.set(echecs.length ? `Données indisponibles : ${echecs.join(', ')}` : '');
            this.chargement.set(false);
        });
    }

    private envoyer(r: Ressource, valeur: any, message: string, apres: () => void) {
        this.succes.set('');
        this.api.enregistrer(r, valeur).subscribe({
            next: () => { apres(); this.succes.set(message); this.charger(); },
            error: () => this.erreur.set('Enregistrement impossible. Vérifiez les champs et que le service est démarré.'),
        });
    }

    sauver(cle: Ressource, ev: Event) {
        ev.preventDefault();
        this.envoyer(cle, this.brouillons[cle], 'Enregistré.', () => this.brouillons[cle] = {});
    }

    supprimer(cle: Ressource, v: any) {
        if (!confirm(`Supprimer « ${v.nom} » ?`)) return;
        this.api.supprimer(cle, v.id).subscribe({
            next: () => this.charger(),
            error: () => this.erreur.set(`« ${v.nom} » n’a pas pu être supprimé. Il est probablement déjà utilisé.`),
        });
    }

    attribuer(type: 'points' | 'badge' | 'equipe', ev: Event) {
        ev.preventDefault();
        const form = ev.target as HTMLFormElement;
        const f = Object.fromEntries(new FormData(form)) as Record<string, string>;
        const fini = () => form.reset();
        const maintenant = new Date().toISOString().slice(0, 19);
        if (type === 'badge')
            this.envoyer('student-badges', { studentId: f['id'], badge: { id: +f['badge'] }, dateObtention: maintenant }, 'Badge attribué.', fini);
        else if (type === 'points')
            this.envoyer('points', { studentId: f['id'], points: +f['points'], motif: f['motif'], dateAttribution: maintenant }, 'Points enregistrés. Un message est envoyé à Profiling.', fini);
        else
            this.envoyer('team-points', { teamId: f['id'].trim(), points: +f['points'], motif: f['motif'] }, 'Points d’équipe attribués.', fini);
    }
}