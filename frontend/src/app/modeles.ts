// Mêmes champs que les DTO Java
export interface Moi { id: string; nomComplet: string; role: 'ADMIN' | 'ENSEIGNANT' | 'ETUDIANT'; }
export interface Utilisateur { id: string; matricule: string; nom: string; prenom: string; email: string; actif: boolean; detail: string; }
export interface Entreprise { id: string; raisonSociale: string; ville: string; secteurActivite: string; adresse: string; email: string; telephone: string; actif: boolean; }
export interface Stage { id: string; sujet: string; description: string; dateDebut: string; dateFin: string; statut: string; motifAnnulation?: string; etudiant: string; entreprise: string; encadrant?: string; }
export interface Progression { id: string; etape: string; description: string; pourcentage: number; statut: string; commentaire?: string; }
export interface Livrable { id: string; progressionId: string; nom: string; type: string; url: string; }
export interface Suivi { id: string; dateHeure: string; mode: string; ordreDuJour: string; compteRendu?: string; statut: string; }
export interface Observation { id: string; type: string; contenu: string; dateCreation: string; }
export interface StageDetail { stage: Stage; progressions: Progression[]; livrables: Livrable[]; suivis: Suivi[]; observations: Observation[]; }
export interface Statistiques { stagesParStatut: Record<string, number>; stagesParEntreprise: { libelle: string; nombre: number }[]; stagesParEncadrant: { libelle: string; nombre: number }[]; tauxEtapesValidees: number; }
