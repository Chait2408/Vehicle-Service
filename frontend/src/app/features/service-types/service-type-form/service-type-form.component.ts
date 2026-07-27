import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { ServiceTypeService } from '../../../core/services/service-type.service';
import { NotificationService } from '../../../core/services/notification.service';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  selector: 'app-service-type-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule, PageHeaderComponent, LoadingSpinnerComponent],
  templateUrl: './service-type-form.component.html',
  styleUrls: ['./service-type-form.component.css']
})
export class ServiceTypeFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private serviceTypeService = inject(ServiceTypeService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private notificationService = inject(NotificationService);
  private cdr = inject(ChangeDetectorRef);

  form: FormGroup;
  isEditMode = false;
  serviceTypeId: number | null = null;
  isLoading = false;
  isSubmitting = false;

  constructor() {
    this.form = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(100)]],
      description: ['', [Validators.maxLength(500)]],
      basePrice: [0, [Validators.required, Validators.min(0)]],
      estimatedHours: [0, [Validators.required, Validators.min(0)]]
    });
  }

  ngOnInit() {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) {
        this.isEditMode = true;
        this.serviceTypeId = +id;
        this.loadServiceType();
      }
    });
  }

  loadServiceType() {
    if (!this.serviceTypeId) return;
    this.isLoading = true;
    this.serviceTypeService.getById(this.serviceTypeId).subscribe({
      next: (data) => {
        this.form.patchValue(data);
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.router.navigate(['/service-types']);
        this.cdr.detectChanges();
      }
    });
  }

  onSubmit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;
    const req = this.form.value;

    if (this.isEditMode && this.serviceTypeId) {
      this.serviceTypeService.update(this.serviceTypeId, req).subscribe({
        next: () => {
          this.notificationService.success('Service updated successfully');
          this.router.navigate(['/service-types']);
        },
        error: () => this.isSubmitting = false
      });
    } else {
      this.serviceTypeService.create(req).subscribe({
        next: () => {
          this.notificationService.success('Service created successfully');
          this.router.navigate(['/service-types']);
        },
        error: () => this.isSubmitting = false
      });
    }
  }

  isInvalid(controlName: string): boolean {
    const control = this.form.get(controlName);
    return !!(control && control.invalid && (control.dirty || control.touched));
  }
}

