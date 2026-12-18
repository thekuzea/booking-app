import { Component, inject } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { PlaneService } from '../../shared/services/plane.service';
import { apiErrorMessage } from '../../shared/utils/api-error';

@Component({
  standalone: false,
  selector: 'app-add-plane',
  templateUrl: './add-plane.component.html',
  styleUrls: ['./add-plane.component.css']
})
export class AddPlaneComponent {
  private readonly planeService = inject(PlaneService);
  private readonly router = inject(Router);
  private readonly formBuilder = inject(FormBuilder);
  errorMessage = '';
  submitting = false;

  readonly planeForm = this.formBuilder.nonNullable.group({
    name: ['', Validators.required],
    numberOfRows: [1, [Validators.required, Validators.min(1)]],
    numberOfColumns: [1, [Validators.required, Validators.min(1), Validators.max(26)]]
  });

  submit(): void {
    if (this.planeForm.invalid || this.submitting) {
      this.planeForm.markAllAsTouched();
      return;
    }

    this.errorMessage = '';
    this.submitting = true;
    this.planeService.save(this.planeForm.getRawValue()).subscribe({
      next: () => {
        this.submitting = false;
        void this.router.navigate(['/add-trip']);
      },
      error: error => {
        this.errorMessage = apiErrorMessage(error, 'Unable to add this plane.');
        this.submitting = false;
      }
    });
  }
}
