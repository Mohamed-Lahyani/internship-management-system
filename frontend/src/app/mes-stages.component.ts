import { Component, inject, OnInit } from '@angular/core';
import { NgClass, NgFor, NgIf } from '@angular/common';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ApiService } from './api.service';
import { Session } from './securite';
import { Stage } from './modeles';

@Component({
  standalone: true,
  imports: [NgClass, NgFor, NgIf, RouterLink],
  template: `
    <p class="sur">Espace {{ session.moi!.role === 'ETUDIANT' ? 'étudiant' : 'enseignant' }}</p>
    <h1>{{ session.moi!.role === 'ETUDIANT' ? 'Mon stage' : 'Mes étudiants' }}</h1>
    <p class="gris">Consultez les informations du stage et suivez l'avancement.</p>
    <p *ngIf="stages?.length === 0">Aucun stage pour le moment.</p>
    <article class="carte" *ngFor="let s of stages">
      <div class="tete"><p class="sur">Stage</p><span class="etat" [ngClass]="s.statut">{{ s.statut }}</span></div>
      <h2>{{ s.sujet }}</h2>
      <p class="gris">{{ session.moi!.role === 'ETUDIANT' ? s.entreprise : s.etudiant }}</p>
      <a class="btn" [routerLink]="['/mes-stages', s.id]">Voir le stage</a>
    </article>`,
})
export class MesStagesComponent implements OnInit {
  private api = inject(ApiService);
  session = inject(Session);
  stages?: Stage[];

  async ngOnInit() {
    this.stages = await firstValueFrom(this.api.mesStages(this.session.moi!.role.toLowerCase()));
  }
}
