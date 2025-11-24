import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LiveBids } from './live-bids';

describe('LiveBids', () => {
  let component: LiveBids;
  let fixture: ComponentFixture<LiveBids>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LiveBids]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LiveBids);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
