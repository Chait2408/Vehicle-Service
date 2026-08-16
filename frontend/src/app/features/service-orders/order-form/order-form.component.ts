import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule, formatDate } from '@angular/common';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ServiceOrderService } from '../../../core/services/service-order.service';
import { VehicleService } from '../../../core/services/vehicle.service';
import { ServiceTypeService } from '../../../core/services/service-type.service';
import { Vehicle } from '../../../core/models/vehicle.model';
import { ServiceType } from '../../../core/models/service-type.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { AiAdvisorComponent } from '../../../shared/components/ai-advisor/ai-advisor.component';

@Component({
  selector: 'app-order-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule, PageHeaderComponent, LoadingSpinnerComponent, AiAdvisorComponent],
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
  loadError = false;

  vehicles: Vehicle[] = [];
  serviceTypes: ServiceType[] = [];

  /** Currently selected vehicleId for the AI advisor */
  get selectedVehicleId(): number | null {
    const id = this.form.get('vehicleId')?.value;
    return id ? +id : null;
  }

  /** Shows the owner name of the selected vehicle */
  get selectedVehicleOwner(): string {
    const id = this.form.get('vehicleId')?.value;
    if (!id) return '';
    const v = this.vehicles.find(v => v.id === +id);
    return v ? v.customerName : '';
  }

  constructor() {
    this.form = this.fb.group({
      vehicleId: ['', Validators.required],
      orderDate: [formatDate(new Date(), 'yyyy-MM-dd', 'en-US'), Validators.required],
      notes: ['', [Validators.maxLength(1000)]],
      items: this.fb.array([])
    });
  }

  ngOnInit() {
    this.loadDropdownData();
  }

  loadDropdownData() {
    this.isLoading = true;
    this.loadError = false;

    forkJoin({
      vehiclePage: this.vehicleService.getAll(0, 1000),
      serviceTypes: this.serviceTypeService.getActive()
    }).subscribe({
      next: ({ vehiclePage, serviceTypes }) => {
        this.vehicles = vehiclePage.content;
        this.serviceTypes = serviceTypes;
        this.initFormFromRoute();
      },
      error: (err) => {
        console.error('Failed to load form data', err);
        this.loadError = true;
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  private initFormFromRoute() {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEditMode = true;
      this.orderId = +id;
      this.loadOrder();
    } else {
      this.addItem();
      this.isLoading = false;
      this.cdr.detectChanges();
    }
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
        if (order.items.length === 0) {
          this.addItem();
        }
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.notificationService.error('Failed to load order details.');
        this.router.navigate(['/service-orders']);
      }
    });
  }

  get items(): FormArray {
    return this.form.get('items') as FormArray;
  }

  addItem(preset?: { serviceTypeId: number; unitPrice: number }) {
    this.items.push(this.fb.group({
      serviceTypeId: [preset?.serviceTypeId ?? '', Validators.required],
      quantity: [1, [Validators.required, Validators.min(1)]],
      unitPrice: [preset?.unitPrice ?? 0, [Validators.required, Validators.min(0)]],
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

  /** Called when the AI advisor emits suggested services to add */
  onAiSuggestedServices(serviceTypes: ServiceType[]) {
    serviceTypes.forEach(st => {
      // Avoid duplicates
      const alreadyAdded = this.items.controls.some(
        ctrl => +ctrl.get('serviceTypeId')?.value === st.id
      );
      if (!alreadyAdded) {
        this.addItem({ serviceTypeId: st.id, unitPrice: st.basePrice });
      }
    });
    this.notificationService.info(`Added ${serviceTypes.length} AI-suggested service(s) to order.`);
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
    const raw = this.form.value;
    const req = {
      vehicleId: +raw.vehicleId,
      orderDate: raw.orderDate,
      notes: raw.notes,
      items: raw.items.map((item: any) => ({
        serviceTypeId: +item.serviceTypeId,
        quantity: +item.quantity,
        unitPrice: +item.unitPrice,
        notes: item.notes || null
      }))
    };

    if (this.isEditMode && this.orderId) {
      this.serviceOrderService.update(this.orderId, req).subscribe({
        next: () => {
          this.notificationService.success('Order updated successfully');
          this.router.navigate(['/service-orders']);
        },
        error: () => { this.isSubmitting = false; }
      });
    } else {
      this.serviceOrderService.create(req).subscribe({
        next: (order) => {
          this.notificationService.success('Order created successfully');
          this.router.navigate(['/service-orders', order.id]);
        },
        error: () => { this.isSubmitting = false; }
      });
    }
  }

  isInvalid(controlName: string): boolean {
    const control = this.form.get(controlName);
    return !!(control && control.invalid && (control.dirty || control.touched));
  }

  isItemInvalid(index: number, controlName: string): boolean {
    const control = this.items.at(index)?.get(controlName);
    return !!(control && control.invalid && (control.dirty || control.touched));
  }
}
