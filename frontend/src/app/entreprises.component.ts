import { Component, ChangeDetectorRef, inject, OnInit } from '@angular/core';
import { NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { ApiService, reussi } from './api.service';
import { Entreprise } from './modeles';

export interface EditionEntreprisePayload {
  adresse: string;
  email: string;
  telephone: string;
}

@Component({
  standalone: true,
  imports: [NgFor, NgIf, FormsModule],
  styles: [`
    .alerte-erreur {
      margin-bottom: 1rem;
      padding: 0.75rem 1rem;
      border-radius: 10px;
      background: #fdecec;
      color: #9b1c1c;
      border-left: 4px solid #dc2626;
      font-size: 0.92rem;
    }
    .modal-fond {
      position: fixed;
      inset: 0;
      background: rgba(6, 102, 140, 0.25);
      backdrop-filter: blur(2px);
      display: flex;
      align-items: center;
      justify-content: center;
      z-index: 1000;
      padding: 1rem;
    }
    .modal-boite {
      background: #ffffff;
      border-radius: 16px;
      width: 100%;
      max-width: 500px;
      padding: 1.5rem;
      box-shadow: 0 20px 45px rgba(6, 102, 140, 0.18);
      border: 1px solid #d6e4f2;
    }
    .modal-entete {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 1.25rem;
    }
    .modal-entete h2 {
      margin: 0;
      font-size: 1.25rem;
      color: #06668C;
    }
    .modal-fermer {
      background: transparent;
      border: none;
      font-size: 1.4rem;
      line-height: 1;
      color: #427AA1;
      cursor: pointer;
    }
    .modal-champs {
      display: flex;
      flex-direction: column;
      gap: 0.9rem;
    }
    .modal-champs label {
      display: flex;
      flex-direction: column;
      gap: 0.35rem;
      font-weight: 500;
      color: #0b2533;
      font-size: 0.92rem;
    }
    .modal-champs input {
      padding: 0.65rem 0.85rem;
      border-radius: 10px;
      border: 1px solid #c5d9ec;
      background: #EBF2FA;
      font-size: 0.95rem;
    }
    .modal-champs input:focus {
      outline: none;
      border-color: #06668C;
      background: #ffffff;
    }
    .modal-actions {
      display: flex;
      justify-content: flex-end;
      gap: 0.75rem;
      margin-top: 1.5rem;
    }
    .modal-erreur {
      margin-bottom: 1rem;
      padding: 0.65rem 0.85rem;
      border-radius: 8px;
      background: #fdecec;
      color: #9b1c1c;
      border-left: 4px solid #dc2626;
      font-size: 0.9rem;
    }
  `],
  template: `
    <div class="tete">
      <div>
        <p class="sur">Administration</p>
        <h1>Entreprises</h1>
        <p class="gris">Gérez les entreprises d'accueil.</p>
      </div>
      <button class="btn" type="button" (click)="ajout = !ajout">
        {{ ajout ? 'Fermer' : '+ Ajouter' }}
      </button>
    </div>

    <div class="alerte-erreur" *ngIf="erreur">{{ erreur }}</div>

    <form class="carte grille" *ngIf="ajout" (ngSubmit)="creer()">
      <label *ngFor="let c of champs; trackBy: parChamp">
        {{ c[1] }}
        <input
          [name]="c[0]"
          [type]="c[0] === 'email' ? 'email' : 'text'"
          [(ngModel)]="f[c[0]]"
          required
        >
      </label>
      <button class="btn" type="submit" [disabled]="creationEnCours">
        {{ creationEnCours ? 'Ajout...' : "Ajouter l'entreprise" }}
      </button>
    </form>

    <div class="carte defile">
      <table>
        <tr>
          <th>Raison sociale</th>
          <th>Ville</th>
          <th>Contact</th>
          <th>Actions</th>
        </tr>
        <tr *ngFor="let e of liste; trackBy: parId" [class.inactif]="!e.actif">
          <td class="code">{{ e.raisonSociale }}</td>
          <td>{{ e.ville }}</td>
          <td>{{ e.email }}<br>{{ e.telephone }}</td>
          <td>
            <div class="actions">
              <button class="btn contour petit" type="button" (click)="ouvrirModification(e)">Modifier</button>
              <button class="btn contour petit" type="button" (click)="basculer(e)">
                {{ e.actif ? 'Désactiver' : 'Réactiver' }}
              </button>
            </div>
          </td>
        </tr>
        <tr *ngIf="liste.length === 0">
          <td colspan="4" class="gris">Aucune entreprise à afficher.</td>
        </tr>
      </table>
    </div>

    <div class="modal-fond" *ngIf="entrepriseEnEdition" (click)="fermerModification()">
      <div class="modal-boite" (click)="$event.stopPropagation()">
        <div class="modal-entete">
          <h2>Modifier {{ entrepriseEnEdition.raisonSociale }}</h2>
          <button class="modal-fermer" type="button" (click)="fermerModification()" aria-label="Fermer">×</button>
        </div>

        <div class="modal-erreur" *ngIf="erreurModal">{{ erreurModal }}</div>

        <form (ngSubmit)="enregistrerModification()">
          <div class="modal-champs">
            <label>
              Adresse
              <input name="editAdresse" [(ngModel)]="edit.adresse" required>
            </label>
            <label>
              Adresse e-mail
              <input name="editEmail" type="email" [(ngModel)]="edit.email" required>
            </label>
            <label>
              Téléphone
              <input name="editTelephone" [(ngModel)]="edit.telephone" required>
            </label>
          </div>

          <div class="modal-actions">
            <button class="btn contour" type="button" (click)="fermerModification()">Annuler</button>
            <button class="btn" type="submit" [disabled]="enregistrementEnCours">
              {{ enregistrementEnCours ? 'Enregistrement...' : 'Enregistrer' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  `,
})
export class EntreprisesComponent implements OnInit {
  private api = inject(ApiService);
  private cdr = inject(ChangeDetectorRef);

  liste: Entreprise[] = [];
  f: Record<string, string> = {};
  ajout = false;
  erreur = '';
  creationEnCours = false;

  champs: [string, string][] = [
    ['raisonSociale', 'Raison sociale'],
    ['ville', 'Ville'],
    ['secteurActivite', 'Secteur'],
    ['adresse', 'Adresse'],
    ['email', 'Email'],
    ['telephone', 'Téléphone'],
  ];

  entrepriseEnEdition: Entreprise | null = null;
  enregistrementEnCours = false;
  edit: EditionEntreprisePayload = { adresse: '', email: '', telephone: '' };
  erreurModal = '';

  ngOnInit() {
    this.charger();
  }

  parChamp(_index: number, c: [string, string]) {
    return c[0];
  }

  parId(_index: number, e: Entreprise) {
    return e.id;
  }

  async charger() {
    this.erreur = '';
    try {
      const res: unknown = await firstValueFrom(this.api.entreprises());
      if (Array.isArray(res)) {
        this.liste = res;
      } else if (res && typeof res === 'object' && 'content' in res && Array.isArray((res as { content: unknown }).content)) {
        this.liste = (res as { content: Entreprise[] }).content;
      } else {
        this.liste = [];
      }
    } catch (e: unknown) {
      this.liste = [];
      this.erreur = this.extraireMessageErreur(e, 'Impossible de charger les entreprises.');
    } finally {
      this.cdr.detectChanges();
    }
  }

  async creer() {
    if (this.creationEnCours) return;
    this.erreur = '';

    const payload: Record<string, string> = {};
    for (const [cle] of this.champs) {
      const val = (this.f[cle] || '').trim();
      if (!val) {
        this.erreur = 'Tous les champs de l’entreprise sont obligatoires.';
        return;
      }
      payload[cle] = val;
    }

    this.creationEnCours = true;
    try {
      if (await reussi(this.api.creerEntreprise(payload))) {
        this.f = {};
        this.ajout = false;
        await this.charger();
      }
    } catch (e: unknown) {
      this.erreur = this.extraireMessageErreur(e, "Erreur lors de l'ajout de l'entreprise.");
      this.cdr.detectChanges();
    } finally {
      this.creationEnCours = false;
      this.cdr.detectChanges();
    }
  }

  ouvrirModification(e: Entreprise) {
    this.erreurModal = '';
    this.entrepriseEnEdition = e;
    this.edit = {
      adresse: e.adresse || '',
      email: e.email || '',
      telephone: e.telephone || '',
    };
  }

  fermerModification() {
    this.entrepriseEnEdition = null;
    this.erreurModal = '';
    this.enregistrementEnCours = false;
  }

  async enregistrerModification() {
    if (!this.entrepriseEnEdition || this.enregistrementEnCours) return;
    this.erreurModal = '';

    const payload: EditionEntreprisePayload = {
      adresse: this.edit.adresse.trim(),
      email: this.edit.email.trim(),
      telephone: this.edit.telephone.trim(),
    };

    if (!payload.adresse || !payload.email || !payload.telephone) {
      this.erreurModal = "L'adresse, l'e-mail et le téléphone sont obligatoires.";
      return;
    }

    this.enregistrementEnCours = true;
    try {
      if (await reussi(this.api.modifierEntreprise(this.entrepriseEnEdition.id, payload))) {
        this.fermerModification();
        await this.charger();
      }
    } catch (e: unknown) {
      this.erreurModal = this.extraireMessageErreur(e, 'Erreur lors de la modification.');
      this.cdr.detectChanges();
    } finally {
      this.enregistrementEnCours = false;
      this.cdr.detectChanges();
    }
  }

  async basculer(e: Entreprise) {
    this.erreur = '';
    try {
      if (await reussi(this.api.activerEntreprise(e.id, !e.actif))) {
        await this.charger();
      }
    } catch (e: unknown) {
      this.erreur = this.extraireMessageErreur(e, "Erreur lors du changement d'état.");
      this.cdr.detectChanges();
    }
  }

  private extraireMessageErreur(err: unknown, fallback: string): string {
    if (!err || typeof err !== 'object') return fallback;
    const e = err as { error?: { detail?: string; message?: string }; message?: string };
    return e.error?.detail || e.error?.message || e.message || fallback;
  }
}