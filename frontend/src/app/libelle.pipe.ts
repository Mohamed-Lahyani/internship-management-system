import { Pipe, PipeTransform } from '@angular/core';

/** Texte affiché pour chaque valeur des énumérations Java. */
const LIBELLES: Record<string, string> = {
  // Statuts
  PLANIFIE: 'Planifié',
  EN_COURS: 'En cours',
  TERMINE: 'Terminé',
  ANNULE: 'Annulé',
  REALISE: 'Réalisée',
  NON_DECLAREE: 'Non déclarée',
  EN_ATTENTE_VALIDATION: 'En attente de validation',
  VALIDEE: 'Validée',
  REFUSEE: 'Refusée',
  // Étapes
  CAHIER_DES_CHARGES: 'Cahier des charges',
  CONCEPTION: 'Conception',
  REALISATION: 'Réalisation',
  TESTS: 'Tests',
  RAPPORT: 'Rapport',
  // Livrables, réunions et observations
  CODE_SOURCE: 'Code source',
  PRESENTATION: 'Présentation',
  AUTRE: 'Autre',
  PRESENTIEL: 'Présentiel',
  EN_LIGNE: 'En ligne',
  OBSERVATION: 'Observation',
  RECOMMANDATION: 'Recommandation',
};

/** Une réunion est au féminin : « Planifiée », « Annulée ». */
const LIBELLES_REUNION: Record<string, string> = {
  PLANIFIE: 'Planifiée',
  ANNULE: 'Annulée',
};

/** Affiche un libellé lisible à la place du nom technique ; une valeur inconnue reste inchangée. */
@Pipe({ name: 'libelle', standalone: true })
export class LibellePipe implements PipeTransform {
  transform(code: string, reunion = false): string {
    return (reunion ? LIBELLES_REUNION[code] : undefined) ?? LIBELLES[code] ?? code;
  }
}
