import { Component, Input, Output, EventEmitter, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AiAdvisorService } from '../../../core/services/ai-advisor.service';
import { ServiceAdvisorResponse } from '../../../core/models/ai-advisor.model';
import { ServiceType } from '../../../core/models/service-type.model';

/**
 * AI Service Advisor Panel.
 * Embedded in the Order Form page. Lets the user enter a complaint,
 * analyze it with AI, and optionally add suggested services to the order.
 *
 * The user is always in control — AI does NOT create orders or change status.
 */
@Component({
  selector: 'app-ai-advisor',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './ai-advisor.component.html',
  styleUrls: ['./ai-advisor.component.css']
})
export class AiAdvisorComponent {
  private fb = inject(FormBuilder);
  private aiService = inject(AiAdvisorService);
  private cdr = inject(ChangeDetectorRef);

  /** The vehicle ID currently selected in the parent form */
  @Input() vehicleId: number | null = null;

  /** All active service types (for matching suggestions) */
  @Input() availableServiceTypes: ServiceType[] = [];

  /** Emitted when user clicks "Add Suggested Services" */
  @Output() addSuggestedServices = new EventEmitter<ServiceType[]>();

  advisorForm: FormGroup = this.fb.group({
    complaint: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(1000)]]
  });

  isAnalyzing = false;
  response: ServiceAdvisorResponse | null = null;
  error: string | null = null;

  // Track which suggested services the user has checked
  checkedServices: Set<number> = new Set();

  get suggestedMatches(): ServiceType[] {
    if (!this.response?.rawAdvice || !this.availableServiceTypes?.length) return [];
    // Find service types whose names appear in the AI's raw advice
    const advice = this.response.rawAdvice.toLowerCase();
    return this.availableServiceTypes.filter(st =>
      advice.includes(st.name.toLowerCase())
    );
  }

  analyze() {
    if (this.advisorForm.invalid) {
      this.advisorForm.markAllAsTouched();
      return;
    }
    if (!this.vehicleId) {
      this.error = 'Please select a vehicle first.';
      this.cdr.detectChanges();
      return;
    }

    this.isAnalyzing = true;
    this.response = null;
    this.error = null;
    this.checkedServices.clear();
    this.cdr.detectChanges();

    console.log('[AI Advisor] Sending request for vehicleId:', this.vehicleId);
    this.aiService.getServiceRecommendations({
      vehicleId: this.vehicleId,
      complaint: this.advisorForm.get('complaint')!.value
    }).subscribe({
      next: (res) => {
        console.log('[AI Advisor] Response received from backend:', res);
        this.response = res;
        this.isAnalyzing = false;
        // Pre-check all matched suggestions
        this.suggestedMatches.forEach(st => this.checkedServices.add(st.id));
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('[AI Advisor] HTTP Error:', err);
        this.error = 'Failed to contact AI service. Please check that the backend is running.';
        this.isAnalyzing = false;
        this.cdr.detectChanges();
      }
    });
  }

  toggleService(id: number) {
    if (this.checkedServices.has(id)) {
      this.checkedServices.delete(id);
    } else {
      this.checkedServices.add(id);
    }
    this.cdr.detectChanges();
  }

  addSelectedServices() {
    const selected = this.availableServiceTypes.filter(st => this.checkedServices.has(st.id));
    if (selected.length > 0) {
      this.addSuggestedServices.emit(selected);
    }
  }

  get hasCheckedServices(): boolean {
    return this.checkedServices.size > 0;
  }

  reset() {
    this.response = null;
    this.error = null;
    this.advisorForm.reset();
    this.checkedServices.clear();
    this.cdr.detectChanges();
  }
}
