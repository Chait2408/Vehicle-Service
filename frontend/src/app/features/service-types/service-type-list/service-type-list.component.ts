import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ServiceTypeService } from '../../../core/services/service-type.service';
import { ServiceType } from '../../../core/models/service-type.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';

@Component({
  selector: 'app-service-type-list',
  standalone: true,
  imports: [CommonModule, RouterModule, PageHeaderComponent, ConfirmDialogComponent, LoadingSpinnerComponent, EmptyStateComponent],
  templateUrl: './service-type-list.component.html',
  styleUrls: ['./service-type-list.component.css']
})
export class ServiceTypeListComponent implements OnInit {
  instanceId = Math.random();
  private serviceTypeService = inject(ServiceTypeService);
  private notificationService = inject(NotificationService);
  private cdr = inject(ChangeDetectorRef);

  serviceTypes: ServiceType[] = [];
  isLoading = true;
  
  showConfirmDialog = false;
  serviceTypeToDelete: number | null = null;

  constructor() {
    console.log('CTOR', this);
  }

  ngOnInit() {
    console.log('INIT', this);
    this.loadServiceTypes();
  }

  ngOnDestroy() {
    console.log('DESTROY', this);
  }

  loadServiceTypes() {
  this.isLoading = true;

  this.serviceTypeService.getAll().subscribe({
    next: (data) => {
      console.log('NEXT', this);
      console.log('data received', data);

      this.serviceTypes = data;

      this.isLoading = false;
      this.cdr.detectChanges();

      console.log("isLoading =", this.isLoading);
    },
    error: (err) => {
      console.error("ERROR", err);
      this.isLoading = false;
      this.cdr.detectChanges();
    },
    complete: () => {
      console.log("COMPLETE");
    }
  });
}

  confirmDelete(id: number) {
    this.serviceTypeToDelete = id;
    this.showConfirmDialog = true;
  }

  handleDeleteConfirmed(confirmed: boolean) {
    this.showConfirmDialog = false;
    if (confirmed && this.serviceTypeToDelete !== null) {
      this.serviceTypeService.delete(this.serviceTypeToDelete).subscribe({
        next: () => {
          this.notificationService.success('Service type deactivated successfully');
          this.loadServiceTypes();
        }
      });
    }
    this.serviceTypeToDelete = null;
  }
}

