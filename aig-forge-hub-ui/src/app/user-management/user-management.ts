// This is the file: src/app/user-management/user-management.ts

import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Auth } from '../auth'; // Use your class name
import { Admin, CreateUserPayload, UserResponse } from '../admin';

@Component({
  selector: 'app-user-management',
  standalone: true,
  imports: [ CommonModule, FormsModule ],
  templateUrl: './user-management.html',
  styleUrls: ['./user-management.scss']
})
export class UserManagement implements OnInit {

  // --- State Properties ---
  users: UserResponse[] = [];
  isLoadingList = true;
  loadError: string | null = null;
  currentAdminRole: string = '';

  // --- Modal State Properties ---
  isModalOpen = false;
  isEditMode = false; // <-- 1. NEW: To track if we are "Editing" or "Creating"
  
  // This is the "form model" for the modal
  userModel: CreateUserPayload = {
    username: '', password: '', email: '', role: 'ROLE_VENDOR', fullName: ''
  };
  
  // This will store the ID of the user we are editing
  currentUserToEditId: number | null = null; 

  successMessage: string | null = null;
  errorMessage: string | null = null;

  constructor(
    private adminService: Admin,
    private authService: Auth
  ) {
    this.currentAdminRole = this.authService.currentUserValue?.role || '';
  }

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.isLoadingList = true;
    this.loadError = null;
    this.adminService.getAllUsers().subscribe({
      next: (data) => {
        this.users = data;
       
        
        this.isLoadingList = false;
      },
      error: (err) => {
        // ... (same error handling as before)
      }
    });
  }

  // --- 2. UPDATED Modal and Form Logic ---

  /**
   * This method now opens the modal for *either* Create or Edit.
   */
  openModal(userToEdit?: UserResponse): void {
    this.resetForm();

    if (userToEdit) {
      // --- EDIT MODE ---
      this.isEditMode = true;
      this.currentUserToEditId = userToEdit.id;
      // Pre-fill the form, but leave password blank
      this.userModel = {
        username: userToEdit.username,
        email: userToEdit.email,
        role: userToEdit.role,
        fullName: userToEdit.fullName || '',
        password: '' // Leave password blank
      };
    } else {
      // --- CREATE MODE ---
      this.isEditMode = false;
      this.currentUserToEditId = null;
    }
    
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
  }

  private resetForm(): void {
    this.userModel = {
      username: '', password: '', email: '', role: 'ROLE_VENDOR', fullName: ''
    };
    this.successMessage = null;
    this.errorMessage = null;
    this.isEditMode = false;
    this.currentUserToEditId = null;
  }

  /**
   * This method now handles BOTH Create and Edit.
   */
  onUserSubmit(): void {
    this.successMessage = null;
    this.errorMessage = null;

    if (this.isEditMode && this.currentUserToEditId) {
      // --- UPDATE (EDIT) LOGIC ---
      this.adminService.updateUser(this.currentUserToEditId, this.userModel).subscribe({
        next: (updatedUser) => {
          this.successMessage = `Successfully updated user: ${updatedUser.username}`;
          this.loadUsers(); // Refresh the list
          setTimeout(() => this.closeModal(), 2000);
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'An unknown error occurred.';
        }
      });

    } else {
      // --- CREATE LOGIC (no change) ---
      this.adminService.createUser(this.userModel).subscribe({
        next: (newUser) => {
          this.successMessage = `Successfully created user: ${newUser.username}`;
          this.loadUsers(); // Refresh the list
          setTimeout(() => this.closeModal(), 2000);
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'An unknown error occurred.';
        }
      });
    }
  }

  // --- 3. NEW "TOGGLE" LOGIC ---
  /**
   * This is called by the (dblclick) event.
   */
  onStatusToggle(user: UserResponse): void {
    // Prevent double-clicking your own "admin" account and locking yourself out
    
    
    if (user.username === 'arbaaz') {
      alert("Cannot deactivate the root admin account.");
      return;
    }
    
    this.adminService.toggleUserStatus(user.id).subscribe({
      next: (updatedUser) => {
        // SUCCESS: Find the user in our local "users" array
        // and update them *locally* for a fast UI response.
       
        
        const index = this.users.findIndex(u => u.id === updatedUser.id);
        if (index !== -1) {
          this.users[index] = updatedUser;
        }
      },
      error: (err) => {
        console.error("Failed to toggle status", err);
        alert("Failed to update status. See console for details.");
      }
    });
  }
}