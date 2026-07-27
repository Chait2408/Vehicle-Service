import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { VehicleService } from '../../../core/services/vehicle.service';
import { CustomerService } from '../../../core/services/customer.service';
import { Customer } from '../../../core/models/customer.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  selector: 'app-vehicle-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule, PageHeaderComponent, LoadingSpinnerComponent],
  templateUrl: './vehicle-form.component.html',
  styleUrls: ['./vehicle-form.component.css']
})
export class VehicleFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private vehicleService = inject(VehicleService);
  private customerService = inject(CustomerService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private notificationService = inject(NotificationService);
  private cdr = inject(ChangeDetectorRef);

  form: FormGroup;
  isEditMode = false;
  vehicleId: number | null = null;
  isLoading = false;
  isSubmitting = false;
  customers: Customer[] = [];

  constructor() {
    this.form = this.fb.group({
      customerId: ['', Validators.required],
      make: ['', [Validators.required, Validators.maxLength(50)]],
      model: ['', [Validators.required, Validators.maxLength(50)]],
      year: ['', [Validators.required, Validators.min(1900), Validators.max(new Date().getFullYear() + 1)]],
      licencePlate: ['', [Validators.required, Validators.maxLength(20)]],
      color: ['', [Validators.maxLength(30)]]
    });
  }

  ngOnInit() {
    this.loadCustomers();

    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) {
        this.isEditMode = true;
        this.vehicleId = +id;
        this.loadVehicle();
      } else {
        this.route.queryParamMap.subscribe(qParams => {
          const customerId = qParams.get('customerId');
          if (customerId) {
            this.form.patchValue({ customerId: +customerId });
          }
        });
      }
    });
  }

  loadCustomers() {
    // We load a large size to populate the dropdown. In a real app, this might be a typeahead.
    this.customerService.getAll(0, 1000).subscribe(page => {
      this.customers = page.content;
    });
  }

  loadVehicle() {
    if (!this.vehicleId) return;
    this.isLoading = true;
    this.vehicleService.getById(this.vehicleId).subscribe({
      next: (vehicle) => {
        this.form.patchValue(vehicle);
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.router.navigate(['/vehicles']);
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
    const req = { ...this.form.value, customerId: +this.form.value.customerId };

    if (this.isEditMode && this.vehicleId) {
      this.vehicleService.update(this.vehicleId, req).subscribe({
        next: () => {
          this.notificationService.success('Vehicle updated successfully');
          this.router.navigate(['/vehicles']);
        },
        error: () => this.isSubmitting = false
      });
    } else {
      this.vehicleService.create(req).subscribe({
        next: () => {
          this.notificationService.success('Vehicle created successfully');
          this.router.navigate(['/vehicles']);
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

