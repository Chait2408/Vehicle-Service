import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { ServiceOrderService } from '../../../core/services/service-order.service';
import { ServiceOrder, OrderStatus } from '../../../core/models/service-order.model';
import { Page } from '../../../core/models/page.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';

@Component({
  selector: 'app-order-list',
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule, PageHeaderComponent, StatusBadgeComponent, ConfirmDialogComponent, LoadingSpinnerComponent, EmptyStateComponent],
  templateUrl: './order-list.component.html',
  styleUrls: ['./order-list.component.css']
})
export class OrderListComponent implements OnInit {
  private serviceOrderService = inject(ServiceOrderService);
  private notificationService = inject(NotificationService);
  private cdr = inject(ChangeDetectorRef);

  ordersPage: Page<ServiceOrder> | null = null;
  isLoading = true;
  statusControl = new FormControl('');
  
  currentPage = 0;
  pageSize = 10;
  
  showConfirmDialog = false;
  orderToDelete: number | null = null;
  
  readonly statuses = Object.values(OrderStatus);

  ngOnInit() {
    this.loadOrders();

    this.statusControl.valueChanges.subscribe(() => {
      this.currentPage = 0;
      this.loadOrders();
    });
  }

  loadOrders() {
    this.isLoading = true;
    const status = this.statusControl.value || undefined;
    this.serviceOrderService.getAll(this.currentPage, this.pageSize, status).subscribe({
      next: (page) => {
        this.ordersPage = page;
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
    if (this.ordersPage && !this.ordersPage.last) {
      this.currentPage++;
      this.loadOrders();
    }
  }

  prevPage() {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadOrders();
    }
  }

  get isLastPage(): boolean {
    if (!this.ordersPage) return true;
    return this.currentPage >= this.ordersPage.totalPages - 1;
  }

  confirmDelete(order: ServiceOrder) {
    if (order.status !== 'PENDING') return;
    this.orderToDelete = order.id;
    this.showConfirmDialog = true;
  }

  handleDeleteConfirmed(confirmed: boolean) {
    this.showConfirmDialog = false;
    if (confirmed && this.orderToDelete !== null) {
      this.serviceOrderService.delete(this.orderToDelete).subscribe({
        next: () => {
          this.notificationService.success('Order deleted successfully');
          this.loadOrders();
        }
      });
    }
    this.orderToDelete = null;
  }
}

