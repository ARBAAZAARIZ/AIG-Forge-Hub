// This is the file: src/app/admin.ts

import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// ... (Your existing User/RFQ interfaces: CreateUserPayload, UserResponse, RfqLineItemDto, RfqCreateRequestDto) ...
// (Keep them exactly as they are)

export interface CreateUserPayload { username: string; password: string; email: string; role: string; fullName?: string; }
export interface UserResponse { id: number; username: string; email: string; role: string; fullName: string; active: boolean; }
export interface RfqLineItemDto { productName: string; requiredQuantity: number; unitOfMeasurement: string; }
export interface RfqCreateRequestDto { description: string; deliveryLocation: string; requiredDeliveryDate: string; factoryCode: string; bidExpiryDate: string; contactMobile: string; lineItems: RfqLineItemDto[]; vendorIds: number[]; }
export interface RfqListResponseDto { id: number; rfqNumber: string; description: string; status: string; bidExpiryDate: string; totalVendors: number; totalProducts: number; }
export interface DashboardStatsDto {
  totalVendors: number;
  totalAdmins: number;
  totalRfqs: number;
  openRfqs: number;
  closedRfqs: number;
}
// --- 1. NEW: BID INTERFACE ---
export interface VendorBidDto {
  id: number;
  vendorId: number;
  bidAmount: number;
  expectedDeliveryDate: string;
  notes: string;
  status: string; // PENDING, ACCEPTED, REJECTED
  submittedAt: string;
  // We will map this locally using the User list
  vendorName?: string; 
}

@Injectable({
  providedIn: 'root'
})
export class Admin { 

  private apiUrl = 'http://localhost:9191/api/admin';

  constructor(private http: HttpClient) { }

  // ... (Keep existing User/RFQ methods: createUser, getAllUsers, createRfq, getAllRfqs, etc.) ...
  createUser(d: any): Observable<any> { return this.http.post(`${this.apiUrl}/users/create`, d); }
  getAllUsers(): Observable<UserResponse[]> { return this.http.get<UserResponse[]>(`${this.apiUrl}/users/all`); }
  updateUser(id: number, d: any): Observable<any> { return this.http.put(`${this.apiUrl}/users/update/${id}`, d); }
  toggleUserStatus(id: number): Observable<any> { return this.http.put(`${this.apiUrl}/users/toggle-status/${id}`, {}); }
  createRfq(d: any): Observable<any> { return this.http.post(`${this.apiUrl}/rfq/create`, d); }
  getAllRfqs(): Observable<RfqListResponseDto[]> { return this.http.get<RfqListResponseDto[]>(`${this.apiUrl}/rfq/all`); }

  // --- 2. NEW: BID METHODS ---
  
  getBidsForRfq(rfqId: number): Observable<VendorBidDto[]> {
    return this.http.get<VendorBidDto[]>(`${this.apiUrl}/rfq/${rfqId}/bids`);
  }

  awardRfq(rfqId: number, bidId: number): Observable<string> {
    // We send a PUT request to award the bid
    // Note: We use 'responseType: text' because the backend returns a simple string message, not JSON
    return this.http.put(`${this.apiUrl}/rfq/${rfqId}/award/${bidId}`, {}, { responseType: 'text' });
  }

  // NEW METHOD
  getDashboardStats(): Observable<DashboardStatsDto> {
    return this.http.get<DashboardStatsDto>(`${this.apiUrl}/dashboard/stats`);
  }

}