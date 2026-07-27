import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="toast-container">
      <div *ngFor="let toast of notifications$ | async" 
           class="toast" 
           [ngClass]="'toast-' + toast.type"
           (click)="removeToast(toast.id)">
        {{ toast.message }}
      </div>
    </div>
  `
})
export class ToastContainerComponent {
  private notificationService = inject(NotificationService);
  notifications$ = this.notificationService.messages$;

  removeToast(id: string) {
    this.notificationService.remove(id);
  }
}
