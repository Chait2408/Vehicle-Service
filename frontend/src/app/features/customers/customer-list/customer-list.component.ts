import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { CustomerService } from '../../../core/services/customer.service';
import { Customer } from '../../../core/models/customer.model';
import { Page } from '../../../core/models/page.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';

@Component({
  selector: 'app-customer-list',
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule, PageHeaderComponent, ConfirmDialogComponent, LoadingSpinnerComponent, EmptyStateComponent],
  templateUrl: './customer-list.component.html',
  styleUrls: ['./customer-list.component.css']
})
export class CustomerListComponent implements OnInit {
  private customerService = inject(CustomerService);
  private notificationService = inject(NotificationService);
  private cdr = inject(ChangeDetectorRef);

  customersPage: Page<Customer> | null = null;
  isLoading = true;
  searchControl = new FormControl('');
  
  currentPage = 0;
  pageSize = 10;
  
  showConfirmDialog = false;
  customerToDelete: number | null = null;

  ngOnInit() {
    this.loadCustomers();

    this.searchControl.valueChanges
      .pipe(debounceTime(300), distinctUntilChanged())
      .subscribe(() => {
        this.currentPage = 0;
        this.loadCustomers();
      });
  }

  loadCustomers() {
    this.isLoading = true;
    const search = this.searchControl.value || undefined;
    this.customerService.getAll(this.currentPage, this.pageSize, search).subscribe({
      next: (page) => {
        this.customersPage = page;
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
    if (this.customersPage && !this.customersPage.last) {
      this.currentPage++;
      this.loadCustomers();
    }
  }

  prevPage() {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadCustomers();
    }
  }

  get isLastPage(): boolean {
    if (!this.customersPage) return true;
    return this.currentPage >= this.customersPage.totalPages - 1;
  }

  confirmDelete(id: number) {
    this.customerToDelete = id;
    this.showConfirmDialog = true;
  }

  handleDeleteConfirmed(confirmed: boolean) {
    this.showConfirmDialog = false;
    if (confirmed && this.customerToDelete !== null) {
      this.customerService.delete(this.customerToDelete).subscribe({
        next: () => {
          this.notificationService.success('Customer deleted successfully');
          this.loadCustomers();
        }
      });
    }
    this.customerToDelete = null;
  }
}

