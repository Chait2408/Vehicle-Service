import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError } from 'rxjs/operators';
import { throwError } from 'rxjs';
import { NotificationService } from '../services/notification.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notificationService = inject(NotificationService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      let errorMessage = 'An unknown error occurred';

      if (error.status === 0) {
        errorMessage = 'Unable to connect to server';
      } else if (error.status === 400) {
        errorMessage = error.error?.message || 'Bad request';
      } else if (error.status === 404) {
        errorMessage = 'Resource not found';
      } else if (error.status === 409) {
        errorMessage = error.error?.message || 'Conflict';
      } else if (error.status === 500) {
        errorMessage = 'Internal server error';
      } else if (error.error?.message) {
        errorMessage = error.error.message;
      }

      notificationService.error(errorMessage);
      return throwError(() => error);
    })
  );
};
