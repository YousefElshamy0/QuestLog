import { TestBed, fakeAsync, tick } from '@angular/core/testing';
import { ToastService } from './toast.service';

describe('ToastService', () => {
  let service: ToastService;

  beforeEach(() => {
    service = TestBed.inject(ToastService);
  });

  it('shows a toast and hides it after 3 seconds', fakeAsync(() => {
    service.success('Task deleted');
    expect(service.toasts().map(t => t.message)).toEqual(['Task deleted']);

    tick(3000);
    expect(service.toasts()).toEqual([]);
  }));

  it('keeps at most 3 toasts on screen', fakeAsync(() => {
    ['a', 'b', 'c', 'd'].forEach(message => service.error(message));
    expect(service.toasts().map(t => t.message)).toEqual(['b', 'c', 'd']);
    tick(3000);
  }));
});
