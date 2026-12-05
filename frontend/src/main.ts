import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { provideAnimations } from '@angular/platform-browser/animations';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { AppComponent } from './app/app.component';
import { routes } from './app/app.routes';
import { apiInterceptor } from './app/core/api.interceptor';
bootstrapApplication(AppComponent,{providers:[provideRouter(routes),provideAnimations(),provideHttpClient(withInterceptors([apiInterceptor]))]}).catch((error:unknown)=>console.error(error));
