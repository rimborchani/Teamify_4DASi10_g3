import { Component, inject, signal } from '@angular/core';
import { Classe, GroupesService } from './groupes.service';

@Component({
    selector: 'app-groupes',
    template: `
        <h2>Groupes</h2>
        @if (erreur()) { <p>{{ erreur() }}</p> }
        <ul>
            @for (c of classes(); track c.id) {
                <li>{{ c.nom }} : {{ c.etudiantIds.length }} étudiant(s)</li>
            } @empty { <li>Aucune classe.</li> }
        </ul>`,
})
export class GroupesComponent {
    classes = signal<Classe[]>([]);
    erreur = signal('');

    constructor() {
        inject(GroupesService).classes().subscribe({
            next: c => this.classes.set(c),
            error: () => this.erreur.set('Service MS3 indisponible.'),
        });
    }
}