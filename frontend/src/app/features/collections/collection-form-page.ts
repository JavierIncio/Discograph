import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CollectionRequest } from './collection.model';
import { CollectionService } from './collection.service';
import { apiErrorMessage } from '../../shared/api-error';

@Component({
  selector: 'app-collection-form-page',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './collection-form-page.html',
  styleUrl: './collection-form-page.css',
})
export class CollectionFormPage {
  private readonly fb = inject(FormBuilder);
  private readonly collectionService = inject(CollectionService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly collectionId = signal<number | null>(this.readId());
  protected readonly loading = signal(this.collectionId() !== null);
  protected readonly saving = signal(false);
  protected readonly submitError = signal<string | null>(null);

  protected readonly form = this.fb.group({
    name: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(255)]),
    description: this.fb.control<string | null>(null),
    coverImageUrl: this.fb.control<string | null>(null),
  });

  constructor() {
    const id = this.collectionId();
    if (id !== null) {
      this.collectionService.getById(id).subscribe({
        next: (collection) => {
          this.form.patchValue({
            name: collection.name,
            description: collection.description,
            coverImageUrl: collection.coverImageUrl,
          });
          this.loading.set(false);
        },
        error: () => {
          this.submitError.set('No se pudo cargar la colección.');
          this.loading.set(false);
        },
      });
    }
  }

  protected isEdit(): boolean {
    return this.collectionId() !== null;
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const request: CollectionRequest = {
      name: value.name.trim(),
      description: this.emptyToNull(value.description),
      coverImageUrl: this.emptyToNull(value.coverImageUrl),
    };

    this.saving.set(true);
    this.submitError.set(null);

    const id = this.collectionId();
    const request$ =
      id === null
        ? this.collectionService.create(request)
        : this.collectionService.update(id, request);

    request$.subscribe({
      next: (saved) => this.router.navigate(['/collections', saved.id]),
      error: (err) => {
        this.submitError.set(
          apiErrorMessage(
            err,
            'No se pudo guardar la colección. Revisa los datos e inténtalo de nuevo.',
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

  private emptyToNull(value: string | null): string | null {
    if (value === null) return null;
    const trimmed = value.trim();
    return trimmed === '' ? null : trimmed;
  }
}
