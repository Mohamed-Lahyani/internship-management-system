import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter, Routes, withInMemoryScrolling } from '@angular/router';
import { AppComponent } from './app/app.component';
import { AccueilComponent } from './app/accueil.component';
import { StatistiquesComponent } from './app/statistiques.component';
import { AdminStageComponent } from './app/admin-stage.component';
import { erreurs, reserveA } from './app/securite';
import { ConnexionComponent } from './app/connexion.component';
import { ComptesComponent } from './app/comptes.component';
import { EntreprisesComponent } from './app/entreprises.component';
import { AdminStagesComponent } from './app/admin-stages.component';
import { MesStagesComponent } from './app/mes-stages.component';
import { StageDetailComponent } from './app/stage-detail.component';

const admin = [reserveA('ADMIN')];
const espace = [reserveA('ENSEIGNANT', 'ETUDIANT')];
const routes: Routes = [
  { path: '', component: AccueilComponent },
  { path: 'connexion', component: ConnexionComponent },
  { path: 'admin/statistiques', component: StatistiquesComponent, canActivate: admin },
  { path: 'admin/etudiants', component: ComptesComponent, data: { type: 'etudiants' }, canActivate: admin },
  { path: 'admin/enseignants', component: ComptesComponent, data: { type: 'enseignants' }, canActivate: admin },
  { path: 'admin/entreprises', component: EntreprisesComponent, canActivate: admin },
  { path: 'admin/stages', component: AdminStagesComponent, canActivate: admin },
  { path: 'admin/stages/:id', component: AdminStageComponent, canActivate: admin },
  { path: 'mes-stages', component: MesStagesComponent, canActivate: espace },
  { path: 'mes-stages/:id', component: StageDetailComponent, canActivate: espace },
  { path: '**', redirectTo: '' },
];

bootstrapApplication(AppComponent, {
  providers: [provideRouter(routes, withInMemoryScrolling({ anchorScrolling: 'enabled' })), provideHttpClient(withInterceptors([erreurs]))],
}).catch(console.error);
