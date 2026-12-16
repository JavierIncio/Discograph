import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { LabelResponse } from '../labels/label.model';
import { LabelService } from '../labels/label.service';
import { AlbumDetail, ReleaseFormat, ReleaseRequest, ReleaseResponse } from './album.model';
import { AlbumService } from './album.service';

@Component({
  selector: 'app-album-detail-page',
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './album-detail-page.html',
  styleUrl: './album-detail-page.css',
})
export class AlbumDetailPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  private readonly albumService = inject(AlbumService);
  private readonly labelService = inject(LabelService);

  protected readonly releaseFormats: ReleaseFormat[] = [
    'VINYL',
    'CD',
    'CASSETTE',
    'DIGITAL',
    'OTHER',
  ];

  protected readonly album = signal<AlbumDetail | null>(null);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly deleting = signal(false);

  protected readonly releases = signal<ReleaseResponse[]>([]);
  protected readonly releasesLoading = signal(false);
  protected readonly releasesError = signal<string | null>(null);
  protected readonly labels = signal<LabelResponse[]>([]);
  protected readonly savingRelease = signal(false);
  protected readonly editingReleaseId = signal<number | null>(null);

  protected readonly releaseForm = this.fb.nonNullable.group({
    releaseDate: [''],
    countryCode: ['', [Validators.pattern(/^[A-Za-z]{2}$/)]],
    format: ['VINYL' as ReleaseFormat, [Validators.required]],
    editionDescription: [''],
    catalogNumber: [''],
    barcode: [''],
    labelId: [''],
    mediaCount: [1, [Validators.required, Validators.min(1)]],
    notes: [''],
    externalReleaseId: [''],
  });

  constructor() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isFinite(id)) {
      this.error.set('Identificador de álbum no válido.');
      this.loading.set(false);
      return;
    }

    this.albumService.getById(id).subscribe({
      next: (album) => {
        this.album.set(album);
        this.loading.set(false);
        this.loadReleases(album.id);
        this.loadLabels();
      },
      error: () => {
        this.error.set('No se pudo cargar el álbum.');
        this.loading.set(false);
      },
    });
  }

  protected deleteAlbum(): void {
    const album = this.album();
    if (!album) return;
    if (!window.confirm(`¿Eliminar "${album.title}"? Esta acción no se puede deshacer.`)) return;

    this.deleting.set(true);
    this.error.set(null);
    this.albumService.delete(album.id).subscribe({
      next: () => this.router.navigate(['/albums']),
      error: () => {
        this.error.set('No se pudo eliminar el álbum.');
        this.deleting.set(false);
      },
    });
  }

  protected artistNames(): string {
    const album = this.album();
    if (!album || album.artists.length === 0) return '—';
    return album.artists.map((a) => a.name).join(', ');
  }

  protected genreNames(): string {
    const album = this.album();
    if (!album || album.genres.length === 0) return '—';
    return album.genres.map((g) => g.name).join(', ');
  }

  protected formatDuration(seconds: number | null): string {
    if (seconds === null || seconds === undefined) return '—';
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins}:${secs.toString().padStart(2, '0')}`;
  }

  protected startEditRelease(release: ReleaseResponse): void {
    this.editingReleaseId.set(release.id);
    this.releasesError.set(null);
    this.releaseForm.patchValue({
      releaseDate: release.releaseDate ?? '',
      countryCode: release.countryCode ?? '',
      format: release.format,
      editionDescription: release.editionDescription ?? '',
      catalogNumber: release.catalogNumber ?? '',
      barcode: release.barcode ?? '',
      labelId: release.labelId !== null ? String(release.labelId) : '',
      mediaCount: release.mediaCount,
      notes: release.notes ?? '',
      externalReleaseId: release.externalReleaseId ?? '',
    });
  }

  protected cancelReleaseEdit(): void {
    this.editingReleaseId.set(null);
    this.releaseForm.reset({
      releaseDate: '',
      countryCode: '',
      format: 'VINYL',
      editionDescription: '',
      catalogNumber: '',
      barcode: '',
      labelId: '',
      mediaCount: 1,
      notes: '',
      externalReleaseId: '',
    });
  }

  protected saveRelease(): void {
    const album = this.album();
    if (!album) return;
    if (this.releaseForm.invalid) {
      this.releaseForm.markAllAsTouched();
      return;
    }

    this.savingRelease.set(true);
    this.releasesError.set(null);
    const request = this.buildReleaseRequest();
    const editingId = this.editingReleaseId();
    const operation =
      editingId === null
        ? this.albumService.createRelease(album.id, request)
        : this.albumService.updateRelease(editingId, request);

    operation.subscribe({
      next: () => {
        this.savingRelease.set(false);
        this.cancelReleaseEdit();
        this.loadReleases(album.id);
      },
      error: () => {
        this.releasesError.set(
          editingId === null ? 'No se pudo crear la edición.' : 'No se pudo actualizar la edición.',
        );
        this.savingRelease.set(false);
      },
    });
  }

  protected deleteRelease(release: ReleaseResponse): void {
    const album = this.album();
    if (!album) return;
    const label = release.editionDescription || release.format;
    if (!window.confirm(`¿Eliminar la edición "${label}"?`)) return;

    this.releasesError.set(null);
    this.albumService.deleteRelease(release.id).subscribe({
      next: () => {
        if (this.editingReleaseId() === release.id) this.cancelReleaseEdit();
        this.loadReleases(album.id);
      },
      error: () => this.releasesError.set('No se pudo eliminar la edición.'),
    });
  }

  private loadReleases(albumId: number): void {
    this.releasesLoading.set(true);
    this.albumService.listReleases(albumId).subscribe({
      next: (releases) => {
        this.releases.set(releases);
        this.releasesLoading.set(false);
      },
      error: () => {
        this.releasesError.set('No se pudieron cargar las ediciones.');
        this.releasesLoading.set(false);
      },
    });
  }

  private loadLabels(): void {
    this.labelService.list({ page: 0, size: 100, sort: 'name,asc' }).subscribe({
      next: (response) => this.labels.set(response.content),
      error: () => this.labels.set([]),
    });
  }

  private buildReleaseRequest(): ReleaseRequest {
    const value = this.releaseForm.getRawValue();
    return {
      releaseDate: value.releaseDate || null,
      countryCode: value.countryCode.trim() || null,
      format: value.format,
      editionDescription: value.editionDescription.trim() || null,
      catalogNumber: value.catalogNumber.trim() || null,
      barcode: value.barcode.trim() || null,
      labelId: value.labelId ? Number(value.labelId) : null,
      mediaCount: Number(value.mediaCount),
      notes: value.notes.trim() || null,
      externalReleaseId: value.externalReleaseId.trim() || null,
    };
  }
}
