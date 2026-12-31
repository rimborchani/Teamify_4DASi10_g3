
import { CommonModule } from '@angular/common';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';

type Onglet = 'feedback' | 'social' | 'rapports';

interface Feedback {
  idFeedback?: number;
  evaluatorStudentId: string;
  studentId: string;
  groupId: string;
  communication: number;
  participation: number;
  responsibility: number;
  mutualHelp: number;
  groupAtmosphere: number;
  comment: string;
  confidential: boolean;
  createdAt?: string;
}

interface Interaction {
  idInteraction?: number;
  studentId: string;
  groupId: string;
  type: 'DISCUSSION' | 'SUGGESTION' | 'ACTIVITY';
  title: string;
  content: string;
  createdAt?: string;
  status?: string;
}

interface Rapport {
  idReport?: number;
  studentId: string;
  groupId: string;
  type: 'RELATIONAL_DIFFICULTY' | 'INAPPROPRIATE_CONTENT';
  description: string;
  reportedContentId: number;
  status?: string;
  createdAt?: string;
}

@Component({
  selector: 'app-feedback',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <main class="module-page">

      <header class="page-header">
        <div>
          <span class="eyebrow">COLLABORATION & COMMUNAUTÉ</span>
          <h1>Feedback & vie sociale</h1>
          <p>
            Échangez avec votre équipe, partagez vos avis et contribuez
            à une meilleure collaboration.
          </p>
        </div>
        <div class="group-indicator">
          <span class="group-dot"></span>
          {{ groupId ? 'Mon groupe est chargé' : 'Groupe non identifié' }}
        </div>
      </header>

      <!-- Navigation secondaire -->
      <nav class="module-tabs" aria-label="Navigation Feedback et vie sociale">
        <button
          type="button"
          class="tab-button"
          [class.active]="onglet() === 'feedback'"
          (click)="changerOnglet('feedback')">
          <span class="tab-icon">★</span>
          Feedback
        </button>

        <button
          type="button"
          class="tab-button"
          [class.active]="onglet() === 'social'"
          (click)="changerOnglet('social')">
          <span class="tab-icon">◎</span>
          Vie sociale
        </button>

        <button
          type="button"
          class="tab-button"
          [class.active]="onglet() === 'rapports'"
          (click)="changerOnglet('rapports')">
          <span class="tab-icon">⚑</span>
          Signalements
        </button>
      </nav>

      @if (errorMessage()) {
        <div class="notice error-notice">{{ errorMessage() }}</div>
      }

      @if (successMessage()) {
        <div class="notice success-notice">{{ successMessage() }}</div>
      }

      <!-- ONGLET FEEDBACK -->
      @if (onglet() === 'feedback') {
        <section class="content-section">
          <div class="section-title">
            <div>
              <span class="section-kicker">ÉVALUATION ENTRE PAIRS</span>
              <h2>Votre avis compte !</h2>
              <p>Évaluez la collaboration au sein de votre groupe.</p>
            </div>
          </div>

          <div class="content-grid">
            <section class="surface form-surface">
              <h3>Donner un feedback</h3>
              <p class="muted">
                Les évaluations permettent d'améliorer la collaboration.
              </p>

              <form (ngSubmit)="envoyerFeedback()">
                <div class="field">
                  <label for="studentId">UUID de l'étudiant à évaluer</label>
                  <input
                    id="studentId"
                    name="studentId"
                    type="text"
                    [(ngModel)]="studentId"
                    placeholder="UUID du membre de votre groupe"
                    required
                  />
                  <small>
                    Ton propre identifiant et celui de ton groupe sont
                    récupérés automatiquement lorsque disponibles.
                  </small>
                </div>

                <div class="ratings">
                  <h4>Critères d'évaluation</h4>
                  <p class="muted">Attribuez une note de 1 à 5.</p>

                  @for (rating of ratingFields; track rating.key) {
                    <div class="rating-row">
                      <label [for]="rating.key">{{ rating.label }}</label>
                      <select
                        [id]="rating.key"
                        [name]="rating.key"
                        [(ngModel)]="scores[rating.key]"
                        required>
                        <option [ngValue]="1">1 - Insuffisant</option>
                        <option [ngValue]="2">2 - Faible</option>
                        <option [ngValue]="3">3 - Moyen</option>
                        <option [ngValue]="4">4 - Bien</option>
                        <option [ngValue]="5">5 - Excellent</option>
                      </select>
                    </div>
                  }
                </div>

                <div class="field">
                  <label for="comment">Commentaire ou suggestion</label>
                  <textarea
                    id="comment"
                    name="comment"
                    [(ngModel)]="comment"
                    maxlength="500"
                    rows="4"
                    placeholder="Partagez votre avis..."
                  ></textarea>
                  <small class="character-count">
                    {{ comment.length }}/500 caractères
                  </small>
                </div>

                <label class="check-line">
                  <input
                    type="checkbox"
                    name="confidential"
                    [(ngModel)]="confidential"
                  />
                  <span>Garder ce feedback confidentiel</span>
                </label>

                <button
                  class="primary-button"
                  type="submit"
                  [disabled]="loading()">
                  {{ loading() ? 'Envoi...' : 'Envoyer mon feedback' }}
                </button>
              </form>
            </section>

            <section class="surface history-surface">
              <div class="surface-heading">
                <div>
                  <h3>Feedbacks existants</h3>
                  <p class="muted">Les évaluations enregistrées.</p>
                </div>
                <button class="text-button" type="button"
                  (click)="chargerFeedbacks()">
                  Actualiser
                </button>
              </div>

              @if (loadingList()) {
                <p class="empty-state">Chargement...</p>
              } @else if (feedbacks().length === 0) {
                <div class="empty-state">
                  <span class="empty-icon">☆</span>
                  <p>Aucun feedback disponible.</p>
                </div>
              } @else {
                <div class="item-list">
                  @for (feedback of feedbacks(); track feedback.idFeedback) {
                    <article class="list-item">
                      <div class="item-top">
                        <strong>Feedback #{{ feedback.idFeedback }}</strong>
                        <span class="item-date">
                          {{ feedback.createdAt | date:'dd/MM/yyyy' }}
                        </span>
                      </div>
                      <p class="muted">
                        Étudiant évalué : {{ feedback.studentId }}
                      </p>
                      <div class="score-line">
                        <span>Communication</span>
                        <strong>{{ feedback.communication }}/5</strong>
                      </div>
                      <div class="score-line">
                        <span>Participation</span>
                        <strong>{{ feedback.participation }}/5</strong>
                      </div>
                      <div class="score-line">
                        <span>Responsabilité</span>
                        <strong>{{ feedback.responsibility }}/5</strong>
                      </div>
                      <div class="score-line">
                        <span>Entraide</span>
                        <strong>{{ feedback.mutualHelp }}/5</strong>
                      </div>
                      <div class="score-line">
                        <span>Ambiance du groupe</span>
                        <strong>{{ feedback.groupAtmosphere }}/5</strong>
                      </div>
                      @if (feedback.comment) {
                        <p class="item-comment">{{ feedback.comment }}</p>
                      }
                      <span class="status-label">
                        {{ feedback.confidential ? 'Confidentiel' : 'Non confidentiel' }}
                      </span>
                    </article>
                  }
                </div>
              }
            </section>
          </div>
        </section>
      }

      <!-- ONGLET VIE SOCIALE -->
      @if (onglet() === 'social') {
        <section class="content-section">
          <div class="section-title section-title-row">
            <div>
              <span class="section-kicker">ÉCHANGES ENTRE MEMBRES</span>
              <h2>Vie sociale du groupe</h2>
              <p>Discutez, proposez des idées et organisez vos activités.</p>
            </div>
            <button class="primary-button" type="button"
              (click)="afficherFormDiscussion = !afficherFormDiscussion">
              {{ afficherFormDiscussion ? 'Annuler' : '+ Nouvelle discussion' }}
            </button>
          </div>

          @if (afficherFormDiscussion) {
            <section class="surface discussion-form">
              <h3>Créer une discussion</h3>
              <form (ngSubmit)="creerDiscussion()">
                <div class="field">
                  <label for="discussionTitle">Titre</label>
                  <input id="discussionTitle" name="discussionTitle"
                    [(ngModel)]="discussionTitle"
                    placeholder="Sujet de la discussion" required />
                </div>
                <div class="field">
                  <label for="discussionType">Type</label>
                  <select id="discussionType" name="discussionType"
                    [(ngModel)]="discussionType">
                    <option value="DISCUSSION">Discussion</option>
                    <option value="SUGGESTION">Suggestion</option>
                    <option value="ACTIVITY">Activité</option>
                  </select>
                </div>
                <div class="field">
                  <label for="discussionContent">Message</label>
                  <textarea id="discussionContent" name="discussionContent"
                    [(ngModel)]="discussionContent" rows="4"
                    placeholder="Écrivez votre message..." required></textarea>
                </div>
                <button class="primary-button" type="submit"
                  [disabled]="loading()">
                  Publier
                </button>
              </form>
            </section>
          }

          <section class="surface">
            <div class="surface-heading">
              <div>
                <h3>Discussions récentes</h3>
                <p class="muted">Les dernières interactions de votre groupe.</p>
              </div>
              <button class="text-button" type="button"
                (click)="chargerInteractions()">Actualiser</button>
            </div>

            @if (loadingList()) {
              <p class="empty-state">Chargement...</p>
            } @else if (interactions().length === 0) {
              <div class="empty-state">
                <span class="empty-icon">◎</span>
                <p>Aucune discussion pour le moment.</p>
              </div>
            } @else {
              <div class="item-list">
                @for (item of interactions(); track item.idInteraction) {
                  <article class="list-item">
                    <div class="item-top">
                      <span class="type-label">{{ item.type }}</span>
                      <span class="item-date">
                        {{ item.createdAt | date:'dd/MM/yyyy HH:mm' }}
                      </span>
                    </div>
                    <h4>{{ item.title }}</h4>
                    <p>{{ item.content }}</p>
                    <span class="status-label">{{ item.status || 'ACTIVE' }}</span>
                  </article>
                }
              </div>
            }
          </section>
        </section>
      }

      <!-- ONGLET SIGNALEMENTS -->
      @if (onglet() === 'rapports') {
        <section class="content-section">
          <div class="section-title">
            <span class="section-kicker">ASSISTANCE & MODÉRATION</span>
            <h2>Signaler une difficulté</h2>
            <p>
              Aidez-nous à identifier les problèmes rencontrés dans votre groupe.
            </p>
          </div>

          <div class="content-grid report-grid">
            <section class="surface">
              <h3>Nouveau signalement</h3>
              <p class="muted">
                Décrivez clairement la situation afin de faciliter son traitement.
              </p>

              <form (ngSubmit)="envoyerRapport()">
                <div class="field">
                  <label for="reportType">Type de signalement</label>
                  <select id="reportType" name="reportType"
                    [(ngModel)]="reportType">
                    <option value="RELATIONAL_DIFFICULTY">
                      Difficulté relationnelle
                    </option>
                    <option value="INAPPROPRIATE_CONTENT">
                      Contenu inapproprié
                    </option>
                  </select>
                </div>

                <div class="field">
                  <label for="reportDescription">Description</label>
                  <textarea
                    id="reportDescription"
                    name="reportDescription"
                    [(ngModel)]="reportDescription"
                    maxlength="500"
                    rows="6"
                    placeholder="Décrivez la situation..."
                    required></textarea>
                  <small>{{ reportDescription.length }}/500 caractères</small>
                </div>

                <div class="field">
                  <label for="reportedContentId">
                    ID du contenu concerné (si applicable)
                  </label>
                  <input
                    id="reportedContentId"
                    name="reportedContentId"
                    type="number"
                    min="1"
                    [(ngModel)]="reportedContentId"
                    placeholder="Identifiant numérique du contenu"
                  />
                </div>

                <button class="primary-button" type="submit"
                  [disabled]="loading()">
                  {{ loading() ? 'Envoi...' : 'Envoyer le signalement' }}
                </button>
              </form>
            </section>

            <section class="surface">
              <div class="surface-heading">
                <div>
                  <h3>Mes signalements</h3>
                  <p class="muted">Suivez l'état de vos demandes.</p>
                </div>
                <button class="text-button" type="button"
                  (click)="chargerRapports()">Actualiser</button>
              </div>

              @if (loadingList()) {
                <p class="empty-state">Chargement...</p>
              } @else if (rapports().length === 0) {
                <div class="empty-state">
                  <span class="empty-icon">⚑</span>
                  <p>Vous n'avez envoyé aucun signalement.</p>
                </div>
              } @else {
                <div class="item-list">
                  @for (rapport of rapports(); track rapport.idReport) {
                    <article class="list-item">
                      <div class="item-top">
                        <span class="type-label">{{ rapport.type }}</span>
                        <span class="item-date">
                          {{ rapport.createdAt | date:'dd/MM/yyyy' }}
                        </span>
                      </div>
                      <p>{{ rapport.description }}</p>
                      <span class="status-label">
                        {{ rapport.status || 'PENDING' }}
                      </span>
                    </article>
                  }
                </div>
              }
            </section>
          </div>
        </section>
      }

    </main>
  `,
  styles: [`
    :host {
      display: block;
      min-width: 0;
      --text-color: #f4f1ea;
      --muted: #aaa4a6;
      --rouge: #ff6870;
      --trait: rgba(244, 241, 234, .15);

      --surface: #282326;
      --surface-soft: #30292e;
      --input-bg: #211d20;
      --item-bg: #302a2e;

      color: var(--text-color);
      color-scheme: dark;
    }

    /* LIGHT MODE */
    :host-context(html[data-theme='clair']) {
      --text-color: #292126;
      --muted: #71666b;
      --rouge: #b42332;
      --trait: rgba(65, 38, 43, .16);

      --surface: #ffffff;
      --surface-soft: #f7eef0;
      --input-bg: #ffffff;
      --item-bg: #ffffff;

      color: var(--text-color);
      color-scheme: light;
    }

    /* DARK MODE */
    :host-context(html[data-theme='sombre']) {
      --text-color: #f4f1ea;
      --muted: #aaa4a6;
      --rouge: #ff6870;
      --trait: rgba(244, 241, 234, .15);

      --surface: #282326;
      --surface-soft: #30292e;
      --input-bg: #211d20;
      --item-bg: #302a2e;

      color: var(--text-color);
      color-scheme: dark;
    }

    .module-page,
    .module-page * {
      box-sizing: border-box;
    }

    .surface {
      box-shadow: 0 8px 24px rgba(0, 0, 0, .07);
      backdrop-filter: blur(8px);
    }

    input[type="text"],
    input[type="number"],
    select,
    textarea {
      color-scheme: inherit;
    }

    input::placeholder,
    textarea::placeholder {
      color: var(--muted);
      opacity: .85;
    }

    button:focus-visible,
    input:focus-visible,
    select:focus-visible,
    textarea:focus-visible {
      outline: 2px solid var(--rouge);
      outline-offset: 3px;
    }

    .module-page {
      width: 100%;
      max-width: 1400px;
      margin: 0 auto;
      padding: 28px 30px 55px;
      color: var(--text-color);
    }

    .page-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 20px;
      margin-bottom: 25px;
    }

    .eyebrow, .section-kicker {
      color: var(--rouge);
      font-size: 11px;
      font-weight: 800;
      letter-spacing: 1.5px;
    }

    h1 {
      margin: 8px 0;
      font-size: clamp(25px, 3vw, 32px);
      font-weight: 750;
      letter-spacing: -.7px;
      color: var(--text-color);
    }

    .page-header p, .section-title p, .muted {
      color: var(--muted);
      font-size: 13px;
      line-height: 1.6;
      margin: 5px 0 0;
    }

    .group-indicator {
      display: flex;
      align-items: center;
      gap: 9px;
      padding: 10px 14px;
      border: 1px solid var(--trait);
      border-radius: 30px;
      font-size: 12px;
      white-space: nowrap;
      color: var(--text-color);
    }

    .group-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: #9b8bd5;
    }

    .module-tabs {
      display: flex;
      align-items: stretch;
      gap: 8px;
      padding: 6px;
      margin-bottom: 28px;
      border: 1px solid var(--trait);
      border-radius: 13px;
      background: var(--surface-soft);
      width: fit-content;
      max-width: 100%;
    }

    .tab-button {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 9px;
      padding: 12px 20px;
      border: 0;
      border-radius: 9px;
      color: var(--muted);
      background: transparent;
      font: inherit;
      font-size: 13px;
      font-weight: 650;
      cursor: pointer;
      transition: .2s ease;
    }

    .tab-button:hover {
      color: var(--rouge);
      background: rgba(130, 115, 180, .08);
    }

    .tab-button.active {
      color: #ffffff;
      background: var(--rouge);
      box-shadow: 0 3px 10px rgba(90, 70, 150, .15);
    }

    .tab-icon {
      font-size: 17px;
    }

    .section-title {
      margin-bottom: 20px;
    }

    .section-title h2 {
      font-size: 23px;
      margin: 7px 0 3px;
      color: var(--text-color);
    }

    .section-title-row {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 18px;
    }

    .content-grid {
      display: grid;
      grid-template-columns: minmax(0, 1.15fr) minmax(280px, .85fr);
      gap: 22px;
      align-items: start;
    }

    .surface {
      min-width: 0;
      padding: 22px;
      border: 1px solid var(--trait);
      border-radius: 14px;
      background: var(--surface);
      color: var(--text-color);
    }

    .surface h3 {
      margin: 0 0 5px;
      font-size: 17px;
      color: var(--text-color);
    }

    .surface-heading {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      gap: 12px;
      margin-bottom: 18px;
    }

    .field {
      display: flex;
      flex-direction: column;
      gap: 8px;
      margin: 20px 0;
    }

    .field label, .rating-row label {
      font-size: 13px;
      font-weight: 650;
      color: var(--text-color);
    }

    input[type="text"], input[type="number"], select, textarea {
      width: 100%;
      padding: 11px 13px;
      border: 1px solid var(--trait);
      border-radius: 9px;
      background: var(--input-bg);
      color: var(--text-color);
      caret-color: var(--rouge);
      font: inherit;
      font-size: 13px;
      outline: none;
      transition: border-color .2s, box-shadow .2s;
    }

    input:focus, select:focus, textarea:focus {
      border-color: var(--rouge);
      box-shadow: 0 0 0 3px rgba(139, 120, 201, .12);
    }

    textarea {
      resize: vertical;
      min-height: 90px;
    }

    small {
      color: var(--muted);
      font-size: 11px;
    }

    .ratings {
      margin: 24px 0;
      padding-top: 18px;
      border-top: 1px solid var(--trait);
    }

    .ratings h4 {
      margin: 0 0 5px;
      font-size: 14px;
      color: var(--text-color);
    }

    .rating-row {
      display: grid;
      grid-template-columns: 1fr 180px;
      align-items: center;
      gap: 15px;
      padding: 12px 0;
      border-bottom: 1px solid var(--trait);
    }

    .check-line {
      display: flex;
      align-items: center;
      gap: 9px;
      margin: 20px 0;
      color: var(--text-color);
      font-size: 13px;
      cursor: pointer;
    }

    .check-line input {
      accent-color: var(--rouge);
      width: 16px;
      height: 16px;
    }

    .primary-button {
      border: 0;
      border-radius: 9px;
      padding: 12px 18px;
      background: var(--rouge);
      color: #ffffff;
      font: inherit;
      font-size: 13px;
      font-weight: 700;
      cursor: pointer;
      transition: opacity .2s, transform .2s;
    }

    .primary-button:hover:not(:disabled) {
      opacity: .9;
      transform: translateY(-1px);
    }

    .primary-button:disabled {
      opacity: .55;
      cursor: not-allowed;
    }

    .text-button {
      border: 0;
      background: transparent;
      color: var(--rouge);
      font: inherit;
      font-size: 12px;
      font-weight: 700;
      cursor: pointer;
      padding: 5px;
    }

    .item-list {
      display: grid;
      gap: 12px;
    }

    .list-item {
      padding: 15px;
      border: 1px solid var(--trait);
      border-radius: 10px;
      background: var(--item-bg);
      color: var(--text-color);
    }

    .item-top {
      display: flex;
      justify-content: space-between;
      align-items: center;
      gap: 10px;
      margin-bottom: 10px;
    }

    .item-date {
      color: var(--muted);
      font-size: 11px;
    }

    .list-item h4 {
      margin: 9px 0;
      font-size: 14px;
      color: var(--text-color);
    }

    .list-item p {
      font-size: 13px;
      line-height: 1.6;
      overflow-wrap: anywhere;
      color: var(--text-color);
    }

    .score-line {
      display: flex;
      justify-content: space-between;
      gap: 10px;
      padding: 6px 0;
      color: var(--muted);
      font-size: 12px;
    }

    .score-line strong {
      color: var(--rouge);
    }

    .item-comment {
      padding: 10px;
      border-radius: 8px;
      background: var(--surface-soft);
      color: var(--text-color);
    }

    .status-label, .type-label {
      display: inline-block;
      padding: 5px 9px;
      border-radius: 20px;
      background: rgba(130, 115, 180, .1);
      color: var(--rouge);
      font-size: 10px;
      font-weight: 750;
    }

    .empty-state {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      min-height: 150px;
      color: var(--muted);
      text-align: center;
      font-size: 13px;
    }

    .empty-icon {
      font-size: 27px;
      opacity: .5;
    }

    .notice {
      padding: 12px 15px;
      border-radius: 9px;
      margin: 0 0 18px;
      font-size: 13px;
    }

    .error-notice {
      color: #a13e4c;
      background: rgba(190, 65, 85, .09);
      border: 1px solid rgba(190, 65, 85, .2);
    }

    .success-notice {
      color: #28734a;
      background: rgba(50, 160, 100, .09);
      border: 1px solid rgba(50, 160, 100, .2);
    }

    .character-count {
      text-align: right;
    }

    @media (max-width: 850px) {
      .content-grid {
        grid-template-columns: 1fr;
      }
    }

    @media (max-width: 600px) {
      .module-page {
        padding: 20px 14px 40px;
      }

      .page-header, .section-title-row {
        align-items: flex-start;
        flex-direction: column;
      }

      .module-tabs {
        display: grid;
        grid-template-columns: repeat(3, minmax(0, 1fr));
        width: 100%;
      }

      .tab-button {
        padding: 11px 5px;
        flex-direction: column;
        gap: 4px;
        font-size: 11px;
      }

      .surface {
        padding: 17px;
      }

      .rating-row {
        grid-template-columns: 1fr;
        gap: 7px;
      }
    }
  `]
})
export class FeedbackComponent implements OnInit {
  private http = inject(HttpClient);
  private authService = inject(AuthService);

  onglet = signal<Onglet>('feedback');

  feedbacks = signal<Feedback[]>([]);
  interactions = signal<Interaction[]>([]);
  rapports = signal<Rapport[]>([]);

  loading = signal(false);
  loadingList = signal(false);
  errorMessage = signal('');
  successMessage = signal('');

  evaluatorStudentId = '';
  groupId = '';

  studentId = '';
  comment = '';
  confidential = false;

  scores: Record<string, number> = {
    communication: 3,
    participation: 3,
    responsibility: 3,
    mutualHelp: 3,
    groupAtmosphere: 3
  };

  ratingFields = [
    { key: 'communication', label: 'Communication avec les membres' },
    { key: 'participation', label: 'Participation de chacun' },
    { key: 'responsibility', label: 'Respect des responsabilités' },
    { key: 'mutualHelp', label: 'Entraide' },
    { key: 'groupAtmosphere', label: 'Ambiance générale du groupe' }
  ];

  afficherFormDiscussion = false;
  discussionTitle = '';
  discussionContent = '';
  discussionType: Interaction['type'] = 'DISCUSSION';

  reportType: Rapport['type'] = 'RELATIONAL_DIFFICULTY';
  reportDescription = '';
  reportedContentId: number | null = null;

  ngOnInit(): void {
    this.lireSession();
    this.chargerFeedbacks();
  }

  changerOnglet(onglet: Onglet): void {
    this.onglet.set(onglet);
    this.errorMessage.set('');
    this.successMessage.set('');

    if (onglet === 'feedback') this.chargerFeedbacks();
    if (onglet === 'social') this.chargerInteractions();
    if (onglet === 'rapports') this.chargerRapports();
  }

  private lireSession(): void {
    try {
      const raw = sessionStorage.getItem('etudiant');
      if (!raw) return;

      const utilisateur = JSON.parse(raw);

      this.evaluatorStudentId = utilisateur.id ?? '';

      // Le groupe est utilisé uniquement s'il est réellement présent
      // dans l'objet stocké lors de la connexion.
      this.groupId =
          utilisateur.groupId ??
          utilisateur.groupeId ??
          utilisateur.groupe?.id ??
          '';
    } catch (error) {
      console.error('Impossible de lire les données de session', error);
    }
  }

  private verifierIdentifiants(): boolean {
    if (!this.evaluatorStudentId) {
      this.errorMessage.set(
          'Votre identifiant étudiant est introuvable. Veuillez vous reconnecter.'
      );
      return false;
    }

    if (!this.groupId) {
      this.errorMessage.set(
          "L'identifiant de votre groupe n'est pas présent dans votre session. " +
          'Il faut le récupérer depuis le service des groupes avant de continuer.'
      );
      return false;
    }

    return true;
  }

  chargerFeedbacks(): void {
    this.loadingList.set(true);

    this.http.get<Feedback[]>('/api/feedback/listFeedbacks', {
      headers: this.authService.entetes()
    }).subscribe({
      next: data => {
        this.feedbacks.set(data ?? []);
        this.loadingList.set(false);
      },
      error: error => {
        console.error('Erreur chargement feedbacks', error);
        this.loadingList.set(false);
        this.errorMessage.set('Impossible de charger les feedbacks.');
      }
    });
  }

  envoyerFeedback(): void {
    this.errorMessage.set('');
    this.successMessage.set('');

    if (!this.verifierIdentifiants()) return;

    const cible = this.studentId.trim();

    if (!cible) {
      this.errorMessage.set("Veuillez saisir l'UUID de l'étudiant à évaluer.");
      return;
    }

    if (cible === this.evaluatorStudentId) {
      this.errorMessage.set('Vous ne pouvez pas vous évaluer vous-même.');
      return;
    }

    const request = {
      evaluatorStudentId: this.evaluatorStudentId,
      studentId: cible,
      groupId: this.groupId,
      communication: this.scores['communication'],
      participation: this.scores['participation'],
      responsibility: this.scores['responsibility'],
      mutualHelp: this.scores['mutualHelp'],
      groupAtmosphere: this.scores['groupAtmosphere'],
      comment: this.comment.trim(),
      confidential: this.confidential
    };

    this.loading.set(true);

    this.http.post('/api/feedback/AddFeedback', request, {
      headers: this.authService.entetes()
    }).subscribe({
      next: () => {
        this.loading.set(false);
        this.successMessage.set('Votre feedback a été envoyé avec succès.');
        this.studentId = '';
        this.comment = '';
        this.confidential = false;
        this.scores = {
          communication: 3,
          participation: 3,
          responsibility: 3,
          mutualHelp: 3,
          groupAtmosphere: 3
        };
        this.chargerFeedbacks();
      },
      error: error => {
        this.loading.set(false);
        console.error('Erreur envoi feedback', error);
        this.errorMessage.set(
            error.error?.message ?? "Une erreur est survenue lors de l'envoi."
        );
      }
    });
  }

  chargerInteractions(): void {
    if (!this.verifierIdentifiants()) return;

    this.loadingList.set(true);

    this.http.get<Interaction[]>(
        `/api/interactionsociale/group/${this.groupId}/feed`,
        { headers: this.authService.entetes() }
    ).subscribe({
      next: data => {
        this.interactions.set(data ?? []);
        this.loadingList.set(false);
      },
      error: error => {
        console.error('Erreur chargement interactions', error);
        this.loadingList.set(false);
        this.errorMessage.set('Impossible de charger les discussions.');
      }
    });
  }

  creerDiscussion(): void {
    this.errorMessage.set('');
    this.successMessage.set('');

    if (!this.verifierIdentifiants()) return;

    if (!this.discussionTitle.trim() || !this.discussionContent.trim()) {
      this.errorMessage.set('Veuillez remplir le titre et le message.');
      return;
    }

    const request = {
      studentId: this.evaluatorStudentId,
      groupId: this.groupId,
      type: this.discussionType,
      title: this.discussionTitle.trim(),
      content: this.discussionContent.trim()
    };

    this.loading.set(true);

    this.http.post('/api/interactionsociale/discussions', request, {
      headers: this.authService.entetes()
    }).subscribe({
      next: () => {
        this.loading.set(false);
        this.successMessage.set('Votre discussion a été publiée.');
        this.discussionTitle = '';
        this.discussionContent = '';
        this.afficherFormDiscussion = false;
        this.chargerInteractions();
      },
      error: error => {
        this.loading.set(false);
        console.error('Erreur création discussion', error);
        this.errorMessage.set(
            error.error?.message ?? 'Impossible de publier la discussion.'
        );
      }
    });
  }

  chargerRapports(): void {
    if (!this.evaluatorStudentId) {
      this.errorMessage.set('Identifiant étudiant introuvable dans la session.');
      return;
    }

    this.loadingList.set(true);

    this.http.get<Rapport[]>(
        `/api/rapport/student/${this.evaluatorStudentId}`,
        { headers: this.authService.entetes() }
    ).subscribe({
      next: data => {
        this.rapports.set(data ?? []);
        this.loadingList.set(false);
      },
      error: error => {
        console.error('Erreur chargement signalements', error);
        this.loadingList.set(false);
        this.errorMessage.set('Impossible de charger vos signalements.');
      }
    });
  }

  envoyerRapport(): void {
    this.errorMessage.set('');
    this.successMessage.set('');

    if (!this.verifierIdentifiants()) return;

    if (!this.reportDescription.trim()) {
      this.errorMessage.set('Veuillez décrire la situation.');
      return;
    }

    const request = {
      studentId: this.evaluatorStudentId,
      groupId: this.groupId,
      type: this.reportType,
      description: this.reportDescription.trim(),
      reportedContentId: this.reportedContentId
    };

    this.loading.set(true);

    this.http.post('/api/rapport/submit', request, {
      headers: this.authService.entetes()
    }).subscribe({
      next: () => {
        this.loading.set(false);
        this.successMessage.set('Votre signalement a été envoyé.');
        this.reportDescription = '';
        this.reportedContentId = null;
        this.chargerRapports();
      },
      error: error => {
        this.loading.set(false);
        console.error('Erreur envoi signalement', error);
        this.errorMessage.set(
            error.error?.message ?? "Impossible d'envoyer le signalement."
        );
      }
    });
  }
}
