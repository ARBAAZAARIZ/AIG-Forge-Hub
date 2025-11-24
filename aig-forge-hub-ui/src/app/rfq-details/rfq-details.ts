import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { Admin, VendorBidDto, UserResponse } from '../admin';

@Component({
  selector: 'app-rfq-details',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './rfq-details.html',
  styleUrls: ['./rfq-details.scss']
})
export class RfqDetails implements OnInit {

  rfqId!: number;
  // We get the RFQ details from the previous page's "state" to save an API call
  rfqDetails: any = null; 
  
  bids: VendorBidDto[] = [];
  isLoading = true;
  awardMessage: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private adminService: Admin,
    private location: Location
  ) {
    // 1. Get the RFQ object passed from the previous page
    const nav = this.router.getCurrentNavigation();
    if (nav?.extras.state) {
      this.rfqDetails = nav.extras.state['rfq'];
    }
  }

  ngOnInit(): void {
    this.rfqId = Number(this.route.snapshot.paramMap.get('id'));
    
    if (!this.rfqDetails) {
      // Fallback if page is refreshed (state is lost)
      // For now, we redirect back to list because we didn't build getRfqById API yet
      alert("Please select an RFQ from the list.");
      this.router.navigate(['/rfqs']);
      return;
    }

    this.loadData();
  }

  loadData(): void {
    this.isLoading = true;
    
    // We need two things: 1. The Bids, 2. The Users (to map names)
    // We can just call them one by one.
    
    this.adminService.getAllUsers().subscribe(users => {
      this.adminService.getBidsForRfq(this.rfqId).subscribe(bids => {
        
        // Map the Vendor ID to a Real Name
        this.bids = bids.map(bid => {
          const vendor = users.find(u => u.id === bid.vendorId);
          return {
            ...bid,
            vendorName: vendor ? vendor.fullName : 'Unknown Vendor'
          };
        });
        
        this.isLoading = false;
      });
    });
  }

  goBack(): void {
    this.location.back();
  }

  onAward(bid: VendorBidDto): void {
    if (!confirm(`Are you sure you want to award this contract to ${bid.vendorName} for $${bid.bidAmount}?`)) {
      return;
    }

    this.isLoading = true;
    this.adminService.awardRfq(this.rfqId, bid.id).subscribe({
      next: (msg) => {
        this.awardMessage = "Contract Awarded Successfully!";
        this.rfqDetails.status = 'AWARDED'; // Update local UI
        this.loadData(); // Reload bids to see status changes
      },
      error: (err) => {
        console.error(err);
        alert("Failed to award contract.");
        this.isLoading = false;
      }
    });
  }
}