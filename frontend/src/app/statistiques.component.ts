import { Component, ChangeDetectorRef, inject, OnInit } from '@angular/core';
import { DecimalPipe, NgFor, NgIf } from '@angular/common';
import { firstValueFrom } from 'rxjs';
import { ApiService } from './api.service';
import { Statistiques } from './modeles';

interface LigneStat {
  libelle: string;
  nombre: number;
}

@Component({
  standalone: true,
  imports: [DecimalPipe, NgFor, NgIf],
  styles: [`
    .statut { border-top: 4px solid var(--fonce); margin: 0; }
    .statut b { display: block; font-size: 2rem; color: var(--fonce); }
    .barre { height: 10px; border-radius: 9px; background: #dceaf6; overflow: hidden; }
    .barre div { height: 100%; background: var(--vert); }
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
    <p class="sur">Administration</p>
    <h1>Statistiques</h1>
    <p class="gris">Suivez l'activité des stages et la progression des étapes.</p>

    <div class="alerte-erreur" *ngIf="erreur">{{ erreur }}</div>

    <ng-container *ngIf="stats; else chargementTpl">
      <h2>Stages par statut</h2>
      <div class="grille">
        <div class="carte statut" *ngFor="let s of statuts; trackBy: parStatut">
          {{ s }}
          <b>{{ (stats.stagesParStatut && stats.stagesParStatut[s]) || 0 }}</b>
        </div>
      </div>

      <br>

      <div class="carte">
        <div class="tete">
          <h2>Progression des étapes</h2>
          <h2>{{ tauxValide | number:'1.0-1' }} %</h2>
        </div>
        <div class="barre">
          <div [style.width.%]="tauxValide"></div>
        </div>
      </div>

      <div class="grille">
        <div class="carte defile" *ngFor="let t of tableaux; trackBy: parTitre">
          <table>
            <tr>
              <th>{{ t.titre }}</th>
              <th>Nombre</th>
            </tr>
            <tr *ngFor="let r of t.lignes; trackBy: parLibelle">
              <td>{{ r.libelle }}</td>
              <td>{{ r.nombre }}</td>
            </tr>
            <tr *ngIf="t.lignes.length === 0">
              <td colspan="2" class="gris">Aucune donnée.</td>
            </tr>
          </table>
        </div>
      </div>
    </ng-container>

    <ng-template #chargementTpl>
      <div class="carte" *ngIf="!erreur">Chargement des statistiques...</div>
    </ng-template>
  `,
})
export class StatistiquesComponent implements OnInit {
  private api = inject(ApiService);
  private cdr = inject(ChangeDetectorRef);

  statuts = ['PLANIFIE', 'EN_COURS', 'TERMINE', 'ANNULE'];
  stats?: Statistiques;
  tauxValide = 0;
  erreur = '';
  tableaux: { titre: string; lignes: LigneStat[] }[] = [];

  async ngOnInit() {
    await this.charger();
  }

  parStatut(_index: number, s: string) {
    return s;
  }

  parTitre(_index: number, t: { titre: string }) {
    return t.titre;
  }

  parLibelle(_index: number, r: LigneStat) {
    return r.libelle;
  }

  private normaliserLignes(source: unknown): LigneStat[] {
    if (Array.isArray(source)) {
      return source.map((item: any) => ({
        libelle: String(item?.libelle ?? item?.nom ?? item?.raisonSociale ?? ''),
        nombre: Number(item?.nombre ?? item?.count ?? item?.total ?? 0),
      }));
    }
    if (source && typeof source === 'object') {
      return Object.entries(source as Record<string, unknown>).map(([libelle, nombre]) => ({
        libelle,
        nombre: Number(nombre ?? 0),
      }));
    }
    return [];
  }

  async charger() {
    this.erreur = '';
    try {
      const res: any = await firstValueFrom(this.api.statistiques());
      const data: any = res?.data ?? res;

      if (!data || typeof data !== 'object') {
        this.stats = undefined;
        this.tableaux = [];
        this.erreur = 'Réponse de statistiques invalide.';
        return;
      }

      const stagesParStatut: Record<string, number> = {};
      if (data.stagesParStatut && typeof data.stagesParStatut === 'object') {
        for (const [k, v] of Object.entries(data.stagesParStatut)) {
          stagesParStatut[k] = Number(v ?? 0);
        }
      }

      this.tauxValide = Number(data.tauxEtapesValidees ?? 0);
      this.stats = {
        ...data,
        stagesParStatut,
        tauxEtapesValidees: this.tauxValide,
      };

      this.tableaux = [
        { titre: 'Entreprise', lignes: this.normaliserLignes(data.stagesParEntreprise) },
        { titre: 'Encadrant', lignes: this.normaliserLignes(data.stagesParEncadrant) },
      ];
    } catch (e: unknown) {
      this.stats = undefined;
      this.tableaux = [];
      this.erreur = this.extraireMessageErreur(e, 'Impossible de charger les statistiques.');
    } finally {
      this.cdr.detectChanges();
    }
  }

  private extraireMessageErreur(err: unknown, fallback: string): string {
    if (!err || typeof err !== 'object') return fallback;
    const e = err as { error?: { detail?: string; message?: string }; message?: string };
    return e.error?.detail || e.error?.message || e.message || fallback;
  }
}