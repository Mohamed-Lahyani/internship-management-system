import { inject, Injectable, signal } from '@angular/core';
import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, firstValueFrom, throwError } from 'rxjs';
import { ApiService } from './api.service';
import { Moi } from './modeles';

@Injectable({ providedIn: 'root' })
export class Session {
  moi: Moi | null = null;
  private readonly messageErreur = signal('');
  get erreur() { return this.messageErreur(); }
  set erreur(message: string) { this.messageErreur.set(message); }
}

/** Affiche les erreurs de l'API. Le jeton CSRF est ajouté automatiquement par Angular. */
export const erreurs: HttpInterceptorFn = (requete, suivant) => {
  const session = inject(Session);
  const router = inject(Router);
  if (requete.method !== 'GET') session.erreur = '';
  return suivant(requete).pipe(catchError((e: HttpErrorResponse) => {
    if (requete.url === '/api/login') {
      session.erreur = e.status === 401 ? 'Email ou mot de passe incorrect.' : 'Connexion impossible.';
    } else if (e.status === 401) {
      session.moi = null;
      router.navigateByUrl('/connexion');
    } else {
      session.erreur = e.error?.detail ?? `Erreur ${e.status} : vérifiez que le backend est démarré.`;
    }
    return throwError(() => e);
  }));
};

export const reserveA = (...roles: string[]): CanActivateFn => async () => {
  const session = inject(Session);
  const router = inject(Router);
  const api = inject(ApiService);
  try { session.moi ??= await firstValueFrom(api.moi()); } catch { return router.parseUrl('/connexion'); }
  return roles.includes(session.moi.role) || router.parseUrl('/connexion');
};
