import { Component, inject, OnInit } from '@angular/core';
import { NgFor, NgIf } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { ApiService, reussi } from './api.service';
import { Utilisateur } from './modeles';

@Component({
  standalone: true,
  imports: [NgFor, NgIf, FormsModule],
  template: `
    <div class="tete">
      <div><p class="sur">Administration</p><h1>{{ type === 'etudiants' ? 'Étudiants' : 'Enseignants' }}</h1>
        <p class="gris">Consultez les dossiers et gérez les profils.</p></div>
      <button class="btn" (click)="ajout = !ajout">{{ ajout ? 'Fermer' : '+ Ajouter' }}</button>
    </div>
    <form class="carte grille" *ngIf="ajout" (ngSubmit)="creer()">
      <label>Matricule <input name="matricule" [(ngModel)]="f.matricule" required></label>
      <label>Prénom <input name="prenom" [(ngModel)]="f.prenom" required></label>
      <label>Nom <input name="nom" [(ngModel)]="f.nom" required></label>
      <label>Adresse e-mail <input name="email" type="email" [(ngModel)]="f.email" required></label>
      <label>Mot de passe (8 min.) <input name="motDePasse" type="password" [(ngModel)]="f.motDePasse" required minlength="8"></label>
      <ng-container *ngIf="type === 'etudiants'; else grade">
        <label>Niveau <input name="niveau" [(ngModel)]="f.niveau" required></label>
        <label>Spécialité <input name="specialite" [(ngModel)]="f.specialite" required></label>
      </ng-container>
      <ng-template #grade><label>Grade <input name="grade" [(ngModel)]="f.grade" required></label></ng-template>
      <button class="btn">Créer le compte</button>
    </form>
    <div class="carte defile"><table>
      <tr><th>Matricule</th><th>Adresse e-mail</th><th>{{ type === 'etudiants' ? 'Parcours' : 'Grade' }}</th><th>Nom et prénom</th><th>État du compte</th></tr>
      <tr *ngFor="let u of liste" [class.inactif]="!u.actif">
        <td class="code">{{ u.matricule }}</td><td>{{ u.email }}</td><td>{{ u.detail }}</td>
        <td>{{ u.nom }} {{ u.prenom }} <button class="btn contour petit" (click)="modifier(u)">Modifier</button></td>
        <td><button class="btn contour petit" (click)="basculer(u)">{{ u.actif ? 'Désactiver' : 'Réactiver' }}</button></td>
      </tr>
    </table></div>`,
})
export class ComptesComponent implements OnInit {
  private api = inject(ApiService);
  type: 'etudiants' | 'enseignants' = inject(ActivatedRoute).snapshot.data['type'];
  ajout = false;
  liste: Utilisateur[] = [];
  f: any = {};

  ngOnInit() { this.charger(); }
  async charger() { this.liste = await firstValueFrom(this.api.comptes(this.type)); }
  async creer() {
    if (await reussi(this.api.creerCompte(this.type, this.f))) { this.f = {}; this.ajout = false; this.charger(); }
  }
  async modifier(u: Utilisateur) {
    const prenom = prompt('Prénom', u.prenom);
    const nom = prompt('Nom', u.nom);
    if (prenom && nom && await reussi(this.api.modifierCompte(this.type, u.id, nom, prenom))) this.charger();
  }
  async basculer(u: Utilisateur) {
    if (await reussi(this.api.activerCompte(this.type, u.id, !u.actif))) this.charger();
  }
}
