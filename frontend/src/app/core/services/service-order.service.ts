import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ServiceOrder, ServiceOrderRequest, StatusUpdateRequest } from '../models/service-order.model';
import { Page } from '../models/page.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ServiceOrderService {
  private http = inject(HttpClient);
  private apiUrl = `${environment.apiUrl}/service-orders`;

  getAll(page: number = 0, size: number = 10, status?: string): Observable<Page<ServiceOrder>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<Page<ServiceOrder>>(this.apiUrl, { params });
  }

  getById(id: number): Observable<ServiceOrder> {
    return this.http.get<ServiceOrder>(`${this.apiUrl}/${id}`);
  }

  create(req: ServiceOrderRequest): Observable<ServiceOrder> {
    return this.http.post<ServiceOrder>(this.apiUrl, req);
  }

  update(id: number, req: ServiceOrderRequest): Observable<ServiceOrder> {
    return this.http.put<ServiceOrder>(`${this.apiUrl}/${id}`, req);
  }

  updateStatus(id: number, req: StatusUpdateRequest): Observable<ServiceOrder> {
    return this.http.patch<ServiceOrder>(`${this.apiUrl}/${id}/status`, req);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
