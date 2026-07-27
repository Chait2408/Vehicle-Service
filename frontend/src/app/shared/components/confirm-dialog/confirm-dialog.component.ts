import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="modal-overlay" *ngIf="isOpen">
      <div class="modal">
        <div class="modal-header">
          {{ title }}
        </div>
        <div class="modal-body">
          <p>{{ message }}</p>
        </div>
        <div class="modal-footer">
          <button class="btn btn-ghost" (click)="onCancel()">Cancel</button>
          <button class="btn btn-danger" (click)="onConfirm()">Confirm</button>
        </div>
      </div>
    </div>
  `
})
export class ConfirmDialogComponent {
  @Input() isOpen = false;
  @Input() title = 'Confirm Action';
  @Input() message = 'Are you sure you want to proceed?';
  @Output() confirmed = new EventEmitter<boolean>();

  onConfirm() {
    this.isOpen = false;
    this.confirmed.emit(true);
  }

  onCancel() {
    this.isOpen = false;
    this.confirmed.emit(false);
  }
}
