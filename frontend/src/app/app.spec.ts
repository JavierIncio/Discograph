import { TestBed } from '@angular/core/testing';
import { App } from './app';
import { PingService } from './core/api/ping.service';
import { of } from 'rxjs';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        {
          provide: PingService,
          useValue: {
            ping: () =>
              of({
                status: 'OK',
                application: 'discograph',
                timestamp: new Date().toISOString(),
              }),
          },
        },
      ],
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should render the backend status', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('discograph');
  });
});
