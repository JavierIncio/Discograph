import { Routes } from '@angular/router';
import { ArtistsPage } from './features/artists/artists-page';
import { ArtistFormPage } from './features/artists/artist-form-page';
import { ArtistDetailPage } from './features/artists/artist-detail-page';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'artists' },
  { path: 'artists', component: ArtistsPage },
  { path: 'artists/new', component: ArtistFormPage },
  { path: 'artists/:id', component: ArtistDetailPage },
  { path: 'artists/:id/edit', component: ArtistFormPage },
  { path: '**', redirectTo: 'artists' },
];
