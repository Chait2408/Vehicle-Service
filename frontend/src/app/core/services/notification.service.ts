import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

export interface Notification {
  id: string;
  type: 'success' | 'error' | 'info' | 'warning';
  message: string;
}

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private messagesSubject = new BehaviorSubject<Notification[]>([]);
  messages$: Observable<Notification[]> = this.messagesSubject.asObservable();

  success(message: string): void {
    this.addNotification({ id: this.generateId(), type: 'success', message });
  }

  error(message: string): void {
    this.addNotification({ id: this.generateId(), type: 'error', message });
  }

  info(message: string): void {
    this.addNotification({ id: this.generateId(), type: 'info', message });
  }

  warning(message: string): void {
    this.addNotification({ id: this.generateId(), type: 'warning', message });
  }

  remove(id: string): void {
    const current = this.messagesSubject.value;
    this.messagesSubject.next(current.filter(n => n.id !== id));
  }

  private addNotification(notification: Notification): void {
    const current = this.messagesSubject.value;
    this.messagesSubject.next([...current, notification]);
    setTimeout(() => {
      this.remove(notification.id);
    }, 5000);
  }

  private generateId(): string {
    return Math.random().toString(36).substring(2, 9);
  }
}
