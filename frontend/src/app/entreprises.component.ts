import { Component, inject, OnInit } from '@angular/core';
import { NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { ApiService, reussi } from './api.service';
import { Entreprise } from './modeles';

@Component({
  standalone: true,
  imports: [NgFor, NgIf, FormsModule],
  template: `
    <div class="tete">
      <div><p class="sur">Administration</p><h1>Entreprises</h1><p class="gris">Gérez les entreprises d'accueil.</p></div>
      <button class="btn" (click)="ajout = !ajout">{{ ajout ? 'Fermer' : '+ Ajouter' }}</button>
    </div>
    <form class="carte grille" *ngIf="ajout" (ngSubmit)="creer()">
      <label *ngFor="let c of champs">{{ c[1] }} <input [name]="c[0]" [(ngModel)]="f[c[0]]" required></label>
      <button class="btn">Ajouter l'entreprise</button>
    </form>
    <div class="carte defile"><table>
      <tr><th>Raison sociale</th><th>Ville</th><th>Contact</th><th>Actions</th></tr>
      <tr *ngFor="let e of liste" [class.inactif]="!e.actif">
        <td class="code">{{ e.raisonSociale }}</td><td>{{ e.ville }}</td><td>{{ e.email }}<br>{{ e.telephone }}</td>
        <td><button class="btn contour petit" (click)="modifier(e)">Modifier</button>
          <button class="btn contour petit" (click)="basculer(e)">{{ e.actif ? 'Désactiver' : 'Réactiver' }}</button></td>
      </tr>
    </table></div>`,
})
export class EntreprisesComponent implements OnInit {
  private api = inject(ApiService);
  liste: Entreprise[] = [];
  f: any = {};
  ajout = false;
  champs = [['raisonSociale', 'Raison sociale'], ['ville', 'Ville'], ['secteurActivite', 'Secteur'],
    ['adresse', 'Adresse'], ['email', 'Email'], ['telephone', 'Téléphone']];

  ngOnInit() { this.charger(); }
  async charger() { this.liste = await firstValueFrom(this.api.entreprises()); }
  async creer() {
    if (await reussi(this.api.creerEntreprise(this.f))) { this.f = {}; this.ajout = false; this.charger(); }
  }
  async modifier(e: Entreprise) {
    const adresse = prompt('Adresse', e.adresse);
    const email = prompt('Email', e.email);
    const telephone = prompt('Téléphone', e.telephone);
    if (adresse && email && telephone &&
        await reussi(this.api.modifierEntreprise(e.id, { adresse, email, telephone }))) this.charger();
  }
  async basculer(e: Entreprise) {
    if (await reussi(this.api.activerEntreprise(e.id, !e.actif))) this.charger();
  }
}
