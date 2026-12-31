import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: 'connexion', loadComponent: () => import('./features/login/login.component').then(m => m.LoginComponent) },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/layout.component').then(m => m.LayoutComponent),
    children: [
      { path: 'profil', loadComponent: () => import('./features/profil/profil.component').then(m => m.ProfilComponent) } ,
      { path: 'groupes', loadComponent: () => import('./features/groupes/groupes.component').then(m => m.GroupesComponent) },
        {
            path: 'gamification',
            loadComponent: () =>
                import('./features/gamification/gamification.component')
                    .then(m => m.GamificationComponent)
        },
        { path: 'echange', loadComponent: () => import('./features/echange/echange.component').then(m => m.EchangeComponent) },
      { path: 'feedback', loadComponent: () => import('./features/feedback/feedback.component').then(m => m.FeedbackComponent) },
      { path: 'analytique', loadComponent: () => import('./features/analytique/analytique.component').then(m => m.AnalytiqueComponent) },
      { path: 'ml', loadComponent: () => import('./features/ml/ml.component').then(m => m.MlComponent) },
      { path: '', pathMatch: 'full', redirectTo: 'profil' },

    ],
  },
  { path: '**', redirectTo: '' },
];
