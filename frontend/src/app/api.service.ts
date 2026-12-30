import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, catchError, throwError } from 'rxjs';

export interface Contact {
  id: number | null;
  nom: string;
  email: string;
  motDePasse?: string;
}

export interface Stage {
  id: number;
  sujet: string;
  avancement: number;
  etudiant: Contact;
  enseignant: Contact;
  entreprise: Contact;
}

export interface Affectation {
  etudiant: number;
  enseignant: number;
  entreprise: number;
  sujet: string;
}

export type TypeSuivi =
  | 'REUNION' | 'OBSERVATION' | 'RECOMMANDATION'
  | 'ETAPE' | 'AVANCEMENT' | 'LIVRABLE';

export interface Suivi {
  id: number;
  type: TypeSuivi;
  date: string | null;
  texte: string;
  valide: boolean;
}

export interface AjoutSuivi {
  type: TypeSuivi;
  date: string | null;
  texte: string;
  avancement: number | null;
}

export interface Statistiques {
  nombreStages: number;
  avancementMoyen: number;
  nombreStagesTermines: number;
}

export interface LoginResponse {
  role: 'admin' | 'enseignant' | 'etudiant';
  nom: string;
  identifiant: string;
  id: number | null;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly apiRoot = '/api';

  constructor(private http: HttpClient) {}

  login(identifiant: string, motDePasse: string, role: 'admin' | 'enseignant' | 'etudiant'): Observable<LoginResponse> {
    return this.request<LoginResponse>(this.http.post<LoginResponse>(
      `${this.apiRoot}/auth/login`,
      { identifiant, motDePasse, role }
    ));
  }

  getContacts(type: 'etudiants' | 'enseignants' | 'entreprises'): Observable<Contact[]> {
    return this.request<Contact[]>(this.http.get<Contact[]>(`${this.apiRoot}/${type}`));
  }
  createContact(type: 'etudiants' | 'enseignants' | 'entreprises', contact: Contact): Observable<void> {
    return this.request<void>(this.http.post<void>(`${this.apiRoot}/${type}`, contact));
  }
  updateContact(type: 'etudiants' | 'enseignants' | 'entreprises', id: number, contact: Contact): Observable<void> {
    return this.request<void>(this.http.put<void>(`${this.apiRoot}/${type}/${id}`, contact));
  }
  deleteContact(type: 'etudiants' | 'enseignants' | 'entreprises', id: number): Observable<void> {
    return this.request<void>(this.http.delete<void>(`${this.apiRoot}/${type}/${id}`));
  }

  getStages(): Observable<Stage[]> {
    return this.request<Stage[]>(this.http.get<Stage[]>(`${this.apiRoot}/stages`));
  }
  getStage(id: number): Observable<Stage> {
    return this.request<Stage>(this.http.get<Stage>(`${this.apiRoot}/stages/${id}`));
  }
  getTeacherStages(id: number): Observable<Stage[]> {
    return this.request<Stage[]>(this.http.get<Stage[]>(`${this.apiRoot}/enseignants/${id}/stages`));
  }
  getStudentStage(id: number): Observable<Stage> {
    return this.request<Stage>(this.http.get<Stage>(`${this.apiRoot}/etudiants/${id}/stage`));
  }
  affectStage(affectation: Affectation): Observable<void> {
    return this.request<void>(this.http.post<void>(`${this.apiRoot}/stages`, affectation));
  }
  getStatistics(): Observable<Statistiques> {
    return this.request<Statistiques>(this.http.get<Statistiques>(`${this.apiRoot}/statistiques`));
  }

  getSuivis(stageId: number): Observable<Suivi[]> {
    return this.request<Suivi[]>(this.http.get<Suivi[]>(`${this.apiRoot}/stages/${stageId}/suivis`));
  }
  addSuivi(stageId: number, role: 'enseignant' | 'etudiant', suivi: AjoutSuivi): Observable<void> {
    return this.request<void>(this.http.post<void>(
      `${this.apiRoot}/stages/${stageId}/suivis?role=${encodeURIComponent(role)}`,
      suivi
    ));
  }
  validateSuivi(stageId: number, suiviId: number): Observable<void> {
    return this.request<void>(this.http.put<void>(
      `${this.apiRoot}/stages/${stageId}/suivis/${suiviId}/validation?role=enseignant`,
      {}
    ));
  }
  deleteSuivi(stageId: number, suiviId: number): Observable<void> {
    return this.request<void>(this.http.delete<void>(
      `${this.apiRoot}/stages/${stageId}/suivis/${suiviId}?role=enseignant`
    ));
  }

  private request<T>(observable: Observable<T>): Observable<T> {
    return observable.pipe(catchError((error: HttpErrorResponse) => {
      const problem = error.error;
      let message = `Erreur HTTP ${error.status}`;
      if (problem?.champs) {
        message = Object.entries(problem.champs)
          .map(([field, detail]) => `${field}: ${detail}`)
          .join(' — ');
      } else if (problem?.detail) {
        message = problem.detail;
      }
      return throwError(() => new Error(message));
    }));
  }
}
