import { ComponentFixture, TestBed } from '@angular/core/testing';

import { VendorBidDetails } from './vendor-bid-details';

describe('VendorBidDetails', () => {
  let component: VendorBidDetails;
  let fixture: ComponentFixture<VendorBidDetails>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [VendorBidDetails]
    })
    .compileComponents();

    fixture = TestBed.createComponent(VendorBidDetails);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
