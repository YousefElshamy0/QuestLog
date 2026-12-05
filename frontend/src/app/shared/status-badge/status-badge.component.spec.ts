import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StatusBadgeComponent } from './status-badge.component';

describe('StatusBadgeComponent', () => {
  let fixture: ComponentFixture<StatusBadgeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [StatusBadgeComponent] }).compileComponents();
    fixture = TestBed.createComponent(StatusBadgeComponent);
  });

  it('shows a readable label for IN_PROGRESS', () => {
    fixture.componentRef.setInput('status', 'IN_PROGRESS');
    fixture.detectChanges();

    const badge: HTMLElement = fixture.nativeElement.querySelector('span');
    expect(badge.textContent).toBe('In Progress');
    expect(badge.classList).toContain('in-progress');
  });

  it('uses the done style for DONE', () => {
    fixture.componentRef.setInput('status', 'DONE');
    fixture.detectChanges();

    const badge: HTMLElement = fixture.nativeElement.querySelector('span');
    expect(badge.textContent).toBe('Done');
    expect(badge.classList).toContain('done');
  });
});
