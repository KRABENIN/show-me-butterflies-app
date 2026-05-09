import { Injectable, signal, computed } from '@angular/core';

export interface Toast {
  id: number;
  type: 'success' | 'error' | 'info' | 'warning';
  message: string;
  title?: string;
  duration: number;
}

@Injectable({
  providedIn: 'root'
})
export class ToastService {
  private toastsSignal = signal<Toast[]>([]);
  private nextId = 1;

  // Public read-only signal
  toasts = computed(() => this.toastsSignal());

  success(message: string, title?: string, duration = 4000): void {
    this.show({ type: 'success', message, title, duration });
  }

  error(message: string, title?: string, duration = 6000): void {
    this.show({ type: 'error', message, title, duration });
  }

  info(message: string, title?: string, duration = 4000): void {
    this.show({ type: 'info', message, title, duration });
  }

  warning(message: string, title?: string, duration = 5000): void {
    this.show({ type: 'warning', message, title, duration });
  }

  dismiss(id: number): void {
    this.toastsSignal.update(toasts => toasts.filter(t => t.id !== id));
  }

  dismissAll(): void {
    this.toastsSignal.set([]);
  }

  private show(config: Omit<Toast, 'id'>): void {
    const toast: Toast = {
      id: this.nextId++,
      ...config
    };

    this.toastsSignal.update(toasts => [...toasts, toast]);

    if (config.duration > 0) {
      setTimeout(() => this.dismiss(toast.id), config.duration);
    }
  }
}
