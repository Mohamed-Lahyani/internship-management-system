import { Component, inject, OnInit } from '@angular/core';
import { DecimalPipe, NgFor, NgIf } from '@angular/common';
import { firstValueFrom } from 'rxjs';
import { ApiService } from './api.service';
import { Statistiques } from './modeles';

@Component({
  standalone: true,
  imports: [DecimalPipe, NgFor, NgIf],
  styles: [`
    .statut { border-top: 4px solid var(--fonce); margin: 0; } .statut b { display: block; font-size: 2rem; color: var(--fonce); }
    .barre { height: 10px; border-radius: 9px; background: #dceaf6; overflow: hidden; }
    .barre div { height: 100%; background: var(--vert); }
  `],
  template: `
    <p class="sur">Administration</p>
    <h1>Statistiques</h1>
    <p class="gris">Suivez l'activité des stages et la progression des étapes.</p>
    <ng-container *ngIf="stats">
      <h2>Stages par statut</h2>
      <div class="grille">
        <div class="carte statut" *ngFor="let s of statuts">{{ s }}<b>{{ stats.stagesParStatut[s] || 0 }}</b></div>
      </div>
      <br>
      <div class="carte">
        <div class="tete"><h2>Progression des étapes</h2><h2>{{ stats.tauxEtapesValidees | number:'1.0-1' }} %</h2></div>
        <div class="barre"><div [style.width.%]="stats.tauxEtapesValidees"></div></div>
      </div>
      <div class="grille">
        <div class="carte defile" *ngFor="let t of tableaux">
          <table><tr><th>{{ t.titre }}</th><th>Nombre</th></tr>
            <tr *ngFor="let r of t.lignes"><td>{{ r.libelle }}</td><td>{{ r.nombre }}</td></tr></table>
        </div>
      </div>
    </ng-container>`,
})
export class StatistiquesComponent implements OnInit {
  private api = inject(ApiService);
  statuts = ['PLANIFIE', 'EN_COURS', 'TERMINE', 'ANNULE'];
  stats?: Statistiques;
  tableaux: { titre: string; lignes: { libelle: string; nombre: number }[] }[] = [];

  async ngOnInit() {
    this.stats = await firstValueFrom(this.api.statistiques());
    this.tableaux = [{ titre: 'Entreprise', lignes: this.stats.stagesParEntreprise },
      { titre: 'Encadrant', lignes: this.stats.stagesParEncadrant }];
  }
}
