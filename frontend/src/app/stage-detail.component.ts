import { Component, ChangeDetectorRef, inject, OnInit } from '@angular/core';
import { DatePipe, NgClass, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { firstValueFrom, Observable } from 'rxjs';
import { ApiService, reussi } from './api.service';
import { Session } from './securite';
import { StageDetail } from './modeles';
import { LibellePipe } from './libelle.pipe';

interface ActionDecisionModal {
  mode: 'decision' | 'realiser';
  id: string;
  decision?: 'valider' | 'refuser';
  titre: string;
  label: string;
  obligatoire: boolean;
  texte: string;
}

@Component({
  standalone: true,
  imports: [NgClass, NgFor, NgIf, FormsModule, DatePipe, RouterLink, LibellePipe],
  styles: [`
    .etapes {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
      gap: 6px;
      padding: 0;
      list-style: none;
    }
    .etapes li {
      border-top: 6px solid var(--bord);
      padding-top: 6px;
      font-size: .75rem;
      display: grid;
    }
    .etapes li.VALIDEE { border-color: var(--vert); }
    .etapes li.EN_ATTENTE_VALIDATION { border-color: var(--citron); }
    .etapes li.REFUSEE { border-color: #b03030; }

    .alerte-erreur {
      margin-bottom: 1rem;
      padding: 0.75rem 1rem;
      border-radius: 10px;
      background: #fdecec;
      color: #9b1c1c;
      border-left: 4px solid #dc2626;
      font-size: 0.92rem;
    }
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
      max-width: 480px;
      padding: 1.5rem;
      box-shadow: 0 20px 45px rgba(6, 102, 140, 0.18);
      border: 1px solid #d6e4f2;
    }
    .modal-entete {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 1rem;
    }
    .modal-entete h2 {
      margin: 0;
      font-size: 1.2rem;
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
    .modal-boite textarea {
      width: 100%;
      min-height: 110px;
      padding: 0.7rem 0.85rem;
      border-radius: 10px;
      border: 1px solid #c5d9ec;
      background: #EBF2FA;
      font-family: inherit;
      font-size: 0.95rem;
      box-sizing: border-box;
      margin-top: 0.35rem;
    }
    .modal-boite textarea:focus {
      outline: none;
      border-color: #06668C;
      background: #ffffff;
    }
    .modal-actions {
      display: flex;
      justify-content: flex-end;
      gap: 0.75rem;
      margin-top: 1.25rem;
    }
  `],
  templateUrl: './stage-detail.component.html',
})
export class StageDetailComponent implements OnInit {
  api = inject(ApiService);
  private session = inject(Session);
  private cdr = inject(ChangeDetectorRef);

  id = inject(ActivatedRoute).snapshot.paramMap.get('id') || '';
  etudiant = this.session.moi?.role === 'ETUDIANT';

  d?: StageDetail;
  chargement = true;
  actionEnCours = false;
  erreur = '';
  erreurModal = '';
  modalAction: ActionDecisionModal | null = null;

  etapes = ['CAHIER_DES_CHARGES', 'CONCEPTION', 'REALISATION', 'TESTS', 'RAPPORT'];
  progression: any = {};
  livrable: any = {};
  suivi: any = {};
  observation: any = {};

  async ngOnInit() {
    await this.charger();
  }

  async charger() {
    this.erreur = '';
    this.chargement = true;

    if (!this.id) {
      this.d = undefined;
      this.chargement = false;
      this.erreur = 'Identifiant de stage manquant.';
      this.cdr.detectChanges();
      return;
    }

    try {
      const roleRoute = this.etudiant ? 'etudiant' : 'enseignant';
      const res: unknown = await firstValueFrom(this.api.detail(roleRoute, this.id));
      const data = res && typeof res === 'object' && 'data' in res
        ? (res as { data: StageDetail }).data
        : (res as StageDetail);

      if (data && typeof data === 'object') {
        this.d = {
          ...data,
          progressions: Array.isArray(data.progressions) ? data.progressions : [],
          livrables: Array.isArray(data.livrables) ? data.livrables : [],
          suivis: Array.isArray(data.suivis) ? data.suivis : [],
          observations: Array.isArray(data.observations) ? data.observations : [],
        };
      } else {
        this.d = undefined;
      }
    } catch (e: unknown) {
      this.d = undefined;
      this.erreur = this.extraireMessageErreur(e, 'Impossible de charger le détail du stage.');
    } finally {
      this.chargement = false;
      this.cdr.detectChanges();
    }
  }

  async faire(appel: Observable<unknown>) {
    if (this.actionEnCours) return false;
    this.erreur = '';
    this.actionEnCours = true;
    try {
      const ok = await reussi(appel);
      if (ok) await this.charger();
      return ok;
    } catch (e: unknown) {
      this.erreur = this.extraireMessageErreur(e, "L'action a échoué.");
      this.cdr.detectChanges();
      return false;
    } finally {
      this.actionEnCours = false;
      this.cdr.detectChanges();
    }
  }

  etat(etape: string) {
    const p = (this.d?.progressions ?? []).filter(x => x.etape === etape).pop();
    return p?.statut ?? 'NON_DECLAREE';
  }

  get enAttente() {
    return (this.d?.progressions ?? []).filter(p => p.statut === 'EN_ATTENTE_VALIDATION');
  }

  async declarer() {
    if (await this.faire(this.api.declarer(this.id, this.progression))) this.progression = {};
  }

  async deposer() {
    const { progressionId, ...reste } = this.livrable;
    if (!progressionId) {
      this.erreur = 'Veuillez sélectionner une étape en attente.';
      this.cdr.detectChanges();
      return;
    }
    if (await this.faire(this.api.deposer(this.id, progressionId, reste))) this.livrable = {};
  }

  async planifier() {
    if (await this.faire(this.api.planifier(this.id, this.suivi))) this.suivi = {};
  }

  async observer() {
    const { suiviId, ...reste } = this.observation;
    if (!suiviId) {
      this.erreur = 'Veuillez sélectionner une réunion.';
      this.cdr.detectChanges();
      return;
    }
    if (await this.faire(this.api.observer(this.id, suiviId, reste))) this.observation = {};
  }

  decider(id: string, decision: 'valider' | 'refuser') {
    this.erreurModal = '';
    this.modalAction = {
      mode: 'decision',
      id,
      decision,
      titre: decision === 'valider' ? 'Valider la progression' : 'Refuser la progression',
      label: decision === 'valider' ? 'Commentaire (facultatif)' : 'Motif du refus',
      obligatoire: decision === 'refuser',
      texte: '',
    };
  }

  realiser(id: string) {
    this.erreurModal = '';
    this.modalAction = {
      mode: 'realiser',
      id,
      titre: 'Saisir le compte rendu',
      label: 'Compte rendu de la réunion',
      obligatoire: true,
      texte: '',
    };
  }

  fermerModal() {
    this.modalAction = null;
    this.erreurModal = '';
  }

  async confirmerModal() {
    if (!this.modalAction) return;
    const texte = this.modalAction.texte.trim();
    if (this.modalAction.obligatoire && !texte) {
      this.erreurModal = 'Ce champ est obligatoire.';
      return;
    }

    const action = this.modalAction;
    this.fermerModal();

    if (action.mode === 'decision' && action.decision) {
      await this.faire(this.api.decider(this.id, action.id, action.decision, texte));
    } else if (action.mode === 'realiser') {
      await this.faire(this.api.realiser(this.id, action.id, texte));
    }
  }

  private extraireMessageErreur(err: unknown, fallback: string): string {
    if (!err || typeof err !== 'object') return fallback;
    const e = err as { error?: { detail?: string; message?: string }; message?: string };
    return e.error?.detail || e.error?.message || e.message || fallback;
  }
}