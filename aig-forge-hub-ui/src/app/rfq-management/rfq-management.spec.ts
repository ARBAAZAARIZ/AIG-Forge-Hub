import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RfqManagement } from './rfq-management';

describe('RfqManagement', () => {
  let component: RfqManagement;
  let fixture: ComponentFixture<RfqManagement>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RfqManagement]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RfqManagement);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
