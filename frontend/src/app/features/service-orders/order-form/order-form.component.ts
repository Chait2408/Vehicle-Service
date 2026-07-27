import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule, formatDate } from '@angular/common';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { ServiceOrderService } from '../../../core/services/service-order.service';
import { VehicleService } from '../../../core/services/vehicle.service';
import { ServiceTypeService } from '../../../core/services/service-type.service';
import { Vehicle } from '../../../core/models/vehicle.model';
import { ServiceType } from '../../../core/models/service-type.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  selector: 'app-order-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule, PageHeaderComponent, LoadingSpinnerComponent],
  templateUrl: './order-form.component.html',
  styleUrls: ['./order-form.component.css']
})
export class OrderFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private serviceOrderService = inject(ServiceOrderService);
  private vehicleService = inject(VehicleService);
  private serviceTypeService = inject(ServiceTypeService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private notificationService = inject(NotificationService);
  private cdr = inject(ChangeDetectorRef);

  form: FormGroup;
  isEditMode = false;
  orderId: number | null = null;
  isLoading = true;
  isSubmitting = false;
  
  vehicles: Vehicle[] = [];
  serviceTypes: ServiceType[] = [];

  constructor() {
    this.form = this.fb.group({
      vehicleId: ['', Validators.required],
      orderDate: [formatDate(new Date(), 'yyyy-MM-dd', 'en-US'), Validators.required],
      notes: ['', [Validators.maxLength(1000)]],
      items: this.fb.array([])
    });
  }

  ngOnInit() {
    // Load dropdown data first
    this.loadDropdownData();
  }

  loadDropdownData() {
    this.vehicleService.getAll(0, 1000).subscribe(vPage => {
      this.vehicles = vPage.content;
      this.serviceTypeService.getActive().subscribe(types => {
        this.serviceTypes = types;
        
        // Then handle route params
        this.route.paramMap.subscribe(params => {
          const id = params.get('id');
          if (id) {
            this.isEditMode = true;
            this.orderId = +id;
            this.loadOrder();
          } else {
            this.addItem(); // add initial item
            this.isLoading = false;
          }
        });
      });
    });
  }

  loadOrder() {
    if (!this.orderId) return;
    this.serviceOrderService.getById(this.orderId).subscribe({
      next: (order) => {
        this.form.patchValue({
          vehicleId: order.vehicleId,
          orderDate: order.orderDate,
          notes: order.notes
        });
        
        const itemsFormArray = this.form.get('items') as FormArray;
        order.items.forEach(item => {
          const matchedType = this.serviceTypes.find(t => t.name === item.serviceTypeName);
          itemsFormArray.push(this.fb.group({
            serviceTypeId: [matchedType ? matchedType.id : '', Validators.required],
            quantity: [item.quantity, [Validators.required, Validators.min(1)]],
            unitPrice: [item.unitPrice, [Validators.required, Validators.min(0)]],
            notes: [item.notes || '', [Validators.maxLength(500)]]
          }));
        });
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.router.navigate(['/service-orders']);
        this.cdr.detectChanges();
      }
    });
  }

  get items(): FormArray {
    return this.form.get('items') as FormArray;
  }

  addItem() {
    this.items.push(this.fb.group({
      serviceTypeId: ['', Validators.required],
      quantity: [1, [Validators.required, Validators.min(1)]],
      unitPrice: [0, [Validators.required, Validators.min(0)]],
      notes: ['', [Validators.maxLength(500)]]
    }));
  }

  removeItem(index: number) {
    if (this.items.length > 1) {
      this.items.removeAt(index);
    }
  }

  onServiceTypeChange(index: number) {
    const itemGroup = this.items.at(index);
    const typeId = itemGroup.get('serviceTypeId')?.value;
    if (typeId) {
      const type = this.serviceTypes.find(t => t.id === +typeId);
      if (type) {
        itemGroup.patchValue({ unitPrice: type.basePrice });
      }
    }
  }

  get runningTotal(): number {
    let total = 0;
    this.items.controls.forEach(control => {
      const qty = control.get('quantity')?.value || 0;
      const price = control.get('unitPrice')?.value || 0;
      total += (qty * price);
    });
    return total;
  }

  onSubmit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;
    const req = this.form.value;

    if (this.isEditMode && this.orderId) {
      this.serviceOrderService.update(this.orderId, req).subscribe({
        next: () => {
          this.notificationService.success('Order updated successfully');
          this.router.navigate(['/service-orders']);
        },
        error: () => this.isSubmitting = false
      });
    } else {
      this.serviceOrderService.create(req).subscribe({
        next: () => {
          this.notificationService.success('Order created successfully');
          this.router.navigate(['/service-orders']);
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

