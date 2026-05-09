import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'field-guide',
    pathMatch: 'full'
  },
  {
    path: 'field-guide',
    loadComponent: () => import('./components/species-list/species-list.component').then(m => m.SpeciesListComponent)
  },
  {
    path: 'species/:id',
    loadComponent: () => import('./components/species-detail/species-detail.component').then(m => m.SpeciesDetailComponent)
  },
  {
    path: 'login',
    loadComponent: () => import('./components/auth/login.component').then(m => m.LoginComponent)
  },
    {
    path: 'register',
    loadComponent: () => import('./components/auth/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'recover',
    loadComponent: () => import('./components/auth/recover.component').then(m => m.RecoverComponent)
  },
  {
    path: 'surveys',
    loadComponent: () => import('./components/surveys/surveys-list.component').then(m => m.SurveysListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'surveys/:id',
    loadComponent: () => import('./components/surveys/survey-detail.component').then(m => m.SurveyDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'observations',
    loadComponent: () => import('./components/observations/observations-list.component').then(m => m.ObservationsListComponent),
    canActivate: [authGuard]
  },
    {
    path: 'groups',
    loadComponent: () =>
      import('./components/groups/groups-list.component').then(m => m.GroupsListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'groups/:id',
    loadComponent: () =>
      import('./components/groups/group-detail.component').then(m => m.GroupDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'sites/:id',
    loadComponent: () =>
      import('./components/sites/site-detail.component').then(m => m.SiteDetailComponent),
    canActivate: [authGuard]
  },
    {
    path: 'sites',
    loadComponent: () =>
      import('./components/sites/sites-list.component').then(m => m.SitesListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'observations/:id',
    loadComponent: () => import('./components/observations/observation-detail.component').then(m => m.ObservationDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'dashboard',
    loadComponent: () => import('./components/dashboard/dashboard.component').then(m => m.DashboardComponent),
    canActivate: [authGuard]
  },
  {
    path: 'recorded-species',
    loadComponent: () => import('./components/recorded-species/recorded-species.component').then(m => m.RecordedSpeciesComponent),
    canActivate: [authGuard]
  },
  {
    path: 'exports',
    loadComponent: () => import('./components/exports/exports.component').then(m => m.ExportsComponent),
    canActivate: [authGuard]
  },
  {
    path: 'review-queue',
    loadComponent: () =>
      import('./components/review-queue/review-queue.component').then(m => m.ReviewQueueComponent),
    canActivate: [authGuard]
},

  {
    path: '**',
    redirectTo: 'field-guide'
  }
];
