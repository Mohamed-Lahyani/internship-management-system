import { Component, ChangeDetectorRef, inject, OnInit } from '@angular/core';
import { NgClass, NgFor, NgIf } from '@angular/common';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ApiService } from './api.service';
import { Session } from './securite';
import { Stage } from './modeles';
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
  `],
  template: `
    <p class="sur">Espace {{ session.moi?.role === 'ETUDIANT' ? 'étudiant' : 'enseignant' }}</p>
    <h1>{{ session.moi?.role === 'ETUDIANT' ? 'Mon stage' : 'Mes étudiants' }}</h1>
    <p class="gris">Consultez les informations du stage et suivez l'avancement.</p>

    <div class="alerte-erreur" *ngIf="erreur">{{ erreur }}</div>

    <div class="carte" *ngIf="chargement && !erreur">Chargement...</div>

    <p class="carte" *ngIf="!chargement && !erreur && stages?.length === 0">
      Aucun stage pour le moment.
    </p>

    <article class="carte" *ngFor="let s of stages; trackBy: parId">
      <div class="tete">
        <p class="sur">Stage</p>
        <span class="etat" [ngClass]="s.statut">{{ s.statut | libelle }}</span>
      </div>
      <h2>{{ s.sujet }}</h2>
      <p class="gris">{{ session.moi?.role === 'ETUDIANT' ? s.entreprise : s.etudiant }}</p>
      <a class="btn" [routerLink]="['/mes-stages', s.id]">Voir le stage</a>
    </article>
  `,
})
export class MesStagesComponent implements OnInit {
  private api = inject(ApiService);
  private cdr = inject(ChangeDetectorRef);
  session = inject(Session);

  stages?: Stage[];
  chargement = true;
  erreur = '';

  async ngOnInit() {
    await this.charger();
  }

  parId(_index: number, s: Stage) {
    return s.id;
  }

  private normaliserStages(res: unknown): Stage[] {
    if (Array.isArray(res)) return res;
    if (res && typeof res === 'object') {
      const obj = res as Record<string, unknown>;
      for (const cle of ['content', 'items', 'data', 'stages']) {
        if (Array.isArray(obj[cle])) {
          return obj[cle] as Stage[];
        }
      }
      if (obj['data'] && typeof obj['data'] === 'object') {
        return [obj['data'] as Stage];
      }
      if ('id' in obj && 'sujet' in obj) {
        return [obj as unknown as Stage];
      }
    }
    return [];
  }

  async charger() {
    this.erreur = '';
    this.chargement = true;

    const role = (this.session.moi?.role || '').toLowerCase();
    if (!role) {
      this.stages = [];
      this.chargement = false;
      this.erreur = 'Session introuvable.';
      this.cdr.detectChanges();
      return;
    }

    try {
      const res: unknown = await firstValueFrom(this.api.mesStages(role));
      this.stages = this.normaliserStages(res);
    } catch (e: unknown) {
      this.stages = [];
      this.erreur = this.extraireMessageErreur(e, 'Impossible de charger les stages.');
    } finally {
      this.chargement = false;
      this.cdr.detectChanges();
    }
  }

  private extraireMessageErreur(err: unknown, fallback: string): string {
    if (!err || typeof err !== 'object') return fallback;
    const e = err as { error?: { detail?: string; message?: string }; message?: string };
    return e.error?.detail || e.error?.message || e.message || fallback;
  }
}