// src/app/login/login.component.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../services/auth.service'; // Import service

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule], 
  templateUrl: './login.component.html'
})
export class LoginComponent implements OnInit {
  email = ''; // Use email to match backend
  password = '';

  constructor(private authService: AuthService, private router: Router) {}

  ngOnInit(): void {
    if (this.authService.isLoggedIn()) {
      void this.router.navigate(['/'], { replaceUrl: true });
    }
  }

  login() {
    const loginRequest = { email: this.email, password: this.password };
    
    this.authService.login(loginRequest).subscribe({
      next: (token) => {
        console.log('Login successful, token received');
        this.router.navigate(['/']); // Home is the default route
      },
      error: (err) => {
        console.error('Login error:', err);
        alert('Invalid credentials or server error');
      }
    });
  }
}