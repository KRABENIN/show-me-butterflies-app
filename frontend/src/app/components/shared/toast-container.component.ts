import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ToastService, Toast } from '../../services/toast.service';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="toast-container position-fixed top-0 end-0 p-3" style="z-index: 1100;">
      @for (toast of toastService.toasts(); track toast.id) {
        <div
          class="toast show"
          role="alert"
          aria-live="assertive"
          aria-atomic="true"
          [class.bg-success]="toast.type === 'success'"
          [class.bg-danger]="toast.type === 'error'"
          [class.bg-info]="toast.type === 'info'"
          [class.bg-warning]="toast.type === 'warning'"
          [class.text-white]="toast.type !== 'warning'">
          <div class="toast-header" [class.text-bg-dark]="toast.type !== 'warning'">
            <span class="me-2">{{ getIcon(toast.type) }}</span>
            <strong class="me-auto">{{ toast.title || getDefaultTitle(toast.type) }}</strong>
            <button
              type="button"
              class="btn-close"
              [class.btn-close-white]="toast.type !== 'warning'"
              aria-label="Close"
              (click)="toastService.dismiss(toast.id)">
            </button>
          </div>
          <div class="toast-body">
            {{ toast.message }}
          </div>
        </div>
      }
    </div>
  `,
  styles: [`
    .toast {
      min-width: 300px;
      margin-bottom: 0.5rem;
      animation: slideIn 0.3s ease-out;
    }

    @keyframes slideIn {
      from {
        transform: translateX(100%);
        opacity: 0;
      }
      to {
        transform: translateX(0);
        opacity: 1;
      }
    }

    .toast-header {
      background-color: rgba(0, 0, 0, 0.1);
      border-bottom: 1px solid rgba(0, 0, 0, 0.1);
    }
  `]
})
export class ToastContainerComponent {
  toastService = inject(ToastService);

  getIcon(type: Toast['type']): string {
    const icons: Record<Toast['type'], string> = {
      success: '✓',
      error: '✕',
      info: 'ℹ',
      warning: '⚠'
    };
    return icons[type];
  }

  getDefaultTitle(type: Toast['type']): string {
    const titles: Record<Toast['type'], string> = {
      success: 'Success',
      error: 'Error',
      info: 'Info',
      warning: 'Warning'
    };
    return titles[type];
  }
}
