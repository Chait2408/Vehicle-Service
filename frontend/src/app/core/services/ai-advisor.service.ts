import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ServiceAdvisorRequest, ServiceAdvisorResponse } from '../models/ai-advisor.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AiAdvisorService {
  private http = inject(HttpClient);
  private apiUrl = `${environment.apiUrl}/ai`;

  getServiceRecommendations(req: ServiceAdvisorRequest): Observable<ServiceAdvisorResponse> {
    return this.http.post<ServiceAdvisorResponse>(`${this.apiUrl}/service-advisor`, req);
  }
}
