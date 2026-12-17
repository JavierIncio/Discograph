import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { LabelResponse } from './label.model';
import { LabelService } from './label.service';

@Component({
  selector: 'app-label-detail-page',
  imports: [RouterLink],
  templateUrl: './label-detail-page.html',
  styleUrl: './label-detail-page.css',
})
export class LabelDetailPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly labelService = inject(LabelService);

  protected readonly label = signal<LabelResponse | null>(null);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly deleting = signal(false);

  constructor() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isFinite(id)) {
      this.error.set('Identificador de sello no válido.');
      this.loading.set(false);
      return;
    }

    this.labelService.getById(id).subscribe({
      next: (label) => {
        this.label.set(label);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar el sello.');
        this.loading.set(false);
      },
    });
  }

  protected deleteLabel(): void {
    const label = this.label();
    if (!label) return;
    if (!window.confirm(`¿Eliminar "${label.name}"? Las ediciones asociadas quedarán sin sello.`))
      return;

    this.deleting.set(true);
    this.error.set(null);
    this.labelService.delete(label.id).subscribe({
      next: () => this.router.navigate(['/labels']),
      error: () => {
        this.error.set('No se pudo eliminar el sello.');
        this.deleting.set(false);
      },
    });
  }
}
