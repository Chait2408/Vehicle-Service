import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ServiceType, ServiceTypeRequest } from '../models/service-type.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ServiceTypeService {
  private http = inject(HttpClient);
  private apiUrl = `${environment.apiUrl}/service-types`;

  getAll(): Observable<ServiceType[]> {
    return this.http.get<ServiceType[]>(this.apiUrl);
  }

  getActive(): Observable<ServiceType[]> {
    return this.http.get<ServiceType[]>(`${this.apiUrl}/active`);
  }

  getById(id: number): Observable<ServiceType> {
    return this.http.get<ServiceType>(`${this.apiUrl}/${id}`);
  }

  create(req: ServiceTypeRequest): Observable<ServiceType> {
    return this.http.post<ServiceType>(this.apiUrl, req);
  }

  update(id: number, req: ServiceTypeRequest): Observable<ServiceType> {
    return this.http.put<ServiceType>(`${this.apiUrl}/${id}`, req);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
