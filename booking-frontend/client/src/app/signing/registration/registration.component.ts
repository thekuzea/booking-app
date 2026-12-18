import { Component, inject } from '@angular/core';
import { AbstractControl, FormBuilder, ValidationErrors, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ProfileService } from '../../shared/services/profile.service';
import { apiErrorMessage } from '../../shared/utils/api-error';

function passwordsMatch(control: AbstractControl): ValidationErrors | null {
  const password = control.get('password')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;
  return password === confirmPassword ? null : { passwordMismatch: true };
}

@Component({
  standalone: false,
  selector: 'app-registration',
  templateUrl: './registration.component.html',
  styleUrls: ['./registration.component.css']
})
export class RegistrationComponent {
  private readonly profileService = inject(ProfileService);
  private readonly router = inject(Router);
  private readonly formBuilder = inject(FormBuilder);
  errorMessage = '';
  submitting = false;

  readonly registrationForm = this.formBuilder.nonNullable.group({
    username: ['', Validators.required],
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
    confirmPassword: ['', Validators.required],
    phoneNumber: ['', [Validators.required, Validators.pattern(/^\+?[1-9][0-9]{7,14}$/)]]
  }, { validators: passwordsMatch });

  submit(): void {
    if (this.registrationForm.invalid || this.submitting) {
      this.registrationForm.markAllAsTouched();
      return;
    }

    this.errorMessage = '';
    this.submitting = true;
    this.profileService.save(this.registrationForm.getRawValue()).subscribe({
      next: () => {
        this.submitting = false;
        void this.router.navigate(['/login']);
      },
      error: error => {
        this.errorMessage = apiErrorMessage(error, 'Unable to create your account.');
        this.submitting = false;
      }
    });
  }
}
