import { Component, ChangeDetectorRef, inject } from '@angular/core';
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
    .logo { font-size: 1.4rem; font-weight: 800; color: var(--encre); text-decoration: none; }
    .logo span { color: var(--vert); }
    h1 { font-size: 2.4rem; margin-top: 24px; }
    h1 span { color: var(--fonce); display: block; }
    svg.illu { width: 100%; max-width: 340px; }
    form { display: grid; gap: 16px; padding: 32px; }
    .champ { display: grid; gap: 6px; }
    .champ-mdp { position: relative; display: flex; align-items: center; }
    .champ-mdp input { width: 100%; padding-right: 42px; box-sizing: border-box; }
    .btn-icone {
      position: absolute;
      right: 8px;
      background: transparent;
      border: none;
      padding: 4px;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      color: var(--fonce);
      cursor: pointer;
      border-radius: 6px;
    }
    .btn-icone:hover { background: rgba(6, 102, 140, 0.08); }
    .btn-icone svg { width: 20px; height: 20px; display: block; }
  `],
  template: `
    <div class="page">
      <div>
        <a class="logo" routerLink="/">Stage<span>Hub</span></a>
        <h1>Connectez-vous <span>à votre espace</span></h1>
        <p class="gris">Suivez facilement les stages et leurs étapes.</p>
        <svg class="illu" viewBox="0 0 320 180" aria-hidden="true">
          <ellipse cx="165" cy="115" rx="150" ry="62" fill="#d3e4f3"/>
          <rect x="70" y="130" width="120" height="18" rx="3" fill="#679436"/>
          <rect x="80" y="112" width="110" height="18" rx="3" fill="#427aa1"/>
          <path d="M70 75L150 45L232 75L150 105Z" fill="#0d3447"/>
          <path d="M110 92V115Q150 135 190 115V92L150 108Z" fill="#06668c"/>
          <path d="M232 75V122" stroke="#a5be00" stroke-width="4"/>
          <circle cx="232" cy="126" r="7" fill="#a5be00"/>
          <circle cx="268" cy="40" r="26" fill="#679436"/>
          <path d="M256 40l9 9 16-18" stroke="#fff" stroke-width="6" fill="none"/>
        </svg>
      </div>

      <form class="carte" (ngSubmit)="entrer()">
        <h2>Bon retour parmi nous !</h2>
        <p class="erreur" role="alert" *ngIf="session.erreur">{{ session.erreur }}</p>

        <label class="champ">
          Adresse e-mail
          <input
            type="email"
            name="email"
            [(ngModel)]="email"
            autocomplete="username"
            required
          >
        </label>

        <div class="champ">
          <label for="mdp-input">Mot de passe</label>
          <div class="champ-mdp">
            <input
              id="mdp-input"
              [type]="visible ? 'text' : 'password'"
              name="mdp"
              [(ngModel)]="motDePasse"
              autocomplete="current-password"
              required
            >
            <button
              type="button"
              class="btn-icone"
              (click)="visible = !visible"
              [attr.aria-label]="visible ? 'Masquer le mot de passe' : 'Afficher le mot de passe'"
              [attr.aria-pressed]="visible"
            >
              <svg *ngIf="!visible" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                <path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7-11-7-11-7z"/>
                <circle cx="12" cy="12" r="3"/>
              </svg>
              <svg *ngIf="visible" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                <path d="M17.94 17.94A10.94 10.94 0 0 1 12 19c-7 0-11-7-11-7a21.77 21.77 0 0 1 5.06-5.94"/>
                <path d="M9.9 4.24A9.12 9.12 0 0 1 12 5c7 0 11 7 11 7a21.8 21.8 0 0 1-3.22 4.49"/>
                <path d="M14.12 14.12a3 3 0 1 1-4.24-4.24"/>
                <line x1="1" y1="1" x2="23" y2="23"/>
              </svg>
            </button>
          </div>
        </div>

        <button class="btn" type="submit" [disabled]="connexionEnCours">
          {{ connexionEnCours ? 'Connexion...' : 'Se connecter' }}
        </button>
      </form>
    </div>
  `,
})
export class ConnexionComponent {
  private api = inject(ApiService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);
  session = inject(Session);

  visible = false;
  connexionEnCours = false;
  email = '';
  motDePasse = '';

  async entrer() {
    if (this.connexionEnCours) return;

    this.session.erreur = '';
    const emailNettoye = this.email.trim();
    if (!emailNettoye || !this.motDePasse) {
      this.session.erreur = 'Veuillez renseigner votre adresse e-mail et votre mot de passe.';
      this.cdr.detectChanges();
      return;
    }

    this.connexionEnCours = true;
    try {
      await reussi(this.api.moi());

      const ok = await reussi(this.api.connexion(emailNettoye, this.motDePasse));
      if (!ok) {
        this.session.erreur = 'Identifiants incorrects ou connexion refusée.';
        return;
      }

      const moi = await firstValueFrom(this.api.moi());
      this.session.moi = moi;
      this.session.erreur = '';

      const cible = moi?.role === 'ADMIN' ? '/admin/statistiques' : '/mes-stages';
      await this.router.navigateByUrl(cible);
    } catch (e: unknown) {
      this.session.erreur = this.extraireMessageErreur(e, 'Impossible de se connecter.');
    } finally {
      this.connexionEnCours = false;
      this.cdr.detectChanges();
    }
  }

  private extraireMessageErreur(err: unknown, fallback: string): string {
    if (!err || typeof err !== 'object') return fallback;
    const e = err as { error?: { detail?: string; message?: string }; message?: string };
    return e.error?.detail || e.error?.message || e.message || fallback;
  }
}