import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AlbumSummary } from '../albums/album.model';
import { AlbumService } from '../albums/album.service';
import { CollectionAlbum, CollectionResponse } from './collection.model';
import { CollectionService } from './collection.service';
import { apiErrorMessage } from '../../shared/api-error';

@Component({
  selector: 'app-collection-detail-page',
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './collection-detail-page.html',
  styleUrl: './collection-detail-page.css',
})
export class CollectionDetailPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly collectionService = inject(CollectionService);
  private readonly albumService = inject(AlbumService);
  private readonly fb = inject(FormBuilder);

  protected readonly collection = signal<CollectionResponse | null>(null);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly deleting = signal(false);

  protected readonly availableAlbums = signal<AlbumSummary[]>([]);
  protected readonly albumActionError = signal<string | null>(null);
  protected readonly albumActionSaving = signal(false);

  protected readonly addAlbumForm = this.fb.group({
    albumId: this.fb.control<number | null>(null, [Validators.required]),
    notes: this.fb.control<string | null>(null),
  });

  constructor() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isFinite(id)) {
      this.error.set('Identificador de colección no válido.');
      this.loading.set(false);
      return;
    }
    this.load(id);
    this.loadAvailableAlbums();
  }

  protected deleteCollection(): void {
    const collection = this.collection();
    if (!collection) return;
    if (!window.confirm(`¿Eliminar "${collection.name}"?`)) return;

    this.deleting.set(true);
    this.error.set(null);
    this.collectionService.delete(collection.id).subscribe({
      next: () => this.router.navigate(['/collections']),
      error: () => {
        this.error.set('No se pudo eliminar la colección.');
        this.deleting.set(false);
      },
    });
  }

  protected addAlbum(): void {
    const collection = this.collection();
    if (!collection || this.addAlbumForm.invalid) {
      this.addAlbumForm.markAllAsTouched();
      return;
    }

    const value = this.addAlbumForm.getRawValue();
    const albumId = Number(value.albumId);
    if (!Number.isFinite(albumId)) return;

    this.albumActionSaving.set(true);
    this.albumActionError.set(null);
    this.collectionService
      .addAlbum(collection.id, { albumId, notes: this.emptyToNull(value.notes) })
      .subscribe({
        next: () => {
          this.addAlbumForm.reset({ albumId: null, notes: null });
          this.albumActionSaving.set(false);
          this.load(collection.id);
        },
        error: (err) => {
          this.albumActionError.set(apiErrorMessage(err, 'No se pudo añadir el álbum.'));
          this.albumActionSaving.set(false);
        },
      });
  }

  protected removeAlbum(album: CollectionAlbum): void {
    const collection = this.collection();
    if (!collection) return;
    if (!window.confirm(`¿Quitar "${album.title}" de la colección?`)) return;

    this.albumActionError.set(null);
    this.collectionService.removeAlbum(collection.id, album.albumId).subscribe({
      next: () => this.load(collection.id),
      error: (err) =>
        this.albumActionError.set(apiErrorMessage(err, 'No se pudo quitar el álbum.')),
    });
  }

  protected moveAlbum(album: CollectionAlbum, direction: -1 | 1): void {
    const collection = this.collection();
    if (!collection) return;

    const albums = [...collection.albums];
    const index = albums.findIndex((item) => item.albumId === album.albumId);
    const target = index + direction;
    if (index < 0 || target < 0 || target >= albums.length) return;

    [albums[index], albums[target]] = [albums[target], albums[index]];
    const albumIds = albums.map((item) => item.albumId);

    this.albumActionError.set(null);
    this.collectionService.reorderAlbums(collection.id, { albumIds }).subscribe({
      next: () => this.load(collection.id),
      error: (err) =>
        this.albumActionError.set(apiErrorMessage(err, 'No se pudo reordenar la colección.')),
    });
  }

  protected albumsNotInCollection(): AlbumSummary[] {
    const current = new Set((this.collection()?.albums ?? []).map((album) => album.albumId));
    return this.availableAlbums().filter((album) => !current.has(album.id));
  }

  private load(id: number): void {
    this.loading.set(true);
    this.error.set(null);
    this.collectionService.getById(id).subscribe({
      next: (collection) => {
        this.collection.set(collection);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar la colección.');
        this.loading.set(false);
      },
    });
  }

  private loadAvailableAlbums(): void {
    this.albumService.list({ size: 100, sort: 'title,asc' }).subscribe({
      next: (response) => this.availableAlbums.set(response.content),
      error: () => this.availableAlbums.set([]),
    });
  }

  private emptyToNull(value: string | null): string | null {
    if (value === null) return null;
    const trimmed = value.trim();
    return trimmed === '' ? null : trimmed;
  }
}
