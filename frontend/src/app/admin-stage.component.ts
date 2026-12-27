import { Component, ChangeDetectorRef, inject, OnInit } from '@angular/core';
import { NgClass, NgFor, NgIf } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { firstValueFrom, Observable } from 'rxjs';
import { ApiService, reussi } from './api.service';
import { Stage, Utilisateur } from './modeles';
import { LibellePipe } from './libelle.pipe';

@Component({
  standalone: true,
  imports: [NgClass, NgFor, NgIf, RouterLink, LibellePipe],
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
    .info-vide {
      margin-top: 1rem;
    }
  `],
  template: `
    <p><a routerLink="/admin/stages">← Stages</a></p>

    <div class="alerte-erreur" *ngIf="erreur">{{ erreur }}</div>

    <ng-container *ngIf="s; else chargementTpl">
      <h1>{{ s.sujet }}</h1>

      <div class="carte">
        <p>{{ s.description }}</p>
        <p>
          Étudiant : {{ s.etudiant }}<br>
          Entreprise : {{ s.entreprise }}<br>
          Du {{ s.dateDebut }} au {{ s.dateFin }}<br>
          Encadrant : {{ s.encadrant || 'aucun' }}
        </p>
        <span class="etat" [ngClass]="s.statut">{{ s.statut | libelle }}</span>
      </div>

      <div class="carte grille" *ngIf="s.statut === 'PLANIFIE' || s.statut === 'EN_COURS'">
        <label>
          Encadrant
          <select #ens>
            <option value="">Choisir un encadrant</option>
            <option *ngFor="let e of enseignants; trackBy: parId" [value]="e.id">
              {{ e.nom }} {{ e.prenom }}
            </option>
          </select>
        </label>

        <button
          class="btn"
          type="button"
          [disabled]="actionEnCours"
          (click)="ens.value && faire(api.affecter(s.id, ens.value))"
        >
          Affecter
        </button>

        <button
          class="btn"
          type="button"
          *ngIf="s.statut === 'PLANIFIE'"
          [disabled]="actionEnCours"
          (click)="faire(api.demarrer(s.id))"
        >
          Démarrer le stage
        </button>

        <label>
          Motif d'annulation
          <input #motif maxlength="300">
        </label>

        <button
          class="btn contour"
          type="button"
          [disabled]="actionEnCours"
          (click)="motif.value.trim() && faire(api.annulerStage(s.id, motif.value.trim()))"
        >
          Annuler le stage
        </button>
      </div>

      <p class="carte" *ngIf="s.motifAnnulation">
        Motif d'annulation : {{ s.motifAnnulation }}
      </p>
    </ng-container>

    <ng-template #chargementTpl>
      <div class="carte info-vide" *ngIf="!erreur">
        Chargement du dossier de stage...
      </div>
    </ng-template>
  `,
})
export class AdminStageComponent implements OnInit {
  api = inject(ApiService);
  private cdr = inject(ChangeDetectorRef);
  private id = inject(ActivatedRoute).snapshot.paramMap.get('id') || '';

  s?: Stage;
  enseignants: Utilisateur[] = [];
  erreur = '';
  actionEnCours = false;

  async ngOnInit() {
    if (!this.id) {
      this.erreur = 'Identifiant de stage manquant.';
      this.cdr.detectChanges();
      return;
    }
    await Promise.all([
      this.charger(),
      this.chargerEnseignants(),
    ]);
  }

  parId(_index: number, u: Utilisateur) {
    return u.id;
  }

  private extraireListe<T>(res: unknown): T[] {
    if (Array.isArray(res)) return res;
    if (res && typeof res === 'object') {
      const obj = res as Record<string, unknown>;
      for (const cle of ['content', 'items', 'data', 'utilisateurs']) {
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
      const res: unknown = await firstValueFrom(this.api.stage(this.id));
      if (res && typeof res === 'object' && 'data' in res && (res as { data: unknown }).data) {
        this.s = (res as { data: Stage }).data;
      } else {
        this.s = res as Stage;
      }
    } catch (e: unknown) {
      this.s = undefined;
      this.erreur = this.extraireMessageErreur(e, 'Impossible de charger le détail du stage.');
    } finally {
      this.cdr.detectChanges();
    }
  }

  async chargerEnseignants() {
    try {
      const res: unknown = await firstValueFrom(this.api.comptes('enseignants'));
      this.enseignants = this.extraireListe<Utilisateur>(res).filter(u => u.actif);
    } catch (e: unknown) {
      this.erreur = this.extraireMessageErreur(e, 'Impossible de charger la liste des enseignants.');
    } finally {
      this.cdr.detectChanges();
    }
  }

  async faire(appel: Observable<unknown>) {
    if (this.actionEnCours) return;
    this.erreur = '';
    this.actionEnCours = true;
    try {
      if (await reussi(appel)) {
        await this.charger();
      }
    } catch (e: unknown) {
      this.erreur = this.extraireMessageErreur(e, "L'action a échoué.");
      this.cdr.detectChanges();
    } finally {
      this.actionEnCours = false;
      this.cdr.detectChanges();
    }
  }

  private extraireMessageErreur(err: unknown, fallback: string): string {
    if (!err || typeof err !== 'object') return fallback;
    const e = err as { error?: { detail?: string; message?: string }; message?: string };
    return e.error?.detail || e.error?.message || e.message || fallback;
  }
}