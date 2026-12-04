import { Injectable } from '@angular/core'; 
import { HttpClient, HttpParams } from '@angular/common/http'; 
import { Observable } from 'rxjs'; 
import { ApiErrorResponse, CreateEntryRequest, Entry, UpdateEntryRequest } from '../models/entry.model';
@Injectable({ providedIn: 'root' }) 
export class EntryService {
     private readonly apiUrl = 'http://localhost:8080/entries'; 
     constructor(private http: HttpClient) { } getEntries(machineId: string, date: string): Observable<Entry[]>
      { const params = new HttpParams().set('machineId', machineId).set('date', date); 
        return this.http.get<Entry[]>(this.apiUrl, { params }); } 
        createEntry(body: CreateEntryRequest): Observable<Entry> { 
            return this.http.post<Entry>(this.apiUrl, body);

         }
          updateEntry(id: string, body: UpdateEntryRequest): Observable<Entry>
           { 
            return this.http.put<Entry>(`${this.apiUrl}/${encodeURIComponent(id)}`, body);
         }
          deleteEntry(id: string): Observable<void> {
             return this.http.delete<void>(`${this.apiUrl}/${encodeURIComponent(id)}`); } 
            }
