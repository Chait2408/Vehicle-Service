import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { VehicleService } from '../../../core/services/vehicle.service';
import { Vehicle } from '../../../core/models/vehicle.model';
import { Page } from '../../../core/models/page.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';

@Component({
  selector: 'app-vehicle-list',
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule, PageHeaderComponent, ConfirmDialogComponent, LoadingSpinnerComponent, EmptyStateComponent],
  templateUrl: './vehicle-list.component.html',
  styleUrls: ['./vehicle-list.component.css']
})
export class VehicleListComponent implements OnInit {
  private vehicleService = inject(VehicleService);
  private notificationService = inject(NotificationService);
  private cdr = inject(ChangeDetectorRef);

  vehiclesPage: Page<Vehicle> | null = null;
  isLoading = true;
  searchControl = new FormControl('');
  
  currentPage = 0;
  pageSize = 10;
  
  showConfirmDialog = false;
  vehicleToDelete: number | null = null;

  ngOnInit() {
    this.loadVehicles();

    this.searchControl.valueChanges
      .pipe(debounceTime(300), distinctUntilChanged())
      .subscribe(() => {
        this.currentPage = 0;
        this.loadVehicles();
      });
  }

  loadVehicles() {
    this.isLoading = true;
    const search = this.searchControl.value || undefined;
    this.vehicleService.getAll(this.currentPage, this.pageSize, search).subscribe({
      next: (page) => {
        this.vehiclesPage = page;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  nextPage() {
    if (this.vehiclesPage && !this.vehiclesPage.last) {
      this.currentPage++;
      this.loadVehicles();
    }
  }

  prevPage() {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadVehicles();
    }
  }

  get isLastPage(): boolean {
    if (!this.vehiclesPage) return true;
    return this.currentPage >= this.vehiclesPage.totalPages - 1;
  }

  confirmDelete(id: number) {
    this.vehicleToDelete = id;
    this.showConfirmDialog = true;
  }

  handleDeleteConfirmed(confirmed: boolean) {
    this.showConfirmDialog = false;
    if (confirmed && this.vehicleToDelete !== null) {
      this.vehicleService.delete(this.vehicleToDelete).subscribe({
        next: () => {
          this.notificationService.success('Vehicle deleted successfully');
          this.loadVehicles();
        }
      });
    }
    this.vehicleToDelete = null;
  }
}

