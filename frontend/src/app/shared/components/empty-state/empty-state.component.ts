import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-empty-state',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="empty-state">
      <div class="empty-icon">{{ icon }}</div>
      <div class="empty-message">{{ message }}</div>
    </div>
  `
})
export class EmptyStateComponent {
  @Input() message = 'No data available.';
  @Input() icon = '📭';
}
