import { Component, ChangeDetectorRef, inject, OnInit } from '@angular/core';
import { DecimalPipe, NgFor, NgIf } from '@angular/common';
import { firstValueFrom } from 'rxjs';
import { ApiService } from './api.service';
import { Statistiques } from './modeles';
import { LibellePipe } from './libelle.pipe';

interface LigneStat {
  libelle: string;
  nombre: number;
}

interface SegmentDonut {
  statut: string;
  nombre: number;
  couleur: string;
  longueur: number;
  decalage: number;
}

@Component({
  standalone: true,
  imports: [DecimalPipe, NgFor, NgIf, LibellePipe],
  styles: [`
    .statut { border-top: 4px solid var(--fonce); margin: 0; }
    .statut b { display: block; font-size: 2rem; color: var(--fonce); }
    .barre { height: 10px; border-radius: 9px; background: #dceaf6; overflow: hidden; }
    .barre div { height: 100%; background: var(--vert); transition: width 0.35s ease; }
    .alerte-erreur {
      margin-bottom: 1rem;
      padding: 0.75rem 1rem;
      border-radius: 10px;
      background: #fdecec;
      color: #9b1c1c;
      border-left: 4px solid #dc2626;
      font-size: 0.92rem;
    }
    .grille-graphes {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(290px, 1fr));
      gap: 1rem;
      margin-bottom: 1rem;
    }
    .donut-wrap {
      display: flex;
      align-items: center;
      gap: 1.5rem;
      flex-wrap: wrap;
    }
    .donut-svg {
      width: 150px;
      height: 150px;
      flex-shrink: 0;
      transform: rotate(-90deg);
    }
    .donut-centre {
      font-size: 1.35rem;
      font-weight: 700;
      fill: var(--fonce);
      transform: rotate(90deg);
      transform-origin: center;
    }
    .legende {
      display: flex;
      flex-direction: column;
      gap: 0.5rem;
      font-size: 0.92rem;
    }
    .legende-ligne {
      display: flex;
      align-items: center;
      gap: 0.55rem;
    }
    .puce {
      width: 11px;
      height: 11px;
      border-radius: 999px;
      flex-shrink: 0;
    }
    .barres-liste {
      display: flex;
      flex-direction: column;
      gap: 0.75rem;
    }
    .barre-item-tete {
      display: flex;
      justify-content: space-between;
      font-size: 0.9rem;
      margin-bottom: 0.25rem;
    }
    .barre-piste {
      height: 10px;
      border-radius: 999px;
      background: #EBF2FA;
      overflow: hidden;
    }
    .barre-remplissage {
      height: 100%;
      border-radius: 999px;
      background: linear-gradient(90deg, #06668C, #427AA1);
      transition: width 0.35s ease;
    }
    .barre-remplissage.vert {
      background: linear-gradient(90deg, #4f772d, #679436);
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
          {{ s | libelle }}
          <b>{{ (stats.stagesParStatut && stats.stagesParStatut[s]) || 0 }}</b>
        </div>
      </div>

      <br>

      <div class="grille-graphes">
        <div class="carte">
          <h2>Répartition (Donut)</h2>
          <div class="donut-wrap" *ngIf="totalStages > 0; else sansDonut">
            <svg class="donut-svg" viewBox="0 0 120 120" aria-label="Répartition des stages par statut">
              <circle
                cx="60" cy="60" r="44"
                fill="none"
                stroke="#EBF2FA"
                stroke-width="16"
              />
              <circle
                *ngFor="let seg of segmentsDonut; trackBy: parSegment"
                cx="60" cy="60" r="44"
                fill="none"
                [attr.stroke]="seg.couleur"
                stroke-width="16"
                [attr.stroke-dasharray]="seg.longueur + ' ' + circonference"
                [attr.stroke-dashoffset]="-seg.decalage"
              />
              <text x="60" y="65" text-anchor="middle" class="donut-centre">{{ totalStages }}</text>
            </svg>

            <div class="legende">
              <div class="legende-ligne" *ngFor="let seg of segmentsDonut; trackBy: parSegment">
                <span class="puce" [style.background]="seg.couleur"></span>
                <span>{{ seg.statut | libelle }} : <strong>{{ seg.nombre }}</strong></span>
              </div>
            </div>
          </div>
          <ng-template #sansDonut>
            <p class="gris">Aucun stage enregistré.</p>
          </ng-template>
        </div>

        <div class="carte">
          <div class="tete">
            <h2>Progression des étapes</h2>
            <h2>{{ tauxValide | number:'1.0-1' }} %</h2>
          </div>
          <div class="barre">
            <div [style.width.%]="tauxValide"></div>
          </div>
          <p class="gris" style="margin-top: 0.9rem;">
            Taux global de validation des étapes sur l'ensemble des dossiers.
          </p>
        </div>
      </div>

      <div class="grille-graphes">
        <div class="carte" *ngFor="let t of tableaux; trackBy: parTitre">
          <h2>Répartition par {{ t.titre.toLowerCase() }}</h2>
          <div class="barres-liste" *ngIf="t.lignes.length > 0; else videBarre">
            <div *ngFor="let r of t.lignes; trackBy: parLibelle">
              <div class="barre-item-tete">
                <span>{{ r.libelle }}</span>
                <strong>{{ r.nombre }}</strong>
              </div>
              <div class="barre-piste">
                <div
                  class="barre-remplissage"
                  [class.vert]="t.titre === 'Encadrant'"
                  [style.width.%]="pourcentageBarre(r.nombre, t.lignes)"
                ></div>
              </div>
            </div>
          </div>
          <ng-template #videBarre>
            <p class="gris">Aucune donnée.</p>
          </ng-template>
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

  readonly rayon = 44;
  readonly circonference = 2 * Math.PI * this.rayon;

  statuts = ['PLANIFIE', 'EN_COURS', 'TERMINE', 'ANNULE'];
  couleursStatuts: Record<string, string> = {
    PLANIFIE: '#427AA1',
    EN_COURS: '#06668C',
    TERMINE: '#679436',
    ANNULE: '#c0392b',
  };

  stats?: Statistiques;
  tauxValide = 0;
  totalStages = 0;
  segmentsDonut: SegmentDonut[] = [];
  erreur = '';
  tableaux: { titre: string; lignes: LigneStat[] }[] = [];

  async ngOnInit() {
    await this.charger();
  }

  parStatut(_index: number, s: string) {
    return s;
  }

  parSegment(_index: number, seg: SegmentDonut) {
    return seg.statut;
  }

  parTitre(_index: number, t: { titre: string }) {
    return t.titre;
  }

  parLibelle(_index: number, r: LigneStat) {
    return r.libelle;
  }

  pourcentageBarre(valeur: number, lignes: LigneStat[]): number {
    const max = Math.max(1, ...lignes.map(l => l.nombre));
    return Math.min(100, (valeur / max) * 100);
  }

  private calculerDonut(stagesParStatut: Record<string, number>) {
    const valeurs = this.statuts.map(statut => ({
      statut,
      nombre: Number(stagesParStatut[statut] ?? 0),
      couleur: this.couleursStatuts[statut] || '#06668C',
    }));

    this.totalStages = valeurs.reduce((acc, item) => acc + item.nombre, 0);
    if (this.totalStages === 0) {
      this.segmentsDonut = [];
      return;
    }

    let cumul = 0;
    this.segmentsDonut = valeurs
      .filter(item => item.nombre > 0)
      .map(item => {
        const longueur = (item.nombre / this.totalStages) * this.circonference;
        const segment: SegmentDonut = {
          ...item,
          longueur,
          decalage: cumul,
        };
        cumul += longueur;
        return segment;
      });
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
        this.segmentsDonut = [];
        this.totalStages = 0;
        this.erreur = 'Réponse de statistiques invalide.';
        return;
      }

      const stagesParStatut: Record<string, number> = {};
      if (data.stagesParStatut && typeof data.stagesParStatut === 'object') {
        for (const [k, v] of Object.entries(data.stagesParStatut)) {
          stagesParStatut[k] = Number(v ?? 0);
        }
      }

      this.tauxValide = Math.max(0, Math.min(100, Number(data.tauxEtapesValidees ?? 0)));
      this.stats = {
        ...data,
        stagesParStatut,
        tauxEtapesValidees: this.tauxValide,
      };

      this.calculerDonut(stagesParStatut);

      this.tableaux = [
        { titre: 'Entreprise', lignes: this.normaliserLignes(data.stagesParEntreprise) },
        { titre: 'Encadrant', lignes: this.normaliserLignes(data.stagesParEncadrant) },
      ];
    } catch (e: unknown) {
      this.stats = undefined;
      this.tableaux = [];
      this.segmentsDonut = [];
      this.totalStages = 0;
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