import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { PublicBidDto, Vendor, VendorRfqListItemDto } from '../vendor';


@Component({
  selector: 'app-vendor-bid-details',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './vendor-bid-details.html',
  styleUrls: ['./vendor-bid-details.scss']
})
export class VendorBidDetails implements OnInit {

  rfqId!: number;
  rfq: VendorRfqListItemDto | null = null;
  myBid: PublicBidDto | null = null;
  currentRank: number = 0;
  totalBids: number = 0;
  
  isLoading = true;
  errorMsg: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private vendorService: Vendor,
    private location: Location
  ) {}

  ngOnInit(): void {
    this.rfqId = Number(this.route.snapshot.paramMap.get('rfqId'));
    this.loadData();
   
    
  }

  loadData(): void {
    this.isLoading = true;

    // 1. Get RFQ Details (We find it from the Inbox list for now)
    this.vendorService.getVendorInbox().subscribe({
      next: (inbox) => {
        this.rfq = inbox.find(r => r.rfqId === this.rfqId) || null;

        
        if (this.rfq) {
          console.log(this.rfq);
          
          // 2. Get Bid Details & Rank
          this.loadBidRank();
        } else {
          this.errorMsg = "RFQ not found.";
          this.isLoading = false;
        }
      },
      error: (err) => {
        this.errorMsg = "Failed to load RFQ details.";
        this.isLoading = false;
      }
    });
  }

  loadBidRank(): void {
    this.vendorService.getRankedBids(this.rfqId).subscribe({
      next: (bids) => {
        this.totalBids = bids.length;
        console.log(bids);
        
        
        // Find my bid in the list
        // Since the list is sorted by price (asc), the index + 1 is the rank!
        const myBidIndex = bids.findIndex(b => b.isMine);
        
        if (myBidIndex !== -1) {
          this.myBid = bids[myBidIndex];
          this.currentRank = myBidIndex + 1;
        }
        
        this.isLoading = false;
      },
      error: (err) => {
        this.errorMsg = "Failed to load bid details.";
        this.isLoading = false;
      }
    });
  }

  goBack(): void {
    this.location.back();
  }
}