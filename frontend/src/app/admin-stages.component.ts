import { Component, ChangeDetectorRef, inject, OnInit } from '@angular/core';
import { NgClass, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ApiService, reussi } from './api.service';
import { Entreprise, Stage, Utilisateur } from './modeles';
import { LibellePipe } from './libelle.pipe';

interface FormulaireStage {
  etudiantId?: string;
  entrepriseId?: string;
  sujet?: string;
  description?: string;
  dateDebut?: string;
  dateFin?: string;
}

@Component({
  standalone: true,
  imports: [NgClass, NgFor, NgIf, FormsModule, RouterLink, LibellePipe],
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
  `],
  template: `
    <div class="tete">
      <div>
        <p class="sur">Administration</p>
        <h1>Stages</h1>
        <p class="gris">Créez les stages et affectez les encadrants.</p>
      </div>
      <button class="btn" type="button" (click)="ajout = !ajout">
        {{ ajout ? 'Fermer' : '+ Ajouter un stage' }}
      </button>
    </div>

    <div class="alerte-erreur" *ngIf="erreur">{{ erreur }}</div>

    <form class="carte grille" *ngIf="ajout" (ngSubmit)="creer()">
      <label>
        Étudiant
        <select name="etudiantId" [(ngModel)]="f.etudiantId" required>
          <option value="" disabled selected>Choisir un étudiant</option>
          <option *ngFor="let e of etudiants; trackBy: parId" [value]="e.id">
            {{ e.nom }} {{ e.prenom }}
          </option>
        </select>
      </label>

      <label>
        Entreprise
        <select name="entrepriseId" [(ngModel)]="f.entrepriseId" required>
          <option value="" disabled selected>Choisir une entreprise</option>
          <option *ngFor="let e of entreprises; trackBy: parId" [value]="e.id">
            {{ e.raisonSociale }}
          </option>
        </select>
      </label>

      <label class="large">
        Sujet
        <input name="sujet" [(ngModel)]="f.sujet" required>
      </label>

      <label class="large">
        Description
        <textarea name="description" [(ngModel)]="f.description" required></textarea>
      </label>

      <label>
        Début
        <input type="date" name="dateDebut" [(ngModel)]="f.dateDebut" required>
      </label>

      <label>
        Fin
        <input type="date" name="dateFin" [(ngModel)]="f.dateFin" required>
      </label>

      <button class="btn" type="submit" [disabled]="creationEnCours">
        {{ creationEnCours ? 'Création...' : 'Créer le stage' }}
      </button>
    </form>

    <div class="carte defile">
      <table>
        <tr>
          <th>Sujet</th>
          <th>Étudiant</th>
          <th>Entreprise</th>
          <th>Statut</th>
          <th></th>
        </tr>
        <tr *ngFor="let s of stages; trackBy: parId">
          <td class="code">{{ s.sujet }}</td>
          <td>{{ s.etudiant }}</td>
          <td>{{ s.entreprise }}</td>
          <td><span class="etat" [ngClass]="s.statut">{{ s.statut | libelle }}</span></td>
          <td><a class="btn contour petit" [routerLink]="['/admin/stages', s.id]">Détail</a></td>
        </tr>
        <tr *ngIf="stages.length === 0">
          <td colspan="5" class="gris">Aucun stage à afficher.</td>
        </tr>
      </table>
    </div>
  `,
})
export class AdminStagesComponent implements OnInit {
  private api = inject(ApiService);
  private cdr = inject(ChangeDetectorRef);

  stages: Stage[] = [];
  etudiants: Utilisateur[] = [];
  entreprises: Entreprise[] = [];
  ajout = false;
  creationEnCours = false;
  erreur = '';
  f: FormulaireStage = {};

  async ngOnInit() {
    await Promise.all([
      this.charger(),
      this.chargerOptions(),
    ]);
  }

  parId(_index: number, item: { id: number | string }) {
    return item.id;
  }

  private extraireListe<T>(res: unknown): T[] {
    if (Array.isArray(res)) return res;
    if (res && typeof res === 'object') {
      const obj = res as Record<string, unknown>;
      for (const cle of ['content', 'items', 'data', 'stages']) {
        if (Array.isArray(obj[cle])) {
          return obj[cle] as T[];
        }
      }
    }
    return [];
  }

  async charger() {
    this.erreur = '';
    try {
      const res: unknown = await firstValueFrom(this.api.stages());
      this.stages = this.extraireListe<Stage>(res);
    } catch (e: unknown) {
      this.stages = [];
      this.erreur = this.extraireMessageErreur(e, 'Impossible de charger les stages.');
    } finally {
      this.cdr.detectChanges();
    }
  }

  async chargerOptions() {
    try {
      const [resEtudiants, resEntreprises] = await Promise.all([
        firstValueFrom(this.api.comptes('etudiants')),
        firstValueFrom(this.api.entreprises()),
      ]);
      this.etudiants = this.extraireListe<Utilisateur>(resEtudiants).filter(u => u.actif);
      this.entreprises = this.extraireListe<Entreprise>(resEntreprises).filter(e => e.actif);
    } catch (e: unknown) {
      this.erreur = this.extraireMessageErreur(e, 'Impossible de charger les étudiants ou entreprises.');
    } finally {
      this.cdr.detectChanges();
    }
  }

  async creer() {
    if (this.creationEnCours) return;
    this.erreur = '';

    if (this.f.dateDebut && this.f.dateFin && this.f.dateFin < this.f.dateDebut) {
      this.erreur = 'La date de fin doit être postérieure ou égale à la date de début.';
      return;
    }

    this.creationEnCours = true;
    try {
      const payload = {
        etudiantId: this.f.etudiantId,
        entrepriseId: this.f.entrepriseId,
        sujet: (this.f.sujet || '').trim(),
        description: (this.f.description || '').trim(),
        dateDebut: this.f.dateDebut,
        dateFin: this.f.dateFin,
      };

      if (await reussi(this.api.creerStage(payload))) {
        this.f = {};
        this.ajout = false;
        await this.charger();
      }
    } catch (e: unknown) {
      this.erreur = this.extraireMessageErreur(e, 'Erreur lors de la création du stage.');
      this.cdr.detectChanges();
    } finally {
      this.creationEnCours = false;
      this.cdr.detectChanges();
    }
  }

  private extraireMessageErreur(err: unknown, fallback: string): string {
    if (!err || typeof err !== 'object') return fallback;
    const e = err as { error?: { detail?: string; message?: string }; message?: string };
    return e.error?.detail || e.error?.message || e.message || fallback;
  }
}