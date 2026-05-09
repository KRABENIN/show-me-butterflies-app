import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Subscription } from 'rxjs';
import { SyncService, ToastMessage } from '../../services/sync.service';

interface Toast {
  id: number;
  message: string;
  type: 'success' | 'error' | 'info';
}

@Component({
  selector: 'app-sync-status',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './sync-status.component.html',
  styleUrls: ['./sync-status.component.scss']
})
export class SyncStatusComponent implements OnInit, OnDestroy {
  toasts: Toast[] = [];
  private toastCounter = 0;
  private toastSubscription?: Subscription;

  constructor(public syncService: SyncService) {}

  ngOnInit() {
    // Subscribe to toast notifications
    this.toastSubscription = this.syncService.toast$.subscribe(
      (toast: ToastMessage) => {
        this.showToast(toast.message, toast.type);
      }
    );
  }

  ngOnDestroy() {
    this.toastSubscription?.unsubscribe();
  }

  showToast(message: string, type: 'success' | 'error' | 'info') {
    const toast: Toast = {
      id: ++this.toastCounter,
      message,
      type
    };
    this.toasts.push(toast);

    // Auto-dismiss after 4 seconds
    setTimeout(() => {
      this.dismissToast(toast.id);
    }, 4000);
  }

  dismissToast(id: number) {
    this.toasts = this.toasts.filter(t => t.id !== id);
  }

  triggerSync() {
    this.syncService.forceSync();
  }
}
