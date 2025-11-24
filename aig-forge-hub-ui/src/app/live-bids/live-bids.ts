import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { BidRequestDto, PublicBidDto, Vendor, VendorRfqListItemDto } from '../vendor';

@Component({
  selector: 'app-live-bids',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './live-bids.html',
  styleUrls: ['./live-bids.scss']
})
export class LiveBids implements OnInit {

  // --- State ---
  rfqList: VendorRfqListItemDto[] = [];
  isLoading = true;
  loadError: string | null = null;
  
  // Bids state
  bidsMap: { [key: number]: PublicBidDto[] } = {};
  expandedRfqId: number | null = null;
  isLoadingBids = false;
  bidsError: string | null = null;

  // --- Bid Modal State ---
  isModalOpen = false;
  selectedRfqForBid: VendorRfqListItemDto | null = null;
  bidModel: BidRequestDto = { 
    rfqId: 0, 
    bidAmount: 0, 
    expectedDeliveryDate: '', 
    notes: '' 
  };
  isSubmitting = false;
  modalMsg: string | null = null;
  modalSuccess = false;
  
  // Form validation
  amountError: string | null = null;
  dateError: string | null = null;

  constructor(private vendorService: Vendor) {}

  ngOnInit(): void {
    this.loadRfqs();
  }

  loadRfqs(): void {
    this.isLoading = true;
    this.loadError = null;
    
    this.vendorService.getVendorInbox().subscribe({
      next: (data) => {
        this.rfqList = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Failed to load RFQs:', err);
        this.loadError = err.error?.message || 'Failed to load auctions. Please try again.';
        this.isLoading = false;
      }
    });
  }

  // --- Expand/Collapse Logic ---
  toggleBids(rfqId: number): void {
    if (this.expandedRfqId === rfqId) {
      this.expandedRfqId = null;
      this.bidsError = null;
    } else {
      this.expandedRfqId = rfqId;
      this.loadBidsForRfq(rfqId);
    }
  }

  loadBidsForRfq(rfqId: number): void {
    this.isLoadingBids = true;
    this.bidsError = null;
    
    this.vendorService.getRankedBids(rfqId).subscribe({
      next: (bids) => {
        this.bidsMap[rfqId] = bids;
        this.isLoadingBids = false;
      },
      error: (err) => {
        console.error('Failed to load bids:', err);
        this.bidsError = err.error?.message || 'Failed to load bids. Please try again.';
        this.isLoadingBids = false;
      }
    });
  }

  // --- Bidding Logic ---
  openBidModal(rfq: VendorRfqListItemDto): void {
    this.selectedRfqForBid = rfq;
    this.bidModel = {
      rfqId: rfq.rfqId,
      bidAmount: 0,
      expectedDeliveryDate: '',
      notes: 'Counter offer'
    };
    this.isModalOpen = true;
    this.modalMsg = null;
    this.amountError = null;
    this.dateError = null;
  }

  closeModal(): void {
    this.isModalOpen = false;
    this.selectedRfqForBid = null;
    this.modalMsg = null;
  }

  validateForm(): boolean {
    this.amountError = null;
    this.dateError = null;
    
    let isValid = true;
    
    if (!this.bidModel.bidAmount || this.bidModel.bidAmount <= 0) {
      this.amountError = 'Please enter a valid bid amount';
      isValid = false;
    }
    
    if (!this.bidModel.expectedDeliveryDate) {
      this.dateError = 'Please select a delivery date';
      isValid = false;
    } else {
      const selectedDate = new Date(this.bidModel.expectedDeliveryDate);
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      
      if (selectedDate < today) {
        this.dateError = 'Delivery date cannot be in the past';
        isValid = false;
      }
    }
    
    return isValid;
  }

  submitCounterBid(): void {
    if (!this.validateForm()) {
      return;
    }
    
    this.isSubmitting = true;
    this.modalMsg = null;
    
    this.vendorService.submitBid(this.bidModel).subscribe({
      next: () => {
        this.modalMsg = "Bid submitted successfully!";
        this.modalSuccess = true;
        this.isSubmitting = false;
        
        // Refresh the bids list
        if (this.selectedRfqForBid) {
          this.loadBidsForRfq(this.selectedRfqForBid.rfqId);
        }
        
        setTimeout(() => this.closeModal(), 2000);
      },
      error: (err) => {
        this.modalMsg = err.error?.message || "Failed to submit bid. Please try again.";
        this.modalSuccess = false;
        this.isSubmitting = false;
      }
    });
  }
}