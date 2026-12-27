import { Component, ChangeDetectorRef, inject, OnInit } from '@angular/core';
import { NgFor, NgIf } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { ApiService, reussi } from './api.service';
import { Utilisateur } from './modeles';

@Component({
  standalone: true,
  imports: [NgFor, NgIf, FormsModule],
  styles: [`
    td.code { white-space: nowrap; }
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
      max-width: 440px;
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
        <h1>{{ type === 'etudiants' ? 'Étudiants' : 'Enseignants' }}</h1>
        <p class="gris">Consultez les dossiers et gérez les profils.</p>
      </div>
      <button class="btn" (click)="ajout = !ajout">{{ ajout ? 'Fermer' : '+ Ajouter' }}</button>
    </div>

    <div class="carte" *ngIf="erreur" style="border-left: 4px solid #dc2626; margin-bottom: 1rem;">
      {{ erreur }}
    </div>

    <form class="carte grille" *ngIf="ajout" (ngSubmit)="creer()">
      <label>Matricule <input name="matricule" [(ngModel)]="f.matricule" required></label>
      <label>Prénom <input name="prenom" [(ngModel)]="f.prenom" required></label>
      <label>Nom <input name="nom" [(ngModel)]="f.nom" required></label>
      <label>Adresse e-mail <input name="email" type="email" [(ngModel)]="f.email" required></label>
      <label>Mot de passe (8 min.) <input name="motDePasse" type="password" [(ngModel)]="f.motDePasse" required minlength="8" maxlength="72" autocomplete="new-password"></label>
      <ng-container *ngIf="type === 'etudiants'; else grade">
        <label>Niveau <input name="niveau" [(ngModel)]="f.niveau" required></label>
        <label>Spécialité <input name="specialite" [(ngModel)]="f.specialite" required></label>
      </ng-container>
      <ng-template #grade><label>Grade <input name="grade" [(ngModel)]="f.grade" required></label></ng-template>
      <button class="btn">Créer le compte</button>
    </form>

    <div class="carte defile">
      <table>
        <tr>
          <th>Matricule</th>
          <th>Adresse e-mail</th>
          <th>{{ type === 'etudiants' ? 'Parcours' : 'Grade' }}</th>
          <th>Nom et prénom</th>
          <th>Actions</th>
        </tr>
        <tr *ngFor="let u of liste; trackBy: parId" [class.inactif]="!u.actif">
          <td class="code">{{ u.matricule }}</td>
          <td>{{ u.email }}</td>
          <td>{{ u.detail }}</td>
          <td>{{ u.nom }} {{ u.prenom }}</td>
          <td>
            <div class="actions">
              <button class="btn contour petit" type="button" (click)="ouvrirModification(u)">Modifier</button>
              <button class="btn contour petit" type="button" (click)="basculer(u)">
                {{ u.actif ? 'Désactiver' : 'Réactiver' }}
              </button>
            </div>
          </td>
        </tr>
        <tr *ngIf="liste.length === 0">
          <td colspan="5" class="gris">Aucun compte à afficher.</td>
        </tr>
      </table>
    </div>

    <!-- Modale de modification -->
    <div class="modal-fond" *ngIf="compteEnEdition" (click)="fermerModification()">
      <div class="modal-boite" (click)="$event.stopPropagation()">
        <div class="modal-entete">
          <h2>Modifier {{ compteEnEdition.matricule }}</h2>
          <button class="modal-fermer" type="button" (click)="fermerModification()" aria-label="Fermer">×</button>
        </div>

        <div class="modal-erreur" *ngIf="erreurModal">{{ erreurModal }}</div>

        <form (ngSubmit)="enregistrerModification()">
          <div class="modal-champs">
            <label>
              Prénom
              <input name="editPrenom" [(ngModel)]="edit.prenom" required>
            </label>
            <label>
              Nom
              <input name="editNom" [(ngModel)]="edit.nom" required>
            </label>
          </div>

          <div class="modal-actions">
            <button class="btn contour" type="button" (click)="fermerModification()">Annuler</button>
            <button class="btn" type="submit">Enregistrer</button>
          </div>
        </form>
      </div>
    </div>
  `,
})
export class ComptesComponent implements OnInit {
  private api = inject(ApiService);
  private cdr = inject(ChangeDetectorRef);
  type: 'etudiants' | 'enseignants' = inject(ActivatedRoute).snapshot.data['type'];

  ajout = false;
  liste: Utilisateur[] = [];
  f: any = {};
  erreur = '';

  compteEnEdition: Utilisateur | null = null;
  edit = { nom: '', prenom: '' };
  erreurModal = '';

  ngOnInit() {
    this.charger();
  }

  parId(_index: number, u: Utilisateur) {
    return u.id;
  }

  async charger() {
    this.erreur = '';
    try {
      const res: any = await firstValueFrom(this.api.comptes(this.type));
      this.liste = Array.isArray(res) ? res : (res?.content ?? []);
    } catch (e: any) {
      this.liste = [];
      this.erreur = e?.error?.detail || e?.error?.message || 'Impossible de charger la liste.';
    } finally {
      this.cdr.detectChanges();
    }
  }

  async creer() {
    this.erreur = '';
    try {
      if (await reussi(this.api.creerCompte(this.type, this.f))) {
        this.f = {};
        this.ajout = false;
        await this.charger();
      }
    } catch (e: any) {
      this.erreur = e?.error?.detail || e?.error?.message || 'Erreur lors de la création.';
      this.cdr.detectChanges();
    }
  }

  ouvrirModification(u: Utilisateur) {
    this.erreurModal = '';
    this.compteEnEdition = u;
    this.edit = { nom: u.nom, prenom: u.prenom };
  }

  fermerModification() {
    this.compteEnEdition = null;
    this.erreurModal = '';
  }

  async enregistrerModification() {
    if (!this.compteEnEdition) return;
    this.erreurModal = '';
    const prenom = this.edit.prenom.trim();
    const nom = this.edit.nom.trim();
    if (!prenom || !nom) {
      this.erreurModal = 'Le prénom et le nom sont obligatoires.';
      return;
    }

    try {
      if (await reussi(this.api.modifierCompte(this.type, this.compteEnEdition.id, nom, prenom))) {
        this.fermerModification();
        await this.charger();
      }
    } catch (e: any) {
      this.erreurModal = e?.error?.detail || e?.error?.message || 'Erreur lors de la modification.';
      this.cdr.detectChanges();
    }
  }

  async basculer(u: Utilisateur) {
    if (await reussi(this.api.activerCompte(this.type, u.id, !u.actif))) {
      await this.charger();
    }
  }
}