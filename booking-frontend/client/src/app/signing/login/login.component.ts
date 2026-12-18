import { Component, inject } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthenticationService } from '../../shared/services/authentication.service';
import { TokenStorage } from '../../shared/services/token.storage';
import { apiErrorMessage } from '../../shared/utils/api-error';

@Component({
  standalone: false,
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  private readonly authenticationService = inject(AuthenticationService);
  private readonly router = inject(Router);
  private readonly token = inject(TokenStorage);
  private readonly formBuilder = inject(FormBuilder);
  errorMessage = '';
  submitting = false;
  readonly loginForm = this.formBuilder.nonNullable.group({
    username: ['', Validators.required],
    password: ['', Validators.required]
  });

  submit(): void {
    if (this.loginForm.invalid || this.submitting) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.errorMessage = '';
    this.submitting = true;
    const { username, password } = this.loginForm.getRawValue();
    this.authenticationService.attemptAuth(username, password).subscribe({
      next: response => {
        this.token.saveToken(response.token, username);
        this.submitting = false;
        void this.router.navigate(['/trip-search']);
      },
      error: error => {
        this.errorMessage = apiErrorMessage(error, 'Unable to sign in. Check your username and password.');
        this.submitting = false;
      }
    });
  }
}
