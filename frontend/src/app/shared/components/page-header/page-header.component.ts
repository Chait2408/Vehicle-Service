import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-page-header',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="page-header">
      <h1 class="page-title">{{ title }}</h1>
      <a *ngIf="buttonText && buttonLink" [routerLink]="buttonLink" class="btn btn-primary">
        {{ buttonText }}
      </a>
    </div>
  `
})
export class PageHeaderComponent {
  @Input() title = '';
  @Input() buttonText?: string;
  @Input() buttonLink?: string;
}
