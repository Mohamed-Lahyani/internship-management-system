import { Component, inject, OnInit } from '@angular/core';
import { NgClass, NgFor, NgIf } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { firstValueFrom, Observable } from 'rxjs';
import { ApiService, reussi } from './api.service';
import { Stage, Utilisateur } from './modeles';

@Component({
  standalone: true,
  imports: [NgClass, NgFor, NgIf, RouterLink],
  template: `
    <ng-container *ngIf="s">
      <p><a routerLink="/admin/stages">← Gestion des stages</a></p>
      <h1>{{ s.sujet }}</h1>
      <div class="carte">
        <p>{{ s.description }}</p>
        <p>Étudiant : {{ s.etudiant }}<br>Entreprise : {{ s.entreprise }}<br>Du {{ s.dateDebut }} au {{ s.dateFin }}<br>
          Encadrant : {{ s.encadrant || 'aucun' }}</p>
        <span class="etat" [ngClass]="s.statut">{{ s.statut }}</span>
      </div>
      <div class="carte grille" *ngIf="s.statut === 'PLANIFIE' || s.statut === 'EN_COURS'">
        <label>Encadrant <select #ens>
          <option value="">Choisir un encadrant</option>
          <option *ngFor="let e of enseignants" [value]="e.id">{{ e.nom }} {{ e.prenom }}</option>
        </select></label>
        <button class="btn" (click)="ens.value && faire(api.affecter(s.id, ens.value))">Affecter</button>
        <button class="btn" *ngIf="s.statut === 'PLANIFIE'" (click)="faire(api.demarrer(s.id))">Démarrer le stage</button>
        <label>Motif d'annulation <input #motif maxlength="300"></label>
        <button class="btn contour" (click)="motif.value.trim() && faire(api.annulerStage(s.id, motif.value))">Annuler le stage</button>
      </div>
      <p class="carte" *ngIf="s.motifAnnulation">Motif d'annulation : {{ s.motifAnnulation }}</p>
    </ng-container>`,
})
export class AdminStageComponent implements OnInit {
  api = inject(ApiService);
  private id = inject(ActivatedRoute).snapshot.paramMap.get('id')!;
  s?: Stage;
  enseignants: Utilisateur[] = [];

  async ngOnInit() {
    this.charger();
    this.enseignants = (await firstValueFrom(this.api.comptes('enseignants'))).filter(u => u.actif);
  }
  async charger() { this.s = await firstValueFrom(this.api.stage(this.id)); }
  async faire(appel: Observable<unknown>) { if (await reussi(appel)) this.charger(); }
}
