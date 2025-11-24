// This is the file: src/app/vendor.service.ts

import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface VendorRfqListItemDto {
  rfqId: number;
  rfqNumber: string;
  description: string;
  bidExpiryDate: string;
  status: string;
  notificationStatus: string;
  hasBid: boolean;
}

export interface BidRequestDto {
  rfqId: number;
  bidAmount: number;
  expectedDeliveryDate: string;
  notes: string;
}

// --- 1. NEW DTO for the Ranked List ---
export interface PublicBidDto {
  bidAmount: number;
  submittedAt: string;
  isMine: boolean; // Helps us highlight the row
  vendorName: string; // "You" or "Competitor"
}

@Injectable({
  providedIn: 'root'
})
export class Vendor {

  private apiUrl = 'http://localhost:9191/api/vendor';

  constructor(private http: HttpClient) { }

  getVendorInbox(): Observable<VendorRfqListItemDto[]> {
    return this.http.get<VendorRfqListItemDto[]>(`${this.apiUrl}/rfqs`);
  }

  submitBid(bidData: BidRequestDto): Observable<any> {
    return this.http.post(`${this.apiUrl}/bids/submit`, bidData);
  }

  // --- 2. NEW METHOD to get the auction list ---
  getRankedBids(rfqId: number): Observable<PublicBidDto[]> {
    return this.http.get<PublicBidDto[]>(`${this.apiUrl}/bids/rfq/${rfqId}`);
  }
}