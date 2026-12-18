import { Component, inject, signal } from '@angular/core';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { ArtistService } from '../artists/artist.service';
import { ArtistSummary } from '../artists/artist.model';
import { GenreService } from '../genres/genre.service';
import { GenreResponse } from '../genres/genre.model';
import { AlbumRequest, ArtistRole, ReleaseType, TrackResponse } from './album.model';
import { AlbumService } from './album.service';
import { apiErrorMessage } from '../../shared/api-error';

@Component({
  selector: 'app-album-form-page',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './album-form-page.html',
  styleUrl: './album-form-page.css',
})
export class AlbumFormPage {
  private readonly fb = inject(FormBuilder);
  private readonly albumService = inject(AlbumService);
  private readonly artistService = inject(ArtistService);
  private readonly genreService = inject(GenreService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly albumId = signal<number | null>(this.readId());
  protected readonly artists = signal<ArtistSummary[]>([]);
  protected readonly genres = signal<GenreResponse[]>([]);
  protected readonly originalTracks = signal<TrackResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly submitError = signal<string | null>(null);
  protected readonly releaseTypes: ReleaseType[] = [
    'ALBUM',
    'EP',
    'SINGLE',
    'COMPILATION',
    'LIVE',
    'SOUNDTRACK',
    'OTHER',
  ];
  protected readonly artistRoles: ArtistRole[] = [
    'PRIMARY',
    'FEATURED',
    'COMPOSER',
    'CONDUCTOR',
    'ORCHESTRA',
    'REMIXER',
    'OTHER',
  ];
  protected readonly selectedGenreIds = signal<Set<number>>(new Set());

  protected readonly form = this.fb.group({
    title: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(500)]),
    releaseType: this.fb.nonNullable.control<ReleaseType>('ALBUM'),
    originalReleaseDate: this.fb.control<string | null>(null),
    description: this.fb.control<string | null>(null),
    coverImageUrl: this.fb.control<string | null>(null),
    artists: this.fb.array([this.createArtistGroup(null, 'PRIMARY')]),
    tracks: this.fb.array([this.createTrackGroup(1)]),
  });

  constructor() {
    const id = this.albumId();
    forkJoin({
      artists: this.artistService.list({ size: 100, sort: 'name,asc' }),
      genres: this.genreService.list({ size: 100, sort: 'name,asc' }),
      album: id === null ? of(null) : this.albumService.getById(id),
    }).subscribe({
      next: ({ artists, genres, album }) => {
        this.artists.set(artists.content);
        this.genres.set(genres.content);

        if (album) {
          this.form.patchValue({
            title: album.title,
            releaseType: album.releaseType,
            originalReleaseDate: album.originalReleaseDate,
            description: album.description,
            coverImageUrl: album.coverImageUrl,
          });
          this.selectedGenreIds.set(new Set(album.genres.map((g) => g.id)));

          this.artistsArray.clear();
          for (const artist of album.artists) {
            this.artistsArray.push(this.createArtistGroup(artist.artistId, artist.role));
          }
          if (this.artistsArray.length === 0) {
            this.artistsArray.push(this.createArtistGroup(null, 'PRIMARY'));
          }

          this.originalTracks.set(album.tracks);
          this.tracks.clear();
          for (const track of album.tracks) {
            this.tracks.push(
              this.fb.group({
                title: this.fb.nonNullable.control(track.title, [
                  Validators.required,
                  Validators.maxLength(500),
                ]),
                trackNumber: this.fb.nonNullable.control(track.trackNumber, [
                  Validators.required,
                  Validators.min(1),
                ]),
                discNumber: this.fb.nonNullable.control(track.discNumber, [
                  Validators.required,
                  Validators.min(1),
                ]),
                durationSeconds: this.fb.control<number | null>(track.durationSeconds, [
                  Validators.min(1),
                ]),
              }),
            );
          }
          if (this.tracks.length === 0) {
            this.tracks.push(this.createTrackGroup(1));
          }
        }

        this.loading.set(false);
      },
      error: () => {
        this.submitError.set('No se pudo cargar el formulario.');
        this.loading.set(false);
      },
    });
  }

  protected get tracks(): FormArray {
    return this.form.controls.tracks;
  }

  protected get artistsArray(): FormArray {
    return this.form.controls.artists;
  }

  protected isEdit(): boolean {
    return this.albumId() !== null;
  }

  protected addArtist(): void {
    this.artistsArray.push(this.createArtistGroup(null, 'PRIMARY'));
  }

  protected removeArtist(index: number): void {
    if (this.artistsArray.length === 1) return;
    this.artistsArray.removeAt(index);
  }

  protected addTrack(): void {
    this.tracks.push(this.createTrackGroup(this.tracks.length + 1));
  }

  protected removeTrack(index: number): void {
    if (this.tracks.length === 1) return;
    this.tracks.removeAt(index);
  }

  protected toggleGenre(id: number, checked: boolean): void {
    const next = new Set(this.selectedGenreIds());
    if (checked) next.add(id);
    else next.delete(id);
    this.selectedGenreIds.set(next);
  }

  protected isGenreSelected(id: number): boolean {
    return this.selectedGenreIds().has(id);
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const artists = this.artistsArray.controls.map((control, index) => {
      const artist = control.getRawValue() as { artistId: number | null; role: ArtistRole };
      return {
        artistId: Number(artist.artistId),
        role: artist.role,
        displayOrder: index,
      };
    });

    const seen = new Set<string>();
    for (const artist of artists) {
      if (!Number.isFinite(artist.artistId)) {
        this.submitError.set('Selecciona un artista válido en cada fila.');
        return;
      }
      const key = `${artist.artistId}:${artist.role}`;
      if (!seen.add(key)) {
        this.submitError.set('No repitas el mismo artista con el mismo rol.');
        return;
      }
    }

    const request: AlbumRequest = {
      title: value.title.trim(),
      releaseType: value.releaseType,
      originalReleaseDate: this.emptyToNull(value.originalReleaseDate),
      description: this.emptyToNull(value.description),
      coverImageUrl: this.emptyToNull(value.coverImageUrl),
      artists,
      genreIds: Array.from(this.selectedGenreIds()),
      tracks: this.tracks.controls.map((control, index) => {
        const track = control.getRawValue() as {
          title: string;
          trackNumber: number;
          discNumber: number;
          durationSeconds: number | null;
        };
        const original = this.originalTracks()[index];
        return {
          id: original?.id ?? null,
          title: track.title.trim(),
          trackNumber: Number(track.trackNumber),
          discNumber: Number(track.discNumber),
          durationSeconds: this.normalizeDuration(track.durationSeconds),
          isrc: original?.isrc ?? null,
          artists: (original?.artists ?? []).map((a) => ({
            artistId: a.artistId,
            role: a.role,
            displayOrder: a.displayOrder,
          })),
        };
      }),
    };

    const id = this.albumId();
    const request$ =
      id === null ? this.albumService.create(request) : this.albumService.update(id, request);

    this.saving.set(true);
    this.submitError.set(null);
    request$.subscribe({
      next: (saved) => this.router.navigate(['/albums', saved.id]),
      error: (err) => {
        this.submitError.set(
          apiErrorMessage(
            err,
            'No se pudo guardar el álbum. Revisa los datos e inténtalo de nuevo.',
          ),
        );
        this.saving.set(false);
      },
    });
  }

  private readId(): number | null {
    const raw = this.route.snapshot.paramMap.get('id');
    if (raw === null) return null;
    const id = Number(raw);
    return Number.isFinite(id) ? id : null;
  }

  private createArtistGroup(artistId: number | null, role: ArtistRole) {
    return this.fb.group({
      artistId: this.fb.control<number | null>(artistId, [Validators.required]),
      role: this.fb.nonNullable.control<ArtistRole>(role, [Validators.required]),
    });
  }

  private createTrackGroup(trackNumber: number) {
    return this.fb.group({
      title: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(500)]),
      trackNumber: this.fb.nonNullable.control(trackNumber, [
        Validators.required,
        Validators.min(1),
      ]),
      discNumber: this.fb.nonNullable.control(1, [Validators.required, Validators.min(1)]),
      durationSeconds: this.fb.control<number | null>(null, [Validators.min(1)]),
    });
  }

  private normalizeDuration(value: number | null): number | null {
    if (value === null || value === undefined || (value as unknown) === '') return null;
    const n = Number(value);
    return Number.isFinite(n) ? n : null;
  }

  private emptyToNull(value: string | null): string | null {
    if (value === null) return null;
    const trimmed = value.trim();
    return trimmed === '' ? null : trimmed;
  }
}
