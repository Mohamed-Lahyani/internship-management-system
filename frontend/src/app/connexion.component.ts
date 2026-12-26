import { Component, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ApiService, reussi } from './api.service';
import { Session } from './securite';

@Component({
  standalone: true,
  imports: [FormsModule, RouterLink, NgIf],
  styles: [`
    .page { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 48px; align-items: center; min-height: 80vh; }
    .logo { font-size: 1.4rem; font-weight: 800; color: var(--encre); text-decoration: none; } .logo span { color: var(--vert); }
    h1 { font-size: 2.4rem; margin-top: 24px; } h1 span { color: var(--fonce); display: block; }
    svg { width: 100%; max-width: 340px; } form { display: grid; gap: 16px; padding: 32px; }
  `],
  template: `
    <div class="page">
      <div>
        <a class="logo" routerLink="/">Stage<span>Hub</span></a>
        <h1>Connectez-vous <span>à votre espace</span></h1>
        <p class="gris">Suivez facilement les stages et leurs étapes.</p>
        <svg viewBox="0 0 320 180" aria-hidden="true">
          <ellipse cx="165" cy="115" rx="150" ry="62" fill="#d3e4f3"/>
          <rect x="70" y="130" width="120" height="18" rx="3" fill="#679436"/><rect x="80" y="112" width="110" height="18" rx="3" fill="#427aa1"/>
          <path d="M70 75L150 45L232 75L150 105Z" fill="#0d3447"/><path d="M110 92V115Q150 135 190 115V92L150 108Z" fill="#06668c"/>
          <path d="M232 75V122" stroke="#a5be00" stroke-width="4"/><circle cx="232" cy="126" r="7" fill="#a5be00"/>
          <circle cx="268" cy="40" r="26" fill="#679436"/><path d="M256 40l9 9 16-18" stroke="#fff" stroke-width="6" fill="none"/>
        </svg>
      </div>
      <form class="carte" (ngSubmit)="entrer()">
        <h2>Bon retour parmi nous !</h2>
        <p class="erreur" role="alert" *ngIf="session.erreur">{{ session.erreur }}</p>
        <label>Adresse e-mail <input type="email" name="email" [(ngModel)]="email" required></label>
        <label>Mot de passe <input [type]="visible ? 'text' : 'password'" name="mdp" [(ngModel)]="motDePasse" required></label>
        <button type="button" class="btn contour petit" (click)="visible = !visible">{{ visible ? 'Masquer' : 'Afficher' }} le mot de passe</button>
        <button class="btn">Se connecter</button>
      </form>
    </div>`,
})
export class ConnexionComponent {
  private api = inject(ApiService);
  private router = inject(Router);
  session = inject(Session);
  visible = false;
  email = '';
  motDePasse = '';

  async entrer() {
    await reussi(this.api.moi()); // récupère le cookie CSRF avant le POST
    if (!(await reussi(this.api.connexion(this.email, this.motDePasse)))) return;
    this.session.moi = await firstValueFrom(this.api.moi());
    this.session.erreur = '';
    this.router.navigateByUrl(this.session.moi.role === 'ADMIN' ? '/admin/statistiques' : '/mes-stages');
  }
}
