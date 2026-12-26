import { Component, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ApiService, reussi } from './api.service';
import { Session } from './securite';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [NgIf, RouterOutlet, RouterLink, RouterLinkActive],
  styles: [`
    header { display: flex; align-items: center; justify-content: space-between; gap: 16px; flex-wrap: wrap;
      padding: 14px 6%; background: #fff; border-bottom: 1px solid var(--bord); }
    .logo { font-size: 1.4rem; font-weight: 800; color: var(--encre); text-decoration: none; }
    .logo span { color: var(--vert); }
    nav { display: flex; gap: 6px; flex-wrap: wrap; }
    nav a { padding: 8px 16px; border-radius: 99px; text-decoration: none; color: var(--encre); font-weight: 600; font-size: .9rem; }
    nav a.actif { background: var(--fonce); color: #fff; }
  `],
  template: `
    <header *ngIf="!router.url.startsWith('/connexion')">
      <a class="logo" routerLink="/">Stage<span>Hub</span></a>
      <nav>
        <ng-container *ngIf="!session.moi">
          <a routerLink="/" routerLinkActive="actif" [routerLinkActiveOptions]="{ exact: true }">Accueil</a>
          <a routerLink="/" fragment="apropos">À propos</a>
          <a routerLink="/" fragment="fonctionnalites">Fonctionnalités</a>
        </ng-container>
        <ng-container *ngIf="session.moi?.role === 'ADMIN'">
          <a routerLink="/admin/statistiques" routerLinkActive="actif">Statistiques</a>
          <a routerLink="/admin/etudiants" routerLinkActive="actif">Gestion des étudiants</a>
          <a routerLink="/admin/enseignants" routerLinkActive="actif">Gestion des enseignants</a>
          <a routerLink="/admin/entreprises" routerLinkActive="actif">Gestion des entreprises</a>
          <a routerLink="/admin/stages" routerLinkActive="actif">Gestion des stages</a>
        </ng-container>
      </nav>
      <button class="btn contour" *ngIf="session.moi; else entrer" (click)="quitter()">Déconnexion</button>
      <ng-template #entrer><a class="btn contour" routerLink="/connexion">Se connecter</a></ng-template>
    </header>
    <main>
      <p class="erreur" role="alert" *ngIf="session.erreur && !router.url.startsWith('/connexion')">{{ session.erreur }}</p>
      <router-outlet></router-outlet>
    </main>`,
})
export class AppComponent {
  session = inject(Session);
  router = inject(Router);
  private api = inject(ApiService);

  async quitter() {
    if (await reussi(this.api.deconnexion())) {
      this.session.moi = null;
      this.router.navigateByUrl('/connexion');
    }
  }
}
