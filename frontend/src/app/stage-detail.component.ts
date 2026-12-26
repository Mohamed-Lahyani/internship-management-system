import { Component, inject, OnInit } from '@angular/core';
import { DatePipe, NgClass, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { firstValueFrom, Observable } from 'rxjs';
import { ApiService, reussi } from './api.service';
import { Session } from './securite';
import { StageDetail } from './modeles';

@Component({
  standalone: true,
  imports: [NgClass, NgFor, NgIf, FormsModule, DatePipe, RouterLink],
  styles: [`
    .etapes { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 6px; padding: 0; list-style: none; }
    .etapes li { border-top: 6px solid var(--bord); padding-top: 6px; font-size: .75rem; display: grid; }
    .etapes li.VALIDEE { border-color: var(--vert); } .etapes li.EN_ATTENTE_VALIDATION { border-color: var(--citron); }
    .etapes li.REFUSEE { border-color: #b03030; }
  `],
  templateUrl: './stage-detail.component.html',
})
export class StageDetailComponent implements OnInit {
  api = inject(ApiService);
  private session = inject(Session);
  id = inject(ActivatedRoute).snapshot.paramMap.get('id')!;
  etudiant = this.session.moi!.role === 'ETUDIANT';
  d?: StageDetail;
  etapes = ['CAHIER_DES_CHARGES', 'CONCEPTION', 'REALISATION', 'TESTS', 'RAPPORT'];
  progression: any = {};
  livrable: any = {};
  suivi: any = {};
  observation: any = {};

  ngOnInit() { this.charger(); }
  async charger() {
    this.d = await firstValueFrom(this.api.detail(this.etudiant ? 'etudiant' : 'enseignant', this.id));
  }
  async faire(appel: Observable<unknown>) {
    const ok = await reussi(appel);
    if (ok) await this.charger();
    return ok;
  }
  etat(etape: string) {
    const p = this.d?.progressions.filter(x => x.etape === etape).pop();
    return p?.statut ?? 'NON_DECLAREE';
  }
  get enAttente() { return this.d?.progressions.filter(p => p.statut === 'EN_ATTENTE_VALIDATION') ?? []; }
  async declarer() {
    if (await this.faire(this.api.declarer(this.id, this.progression))) this.progression = {};
  }
  async deposer() {
    const { progressionId, ...reste } = this.livrable;
    if (await this.faire(this.api.deposer(this.id, progressionId, reste))) this.livrable = {};
  }
  async planifier() {
    if (await this.faire(this.api.planifier(this.id, this.suivi))) this.suivi = {};
  }
  async observer() {
    const { suiviId, ...reste } = this.observation;
    if (await this.faire(this.api.observer(this.id, suiviId, reste))) this.observation = {};
  }
  decider(id: string, decision: 'valider' | 'refuser') {
    const texte = prompt(decision === 'valider' ? 'Commentaire (facultatif)' : 'Motif du refus');
    if (texte !== null && (decision === 'valider' || texte)) this.faire(this.api.decider(this.id, id, decision, texte));
  }
  realiser(id: string) {
    const texte = prompt('Compte rendu de la réunion');
    if (texte) this.faire(this.api.realiser(this.id, id, texte));
  }
}
