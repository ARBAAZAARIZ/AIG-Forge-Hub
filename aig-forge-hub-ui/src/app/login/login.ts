// This is the file: src/app/login/login.component.ts

import { Component, OnInit } from '@angular/core'; // 1. Import OnInit

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Auth, UserProfile } from '../auth';

@Component({
  selector: 'app-login',
  standalone: true, 
  imports: [CommonModule, FormsModule],
  templateUrl: './login.html',
  styleUrls: ['./login.scss']
})
export class Login implements OnInit { // 3. Implement OnInit

  loginModel = {
    identifier: 'admin',
    password: 'password'
  };
  
  isLoading = false;
  errorResponse: any = null;

  constructor(
    private authService: Auth,
    private router: Router
  ) { }

  /**
   * 4. This new method runs when the component first loads.
   * It checks if the user is *already* logged in (from a silent refresh)
   * and redirects them immediately.
   */
  ngOnInit(): void {
    if (this.authService.isAuthenticated()) {
      this.redirectUser(this.authService.currentUserValue);
    }
  }

  onSubmit() {
    this.isLoading = true;
    this.errorResponse = null;

    this.authService.login(this.loginModel).subscribe({
      
      next: (response) => {
        this.isLoading = false;
        
        // 5. Login was successful! The AuthService now has the user's role.
        //    Let's ask the AuthService for the user data.
        const user = this.authService.currentUserValue;
        this.redirectUser(user);
        
      },
      
      error: (err) => {
        this.isLoading = false;
        
        if (err.error && err.error.message) {
            this.errorResponse = err.error;
        } else {
            this.errorResponse = { message: 'Network or server communication error.', status: err.status };
        }
      }
    });
  }

  /**
   * 6. This is our new "Redirector" logic.
   * It checks the user's role and navigates to the correct dashboard.
   */
  private redirectUser(user: UserProfile | null): void {
    if (user) {
      if (user.role === 'ROLE_ADMIN' || user.role === 'ROLE_SUB_ADMIN'  ) {
        this.router.navigate(['/admin-dashboard']);
      } else if (user.role === 'ROLE_VENDOR') {
        this.router.navigate(['/vendor-dashboard']);
      } else {
        // Fallback, e.g., if a new role is added but not handled
        console.error("Unknown user role, logging out.");
        this.authService.logout();
        this.router.navigate(['']);
      }
    }
  }
}