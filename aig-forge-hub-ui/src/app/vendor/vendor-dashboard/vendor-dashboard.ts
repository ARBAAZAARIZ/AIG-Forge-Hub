import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router'; 

import { BidRequestDto, Vendor, VendorRfqListItemDto } from '../../vendor';

@Component({
  selector: 'app-vendor-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './vendor-dashboard.html',
  styleUrls: ['./vendor-dashboard.scss']
})
export class VendorDashboard implements OnInit {

  // --- List State ---
  rfqList: VendorRfqListItemDto[] = [];
  isLoading = true;
  errorMsg: string | null = null;

  particles = Array(12).fill(0);

  // --- Modal State ---
  isModalOpen = false;
  selectedRfq: VendorRfqListItemDto | null = null;
  
  bidModel: BidRequestDto = {
    rfqId: 0,
    bidAmount: 0,
    expectedDeliveryDate: '',
    notes: ''
  };
  isSubmitting = false;
  modalSuccessMsg: string | null = null;
  modalErrorMsg: string | null = null;

  constructor(
    private vendorService: Vendor,
    private router: Router 
  ) {}

  ngOnInit(): void {
    this.loadInbox();
  }

  loadInbox(): void {
    this.isLoading = true;
    this.vendorService.getVendorInbox().subscribe({
      next: (data) => {
        this.rfqList = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error(err);
        this.errorMsg = "Failed to load your RFQ Inbox.";
        this.isLoading = false;
      }
    });
  }

  // --- 3. NEW NAVIGATION METHOD ---
  viewBidDetails(rfq: VendorRfqListItemDto): void {
    // Navigate to the new page, passing the RFQ ID
    this.router.navigate(['/vendor/bid-details', rfq.rfqId]);
  }

  // --- Modal Logic ---
  
  openBidModal(rfq: VendorRfqListItemDto): void {
    this.selectedRfq = rfq;
    this.bidModel = {
      rfqId: rfq.rfqId,
      bidAmount: 0,
      expectedDeliveryDate: '',
      notes: ''
    };
    this.modalSuccessMsg = null;
    this.modalErrorMsg = null;
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
    this.selectedRfq = null;
  }

  onSubmitBid(): void {
    this.isSubmitting = true;
    this.modalErrorMsg = null;
    this.modalSuccessMsg = null;

    this.vendorService.submitBid(this.bidModel).subscribe({
      next: (res) => {
        this.modalSuccessMsg = "Bid submitted successfully!";
        this.isSubmitting = false;
        this.loadInbox(); 
        setTimeout(() => this.closeModal(), 2000);
      },
      error: (err) => {
        this.modalErrorMsg = err.error?.message || "Failed to submit bid.";
        this.isSubmitting = false;
      }
    });
  }
}