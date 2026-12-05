import { TestBed } from '@angular/core/testing';
import { SummaryCardsComponent } from './summary-cards.component';

describe('SummaryCardsComponent', () => {
  function create(total: number, done: number) {
    const fixture = TestBed.createComponent(SummaryCardsComponent);
    fixture.componentRef.setInput('summary', { total, todo: total - done, inProgress: 0, done });
    fixture.detectChanges();
    return fixture.componentInstance;
  }

  it('rounds the percentage of done tasks', () => {
    expect(create(6, 1).percentDone()).toBe(17);
  });

  it('shows 0% when there are no tasks', () => {
    expect(create(0, 0).percentDone()).toBe(0);
  });
});
