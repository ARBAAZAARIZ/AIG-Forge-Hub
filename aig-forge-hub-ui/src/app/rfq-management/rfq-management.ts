// This is the file: src/app/rfq-management/rfq-management.ts

import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common'; // For *ngIf, *ngFor
import { FormsModule } from '@angular/forms';   // For [(ngModel)]
import { 
  Admin, 
  RfqCreateRequestDto, 
  RfqLineItemDto, 
  UserResponse,
  RfqListResponseDto // <-- "card" DTO
} from '../admin';
import { Router } from '@angular/router';

@Component({
  selector: 'app-rfq-management',
  standalone: true,
  imports: [
    CommonModule, 
    FormsModule   
  ],
  templateUrl: './rfq-management.html', 
  styleUrls: ['./rfq-management.scss']  
})
export class RfqManagement implements OnInit { 

  // --- STATE 1: For the RFQ List (the "Cards") ---
  rfqList: RfqListResponseDto[] = [];
  isLoadingList = true;
  listError: string | null = null;

  // --- STATE 2: For the Modal ---
  isModalOpen = false;
  isSubmittingRfq = false;
  modalSuccessMessage: string | null = null;
  modalErrorMessage: string | null = null;

  // --- STATE 3: For the "Create RFQ" Form ---
  
  // This object holds the RFQ "Header" info (description, dates, etc.)
  rfqHeaderModel: any = {
    description: '',
    deliveryLocation: '',
    requiredDeliveryDate: '',
    factoryCode: '',
    bidExpiryDate: '',
    contactMobile: ''
  };

  // This array holds the dynamic list of products
  rfqLineItems: RfqLineItemDto[] = [];

  // This holds the list of all available vendors
  allVendors: UserResponse[] = [];
  isLoadingVendors = false;
  // This object holds the "checked" status of each vendor
  // e.g., { 5: true, 7: false, 12: true }
  selectedVendors: { [key: number]: boolean } = {};


  constructor(
    private adminService: Admin ,
    private router: Router

  ) {}

  /**
   * When the page loads, we need to fetch two things:
   * 1. The list of existing RFQs (for the cards).
   * 2. The list of all vendors (to populate the modal's checklist).
   */
  ngOnInit(): void {
    this.loadRfqs();
    this.loadVendors();
    this.resetRfqForm(); // This will add the first blank product line
  }

  // --- "Get List" Methods ---

  loadRfqs(): void {
    this.isLoadingList = true;
    this.listError = null;
    this.adminService.getAllRfqs().subscribe({
      next: (data) => {
        this.rfqList = data;
        this.isLoadingList = false;
      },
      error: (err) => {
        this.listError = "Failed to load RFQs.";
        this.isLoadingList = false;
      }
    });
  }

  loadVendors(): void {
    this.isLoadingVendors = true;
    this.adminService.getAllUsers().subscribe({
      next: (users) => {
        // We only want *active* vendors in our checklist
        this.allVendors = users.filter(user => 
          user.role === 'ROLE_VENDOR' && user.active
        );
        this.isLoadingVendors = false;
      },
      error: (err) => {
        // We show this error *inside* the modal
        this.modalErrorMessage = "Failed to load vendor list.";
        this.isLoadingVendors = false;
      }
    });
  }

  // --- Modal Control Methods ---

  openCreateModal(): void {
    this.resetRfqForm();
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
  }

  // --- Dynamic Form Methods ( "Plus Product" Logic) ---

  /**
   * Resets the form to its blank, default state.
   */
  private resetRfqForm(): void {
    this.rfqHeaderModel = {
      description: '', deliveryLocation: '', requiredDeliveryDate: '',
      factoryCode: '', bidExpiryDate: '', contactMobile: ''
    };
    this.rfqLineItems = []; // Start with an empty list
    this.addLineItem(); // Add the first blank line
    this.selectedVendors = {};
    this.modalSuccessMessage = null;
    this.modalErrorMessage = null;
  }

  /**
   * This is your "plus product" button.
   * It adds a new, blank product to the "rfqLineItems" array.
   */
  addLineItem(): void {
    this.rfqLineItems.push({
      productName: '',
      requiredQuantity: 1,
      unitOfMeasurement: 'pcs' // A good default
    });
  }

  /**
   * This removes a product from the list by its index (position).
   */
  removeLineItem(index: number): void {
    // Don't allow them to remove the *last* line item
    if (this.rfqLineItems.length > 1) {
      this.rfqLineItems.splice(index, 1);
    }
  }

  // --- "Create RFQ" Submit Method (The Big One) ---

  /**
   * This is called when the modal's "Submit" button is clicked.
   * It follows your plan *exactly*.
   */
  onRfqSubmit(): void {
    this.isSubmittingRfq = true;
    this.modalSuccessMessage = null;
    this.modalErrorMessage = null;

    // --- Step 1: Get the list of selected vendor IDs ---
    // This is the logic to convert our "checklist" object into a simple array
    const selectedVendorIds = Object.keys(this.selectedVendors)
      .filter(id => this.selectedVendors[Number(id)]) // Find all "true" (checked) ones
      .map(id => Number(id)); // Convert the key (string) to a number

    // --- Step 2: Simple Validation (as you requested) ---
    if (this.rfqLineItems.some(item => !item.productName)) {
      this.modalErrorMessage = "All products must have a name.";
      this.isSubmittingRfq = false;
      return;
    }
    if (selectedVendorIds.length === 0) {
      this.modalErrorMessage = "You must select at least one vendor.";
      this.isSubmittingRfq = false;
      return;
    }

    // --- Step 3: Build the final "Envelope" (RfqCreateRequestDto) ---
    const payload: RfqCreateRequestDto = {
      ...this.rfqHeaderModel, // This copies (description, deliveryLocation, etc.)
      lineItems: this.rfqLineItems, // This adds the product list
      vendorIds: selectedVendorIds // This adds the vendor ID list
    };
    
    // --- Step 4: Call the AdminService ---
    this.adminService.createRfq(payload).subscribe({
      next: (response) => {
        this.isSubmittingRfq = false;
        this.modalSuccessMessage = `Successfully created RFQ: ${response.rfqNumber}`;
        
        // Refresh the list of cards in the background
        this.loadRfqs(); 
        
        // Close the modal after 2 seconds
        setTimeout(() => this.closeModal(), 2000);
      },
      error: (err) => {
        this.isSubmittingRfq = false;
        this.modalErrorMessage = err.error?.message || "Failed to create RFQ.";
      }
    });
  }

  viewDetails(rfq: RfqListResponseDto): void {
  // We pass the 'rfq' object in the state so we don't need to fetch it again
  this.router.navigate(['/rfq', rfq.id], { state: { rfq: rfq } });
}

}