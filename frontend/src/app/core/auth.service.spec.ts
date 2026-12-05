import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { User } from '../models/user';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  const admin: User = { id: 1, name: 'Admin', email: 'admin@questlog.local', role: 'ADMIN' };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('stores the user after a successful login', () => {
    service.login('admin@questlog.local', 'admin123').subscribe();

    const req = http.expectOne('/api/auth/login');
    expect(req.request.method).toBe('POST');
    req.flush(admin);

    expect(service.currentUser()).toEqual(admin);
    expect(service.isAdmin()).toBeTrue();
  });

  it('returns null when the session is not logged in', () => {
    let result: User | null | undefined;
    service.loadCurrentUser().subscribe(user => (result = user));

    http.expectOne('/api/auth/me').flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(result).toBeNull();
    expect(service.currentUser()).toBeNull();
  });
});
