import { Component } from '@angular/core';
import { NgFor } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  standalone: true,
  imports: [NgFor, RouterLink],
  styles: [`
    .intro { display: grid; grid-template-columns: repeat(auto-fit, minmax(320px, 1fr)); gap: 24px; align-items: center; padding: 16px 0 32px; }
    h1 { font-size: clamp(2.2rem, 5vw, 3.2rem); } h1 span { color: var(--vert); }
    svg { width: 100%; }
    .bande { background: #d6e6f4; } section { scroll-margin-top: 16px; }
  `],
  template: `
    <div class="intro">
      <div>
        <p class="sur">Plateforme de gestion des stages</p>
        <h1>Simplifiez le suivi de vos <span>stagiaires</span></h1>
        <p class="gris">De l'affectation au rapport final, suivez chaque étape du stage avec une solution simple et efficace.</p>
        <div class="actions">
          <a class="btn" routerLink="/connexion">Commencer maintenant</a>
          <a class="btn contour" routerLink="/" fragment="apropos">En savoir plus</a>
        </div>
      </div>
      <svg viewBox="0 0 420 300" role="img" aria-label="Ordinateur affichant les étapes d'un stage">
        <ellipse cx="220" cy="150" rx="190" ry="135" fill="#d3e4f3"/>
        <circle cx="305" cy="105" r="85" fill="#427aa1"/>
        <rect x="100" y="80" width="240" height="160" rx="12" fill="#0d3447"/>
        <rect x="110" y="90" width="220" height="140" rx="4" fill="#fff"/>
        <path d="M145 155H295" stroke="#06668c" stroke-width="4" stroke-dasharray="8 6"/>
        <g fill="#06668c"><circle cx="145" cy="155" r="17"/><circle cx="195" cy="155" r="17"/><circle cx="245" cy="155" r="17"/></g>
        <circle cx="295" cy="155" r="17" fill="#679436"/><path d="M287 155l6 6 11-12" stroke="#fff" stroke-width="4" fill="none"/>
        <path d="M80 240H360L342 258H98Z" fill="#54707f"/>
        <path d="M55 258V190" stroke="#679436" stroke-width="4"/>
        <g fill="#a5be00"><ellipse cx="40" cy="200" rx="18" ry="9" transform="rotate(35 40 200)"/><ellipse cx="72" cy="180" rx="18" ry="9" transform="rotate(-40 72 180)"/></g>
        <path d="M38 240H72L66 265H44Z" fill="#06668c"/>
      </svg>
    </div>
    <section class="carte bande grille">
      <div *ngFor="let a of atouts"><b>{{ a[0] }}</b><div class="gris">{{ a[1] }}</div></div>
    </section>
    <section id="apropos" class="carte">
      <h2>À propos</h2>
      <p>StageHub réunit l'administration, les enseignants encadrants et les étudiants autour du suivi des stages.</p>
    </section>
    <section id="fonctionnalites" class="grille">
      <div class="carte" *ngFor="let r of roles"><h2>{{ r[0] }}</h2><p class="gris">{{ r[1] }}</p></div>
    </section>`,
})
export class AccueilComponent {
  atouts = [['Processus optimisé', 'Gagnez du temps'], ['Suivi clair', 'Étape par étape'],
    ['Gestion sécurisée', 'Un accès par rôle'], ['Expérience fluide', 'Pour tous les utilisateurs']];
  roles = [['Administrateur', 'Gère les comptes, les entreprises, les affectations et les statistiques.'],
    ['Enseignant', 'Suit ses étudiants, planifie les réunions et valide les étapes.'],
    ['Étudiant', 'Déclare son avancement, dépose ses livrables et lit les observations.']];
}
