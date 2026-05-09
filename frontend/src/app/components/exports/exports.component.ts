import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../services/api.service';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-exports',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="container py-4">
      <h1 class="h3 mb-1">Export Data</h1>
      <p class="text-muted mb-4">Download your survey and observation data</p>

      <div class="row g-4">
        <!-- My Surveys -->
        <div class="col-md-6">
          <div class="card h-100">
            <div class="card-header">
              <h5 class="mb-0">📋 Export All My Surveys</h5>
            </div>

            <div class="card-body">
              <p class="text-muted">Download all surveys with observations.</p>

              <div class="d-flex gap-2 flex-wrap">
                <button
                  type="button"
                  class="btn btn-primary"
                  (click)="exportMySurveys('csv')"
                  [disabled]="exporting"
                >
                  <span
                    *ngIf="exporting && exportType==='surveys-csv'"
                    class="spinner-border spinner-border-sm me-2"
                  ></span>
                  CSV
                </button>

                <button
                  type="button"
                  class="btn btn-outline-primary"
                  (click)="exportMySurveys('json')"
                  [disabled]="exporting"
                >
                  <span
                    *ngIf="exporting && exportType==='surveys-json'"
                    class="spinner-border spinner-border-sm me-2"
                  ></span>
                  JSON
                </button>

                <button
                  type="button"
                  class="btn btn-outline-primary"
                  (click)="exportMySurveys('docx')"
                  [disabled]="exporting"
                >
                  <span
                    *ngIf="exporting && exportType==='surveys-docx'"
                    class="spinner-border spinner-border-sm me-2"
                  ></span>
                  DOCX
                </button>

                <button
                  type="button"
                  class="btn btn-outline-danger"
                  (click)="exportMySurveys('pdf')"
                  [disabled]="exporting"
                >
                  <span
                    *ngIf="exporting && exportType==='surveys-pdf'"
                    class="spinner-border spinner-border-sm me-2"
                  ></span>
                  PDF
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Observations -->
        <div class="col-md-6">
          <div class="card h-100">
            <div class="card-header">
              <h5 class="mb-0">👁️ Export All Observations</h5>
            </div>

            <div class="card-body">
              <p class="text-muted">Download observations across all surveys.</p>

              <div class="d-flex gap-2 flex-wrap">
                <button
                  type="button"
                  class="btn btn-primary"
                  (click)="exportObservations('csv')"
                  [disabled]="exporting"
                >
                  <span
                    *ngIf="exporting && exportType==='obs-csv'"
                    class="spinner-border spinner-border-sm me-2"
                  ></span>
                  CSV
                </button>

                <button
                  type="button"
                  class="btn btn-outline-primary"
                  (click)="exportObservations('json')"
                  [disabled]="exporting"
                >
                  <span
                    *ngIf="exporting && exportType==='obs-json'"
                    class="spinner-border spinner-border-sm me-2"
                  ></span>
                  JSON
                </button>

                <button
                  type="button"
                  class="btn btn-outline-primary"
                  (click)="exportObservations('docx')"
                  [disabled]="exporting"
                >
                  <span
                    *ngIf="exporting && exportType==='obs-docx'"
                    class="spinner-border spinner-border-sm me-2"
                  ></span>
                  DOCX
                </button>

                <button
                  type="button"
                  class="btn btn-outline-danger"
                  (click)="exportObservations('pdf')"
                  [disabled]="exporting"
                >
                  <span
                    *ngIf="exporting && exportType==='obs-pdf'"
                    class="spinner-border spinner-border-sm me-2"
                  ></span>
                  PDF
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div *ngIf="error" class="alert alert-danger mt-4">{{ error }}</div>
      <div *ngIf="success" class="alert alert-success mt-4">{{ success }}</div>
    </div>
  `
})
export class ExportsComponent {
  private api = inject(ApiService);
  private toast = inject(ToastService);

  exporting = false;
  exportType = '';
  error: string | null = null;
  success: string | null = null;

  exportMySurveys(format: 'csv' | 'json' | 'docx' | 'pdf'): void {
    this.start('surveys-' + format);
    this.api.exportMySurveys(format).subscribe({
      next: (blob) => {
        this.api.downloadBlob(
          blob,
          `my-surveys-${new Date().toISOString().split('T')[0]}.${format}`
        );
        this.done('Exported!');
      },
      error: (e) => this.fail(e)
    });
  }

  exportObservations(format: 'csv' | 'json' | 'docx' | 'pdf'): void {
    this.start('obs-' + format);
    this.api.exportObservations({ format }).subscribe({
      next: (blob) => {
        this.api.downloadBlob(
          blob,
          `my-observations-${new Date().toISOString().split('T')[0]}.${format}`
        );
        this.done('Exported!');
      },
      error: (e) => this.fail(e)
    });
  }

  private start(t: string) {
    this.exporting = true;
    this.exportType = t;
    this.error = this.success = null;
  }

  private done(m: string) {
    this.exporting = false;
    this.exportType = '';
    this.success = m;
    this.toast.success(m);
  }

  private fail(e: any) {
    this.exporting = false;
    this.exportType = '';
    this.error = e?.message || 'Export failed';
    this.toast.error(this.error!);
  }
}