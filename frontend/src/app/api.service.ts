import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { firstValueFrom, Observable } from 'rxjs';
import * as M from './modeles';

/** Tous les appels HTTP vers l'API REST. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  moi() { return this.http.get<M.Moi>('/api/moi'); }
  connexion(email: string, motDePasse: string) {
  const body = new HttpParams()
    .set('username', email)
    .set('password', motDePasse);

  return this.http.post('/api/login', body.toString(), {
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    withCredentials: true,
  });
}
  deconnexion() { return this.http.post('/api/logout', {}); }

  // Administrateur
  comptes(type: 'etudiants' | 'enseignants') { return this.http.get<M.Utilisateur[]>(`/api/admin/${type}`); }
  creerCompte(type: string, demande: object) { return this.http.post(`/api/admin/${type}`, demande); }
  modifierCompte(type: string, id: string, nom: string, prenom: string) { return this.http.put(`/api/admin/${type}/${id}`, { nom, prenom }); }
  activerCompte(type: string, id: string, actif: boolean) { return this.http.put(`/api/admin/${type}/${id}/etat?actif=${actif}`, {}); }
  entreprises() { return this.http.get<M.Entreprise[]>('/api/admin/entreprises'); }
  creerEntreprise(demande: object) { return this.http.post('/api/admin/entreprises', demande); }
  modifierEntreprise(id: string, c: object) { return this.http.put(`/api/admin/entreprises/${id}`, c); }
  activerEntreprise(id: string, actif: boolean) { return this.http.put(`/api/admin/entreprises/${id}/etat?actif=${actif}`, {}); }
  stages() { return this.http.get<M.Stage[]>('/api/admin/stages'); }
  stage(id: string) { return this.http.get<M.Stage>(`/api/admin/stages/${id}`); }
  creerStage(demande: object) { return this.http.post('/api/admin/stages', demande); }
  affecter(id: string, enseignantId: string) { return this.http.post(`/api/admin/stages/${id}/affecter`, { enseignantId }); }
  demarrer(id: string) { return this.http.post(`/api/admin/stages/${id}/demarrer`, {}); }
  annulerStage(id: string, texte: string) { return this.http.post(`/api/admin/stages/${id}/annuler`, { texte }); }
  statistiques() { return this.http.get<M.Statistiques>('/api/admin/statistiques'); }

  // Enseignant et étudiant : espace = 'enseignant' ou 'etudiant'
  mesStages(espace: string) { return this.http.get<M.Stage[]>(`/api/${espace}/stages`); }
  detail(espace: string, id: string) { return this.http.get<M.StageDetail>(`/api/${espace}/stages/${id}`); }
  declarer(stage: string, demande: object) { return this.http.post(`/api/etudiant/stages/${stage}/progressions`, demande); }
  deposer(stage: string, progression: string, demande: object) { return this.http.post(`/api/etudiant/stages/${stage}/progressions/${progression}/livrables`, demande); }
  planifier(stage: string, demande: object) { return this.http.post(`/api/enseignant/stages/${stage}/reunions`, demande); }
  realiser(stage: string, id: string, texte: string) { return this.http.post(`/api/enseignant/stages/${stage}/reunions/${id}/realiser`, { texte }); }
  annulerSuivi(stage: string, id: string) { return this.http.post(`/api/enseignant/stages/${stage}/reunions/${id}/annuler`, {}); }
  observer(stage: string, reunion: string, demande: object) { return this.http.post(`/api/enseignant/stages/${stage}/reunions/${reunion}/observations`, demande); }
  decider(stage: string, id: string, decision: 'valider' | 'refuser', texte: string) {
    return this.http.post(`/api/enseignant/stages/${stage}/progressions/${id}/${decision}`, { texte });
  }
}

/** Attend la réponse ; renvoie false en cas d'erreur (déjà affichée par l'intercepteur). */
export async function reussi(appel: Observable<unknown>): Promise<boolean> {
  try { await firstValueFrom(appel); return true; } catch { return false; }
}
