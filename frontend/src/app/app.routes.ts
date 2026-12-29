import { Routes } from '@angular/router';

import { CreateRequestComponent } from './features/create-request/create-request.component';
import { NumberLookupComponent } from './features/number-lookup/number-lookup.component';
import { RequestsComponent } from './features/requests/requests.component';

export const routes: Routes = [
  { path: '', redirectTo: 'requests', pathMatch: 'full' },
  { path: 'requests', component: RequestsComponent },
  { path: 'requests/new', component: CreateRequestComponent },
  { path: 'lookup', component: NumberLookupComponent },
  { path: 'create', redirectTo: 'requests/new', pathMatch: 'full' },
  { path: 'numbers', redirectTo: 'lookup', pathMatch: 'full' },
  { path: '**', redirectTo: 'requests' }
];
