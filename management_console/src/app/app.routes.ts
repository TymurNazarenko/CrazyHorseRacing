import { Routes } from '@angular/router';
import { PlayerListComponent } from './players/player-list.component';
import { PlayerDetailComponent } from './players/player-detail.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'admin/players' },
  { path: 'admin/players', component: PlayerListComponent, title: 'Players' },
  { path: 'admin/players/:UUID', component: PlayerDetailComponent, title: 'Player details' },
  { path: '**', redirectTo: 'admin/players' },
];
