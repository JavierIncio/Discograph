import { Routes } from '@angular/router';
import { ArtistsPage } from './features/artists/artists-page';
import { ArtistFormPage } from './features/artists/artist-form-page';
import { ArtistDetailPage } from './features/artists/artist-detail-page';
import { AlbumsPage } from './features/albums/albums-page';
import { AlbumFormPage } from './features/albums/album-form-page';
import { AlbumDetailPage } from './features/albums/album-detail-page';
import { LabelsPage } from './features/labels/labels-page';
import { LabelFormPage } from './features/labels/label-form-page';
import { LabelDetailPage } from './features/labels/label-detail-page';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'artists' },
  { path: 'artists', component: ArtistsPage },
  { path: 'artists/new', component: ArtistFormPage },
  { path: 'artists/:id', component: ArtistDetailPage },
  { path: 'artists/:id/edit', component: ArtistFormPage },
  { path: 'albums', component: AlbumsPage },
  { path: 'albums/new', component: AlbumFormPage },
  { path: 'albums/:id', component: AlbumDetailPage },
  { path: 'albums/:id/edit', component: AlbumFormPage },
  { path: 'labels', component: LabelsPage },
  { path: 'labels/new', component: LabelFormPage },
  { path: 'labels/:id', component: LabelDetailPage },
  { path: 'labels/:id/edit', component: LabelFormPage },
  { path: '**', redirectTo: 'artists' },
];
