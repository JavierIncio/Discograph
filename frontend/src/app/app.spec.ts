import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';
import { ArtistService } from './features/artists/artist.service';
import { of } from 'rxjs';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideRouter(routes),
        {
          provide: ArtistService,
          useValue: {
            list: () =>
              of({
                content: [
                  {
                    id: 1,
                    name: 'Pink Floyd',
                    sortName: 'Pink Floyd',
                    artistType: 'GROUP',
                    beginDate: '1965-01-01',
                    endDate: null,
                    countryCode: 'GB',
                  },
                ],
                page: 0,
                size: 50,
                totalElements: 1,
                totalPages: 1,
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

  it('should render the artists page', async () => {
    const fixture = TestBed.createComponent(App);
    await TestBed.inject(Router).navigateByUrl('/artists');
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Artistas');
    expect(text).toContain('Pink Floyd');
  });
});
