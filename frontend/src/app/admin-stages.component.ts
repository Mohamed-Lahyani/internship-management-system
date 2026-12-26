import { Component, inject, OnInit } from '@angular/core';
import { NgClass, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ApiService, reussi } from './api.service';
import { Entreprise, Stage, Utilisateur } from './modeles';

@Component({
  standalone: true,
  imports: [NgClass, NgFor, NgIf, FormsModule, RouterLink],
  template: `
    <div class="tete">
      <div><p class="sur">Administration</p><h1>Stages</h1><p class="gris">Créez les stages et affectez les encadrants.</p></div>
      <button class="btn" (click)="ajout = !ajout">{{ ajout ? 'Fermer' : '+ Ajouter un stage' }}</button>
    </div>
    <form class="carte grille" *ngIf="ajout" (ngSubmit)="creer()">
      <label>Étudiant <select name="etudiantId" [(ngModel)]="f.etudiantId" required>
        <option *ngFor="let e of etudiants" [value]="e.id">{{ e.nom }} {{ e.prenom }}</option></select></label>
      <label>Entreprise <select name="entrepriseId" [(ngModel)]="f.entrepriseId" required>
        <option *ngFor="let e of entreprises" [value]="e.id">{{ e.raisonSociale }}</option></select></label>
      <label class="large">Sujet <input name="sujet" [(ngModel)]="f.sujet" required></label>
      <label class="large">Description <textarea name="description" [(ngModel)]="f.description" required></textarea></label>
      <label>Début <input type="date" name="dateDebut" [(ngModel)]="f.dateDebut" required></label>
      <label>Fin <input type="date" name="dateFin" [(ngModel)]="f.dateFin" required></label>
      <button class="btn">Créer le stage</button>
    </form>
    <div class="carte defile"><table>
      <tr><th>Sujet</th><th>Étudiant</th><th>Entreprise</th><th>Statut</th><th></th></tr>
      <tr *ngFor="let s of stages">
        <td class="code">{{ s.sujet }}</td><td>{{ s.etudiant }}</td><td>{{ s.entreprise }}</td>
        <td><span class="etat" [ngClass]="s.statut">{{ s.statut }}</span></td>
        <td><a class="btn contour petit" [routerLink]="['/admin/stages', s.id]">Détail</a></td>
      </tr>
    </table></div>`,
})
export class AdminStagesComponent implements OnInit {
  private api = inject(ApiService);
  stages: Stage[] = [];
  etudiants: Utilisateur[] = [];
  entreprises: Entreprise[] = [];
  ajout = false;
  f: any = {};

  async ngOnInit() {
    this.charger();
    this.etudiants = (await firstValueFrom(this.api.comptes('etudiants'))).filter(u => u.actif);
    this.entreprises = (await firstValueFrom(this.api.entreprises())).filter(e => e.actif);
  }
  async charger() { this.stages = await firstValueFrom(this.api.stages()); }
  async creer() {
    if (await reussi(this.api.creerStage(this.f))) { this.f = {}; this.ajout = false; this.charger(); }
  }
}
