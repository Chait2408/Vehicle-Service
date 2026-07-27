import { Component } from '@angular/core';

@Component({
  selector: 'app-loading-spinner',
  standalone: true,
  template: `
    <div class="loading">
      > LOADING...
    </div>
  `
})
export class LoadingSpinnerComponent {}
