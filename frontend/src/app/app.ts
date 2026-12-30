import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Affectation, AjoutSuivi, Contact, LoginResponse, Stage, Statistiques, Suivi } from './api.service';

@Component({
  selector: 'app-root',
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App implements OnInit {
  authenticated = false;
  currentUser: LoginResponse | null = null;
  loginRole: 'admin' | 'enseignant' | 'etudiant' = 'admin';
  loginIdentifiant = '';
  loginMotDePasse = '';

  section = 'dashboard';
  pageTitle = 'Tableau de bord';

  students: Contact[] = [];
  teachers: Contact[] = [];
  companies: Contact[] = [];
  stages: Stage[] = [];
  stats: Statistiques = { nombreStages: 0, avancementMoyen: 0, nombreStagesTermines: 0 };

  contactSearch = '';
  stageSearch = '';
  teacherId: number | null = null;
  studentId: number | null = null;
  teacherStages: Stage[] = [];
  selectedTeacherStage: Stage | null = null;
  teacherSuivis: Suivi[] = [];
  studentStage: Stage | null = null;
  studentSuivis: Suivi[] = [];

  modalTitle = '';
  modalType: 'contact' | 'stage' | 'suivi' | 'details' | null = null;
  contactType: 'etudiants' | 'enseignants' | 'entreprises' = 'etudiants';
  contactForm: Contact = { id: null, nom: '', email: '' };
  stageForm: Affectation = { etudiant: 0, enseignant: 0, entreprise: 0, sujet: '' };
  suiviForm: AjoutSuivi = { type: 'REUNION', date: null, texte: '', avancement: null };
  suiviRole: 'enseignant' | 'etudiant' = 'enseignant';
  suiviStageId: number | null = null;
  detailStage: Stage | null = null;
  detailSuivis: Suivi[] = [];

  notification: { type: 'success' | 'error'; message: string } | null = null;
  sidebarOpen = false;

  readonly teacherTypes = ['REUNION', 'OBSERVATION', 'RECOMMANDATION', 'ETAPE'];
  readonly studentTypes = ['AVANCEMENT', 'LIVRABLE'];

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    const saved = sessionStorage.getItem('gestion-stages-user');
    if (saved) {
      try {
        this.currentUser = JSON.parse(saved) as LoginResponse;
        this.authenticated = true;
        this.configureRoleView();
      } catch {
        sessionStorage.removeItem('gestion-stages-user');
      }
    }
    if (this.authenticated) void this.loadAll();
  }

  async login(): Promise<void> {
    if (!this.loginIdentifiant.trim() || !this.loginMotDePasse) {
      this.showError('L’identifiant et le mot de passe sont obligatoires.');
      return;
    }
    try {
      const user = await this.api.login(
        this.loginIdentifiant.trim(),
        this.loginMotDePasse,
        this.loginRole
      ).toPromise();
      if (!user) throw new Error('Réponse de connexion invalide.');
      this.currentUser = user;
      this.authenticated = true;
      sessionStorage.setItem('gestion-stages-user', JSON.stringify(user));
      this.configureRoleView();
      await this.loadAll();
      this.notify('Connexion réussie.');
    } catch (error) {
      this.showError(error);
    }
  }

  logout(): void {
    this.authenticated = false;
    this.currentUser = null;
    this.loginIdentifiant = '';
    this.loginMotDePasse = '';
    sessionStorage.removeItem('gestion-stages-user');
  }

  configureRoleView(): void {
    const role = this.currentUser?.role;
    if (role === 'enseignant') {
      this.teacherId = this.currentUser?.id ?? null;
      this.navigate('teacher-space', 'Espace enseignant');
    } else if (role === 'etudiant') {
      this.studentId = this.currentUser?.id ?? null;
      this.navigate('student-space', 'Espace étudiant');
    } else {
      this.navigate('dashboard', 'Tableau de bord');
    }
  }

  async loadAll(): Promise<void> {
    try {
      const [students, teachers, companies, stages, stats] = await Promise.all([
        this.api.getContacts('etudiants').toPromise(),
        this.api.getContacts('enseignants').toPromise(),
        this.api.getContacts('entreprises').toPromise(),
        this.api.getStages().toPromise(),
        this.api.getStatistics().toPromise()
      ]);
      this.students = students ?? [];
      this.teachers = teachers ?? [];
      this.companies = companies ?? [];
      this.stages = stages ?? [];
      this.stats = stats ?? { nombreStages: 0, avancementMoyen: 0, nombreStagesTermines: 0 };
      if (this.teacherId) await this.loadTeacherStages();
      if (this.studentId) await this.loadStudentStage();
    } catch (error) {
      this.showError(error);
    }
  }

  navigate(section: string, title: string): void {
    this.section = section;
    this.pageTitle = title;
    this.sidebarOpen = false;
  }

  get filteredStudents(): Contact[] {
    return this.filterContacts(this.students);
  }
  get filteredTeachers(): Contact[] {
    return this.filterContacts(this.teachers);
  }
  get filteredCompanies(): Contact[] {
    return this.filterContacts(this.companies);
  }
  get filteredStages(): Stage[] {
    const query = this.stageSearch.trim().toLowerCase();
    if (!query) return this.stages;
    return this.stages.filter(stage =>
      [stage.sujet, stage.etudiant?.nom, stage.enseignant?.nom, stage.entreprise?.nom]
        .some(value => value?.toLowerCase().includes(query))
    );
  }

  private filterContacts(contacts: Contact[]): Contact[] {
    const query = this.contactSearch.trim().toLowerCase();
    if (!query) return contacts;
    return contacts.filter(contact =>
      contact.nom.toLowerCase().includes(query) || contact.email.toLowerCase().includes(query)
    );
  }

  openContactModal(type: 'etudiants' | 'enseignants' | 'entreprises', contact?: Contact): void {
    this.modalType = 'contact';
    this.contactType = type;
    this.modalTitle = contact ? 'Modifier le contact' : 'Ajouter un contact';
    this.contactForm = contact ? { ...contact } : { id: null, nom: '', email: '' };
  }

  async saveContact(): Promise<void> {
    if (!this.contactForm.nom.trim() || !this.contactForm.email.trim()) {
      this.showError('Le nom et l’e-mail sont obligatoires.');
      return;
    }
    try {
      if (this.contactForm.id) {
        await this.api.updateContact(this.contactType, this.contactForm.id, this.contactForm).toPromise();
        this.notify('Contact modifié avec succès.');
      } else {
        await this.api.createContact(this.contactType, this.contactForm).toPromise();
        this.notify('Contact ajouté avec succès.');
      }
      this.closeModal();
      await this.loadAll();
    } catch (error) {
      this.showError(error);
    }
  }

  async deleteContact(type: 'etudiants' | 'enseignants' | 'entreprises', id: number): Promise<void> {
    if (!window.confirm('Voulez-vous vraiment supprimer ce contact ?')) return;
    try {
      await this.api.deleteContact(type, id).toPromise();
      this.notify('Contact supprimé avec succès.');
      await this.loadAll();
    } catch (error) {
      this.showError(error);
    }
  }

  openStageModal(stage?: Stage): void {
    this.modalType = 'stage';
    this.modalTitle = stage ? 'Modifier le stage' : 'Affecter un stage';
    this.stageForm = stage
      ? {
          etudiant: stage.etudiant.id ?? 0,
          enseignant: stage.enseignant.id ?? 0,
          entreprise: stage.entreprise.id ?? 0,
          sujet: stage.sujet
        }
      : { etudiant: 0, enseignant: 0, entreprise: 0, sujet: '' };
  }

  async saveStage(): Promise<void> {
    if (!this.stageForm.etudiant || !this.stageForm.enseignant || !this.stageForm.entreprise || !this.stageForm.sujet.trim()) {
      this.showError('Tous les identifiants et le sujet sont obligatoires.');
      return;
    }
    try {
      await this.api.affectStage(this.stageForm).toPromise();
      this.notify('Stage enregistré avec succès.');
      this.closeModal();
      await this.loadAll();
    } catch (error) {
      this.showError(error);
    }
  }

  async openStageDetails(stageId: number): Promise<void> {
    try {
      const [stage, suivis] = await Promise.all([
        this.api.getStage(stageId).toPromise(),
        this.api.getSuivis(stageId).toPromise()
      ]);
      this.detailStage = stage ?? null;
      this.detailSuivis = suivis ?? [];
      this.modalType = 'details';
      this.modalTitle = 'Détails du stage';
    } catch (error) {
      this.showError(error);
    }
  }

  async loadTeacherStages(): Promise<void> {
    if (!this.teacherId) return;
    try {
      this.selectedTeacherStage = null;
      this.teacherSuivis = [];
      this.teacherStages = await this.api.getTeacherStages(this.teacherId).toPromise() ?? [];
    } catch (error) {
      this.showError(error);
    }
  }

  async selectTeacherStage(stage: Stage): Promise<void> {
    this.selectedTeacherStage = stage;
    await this.loadTeacherSuivis();
  }

  async loadTeacherSuivis(): Promise<void> {
    if (!this.selectedTeacherStage) return;
    try {
      this.teacherSuivis = await this.api.getSuivis(this.selectedTeacherStage.id).toPromise() ?? [];
    } catch (error) {
      this.showError(error);
    }
  }

  openSuiviModal(role: 'enseignant' | 'etudiant', stageId: number): void {
    this.modalType = 'suivi';
    this.suiviRole = role;
    this.suiviStageId = stageId;
    this.modalTitle = 'Ajouter un suivi';
    this.suiviForm = {
      type: role === 'enseignant' ? 'REUNION' : 'AVANCEMENT',
      date: null,
      texte: '',
      avancement: null
    };
  }

  async saveSuivi(): Promise<void> {
    if (!this.suiviStageId || !this.suiviForm.texte.trim()) {
      this.showError('La description est obligatoire.');
      return;
    }
    if (this.suiviForm.type === 'AVANCEMENT' &&
        (this.suiviForm.avancement === null || this.suiviForm.avancement < 0 || this.suiviForm.avancement > 100)) {
      this.showError('L’avancement doit être compris entre 0 et 100.');
      return;
    }
    try {
      await this.api.addSuivi(this.suiviStageId, this.suiviRole, this.suiviForm).toPromise();
      this.notify('Suivi ajouté avec succès.');
      this.closeModal();
      await this.loadAll();
    } catch (error) {
      this.showError(error);
    }
  }

  async validateSuivi(suivi: Suivi): Promise<void> {
    if (!this.selectedTeacherStage) return;
    try {
      await this.api.validateSuivi(this.selectedTeacherStage.id, suivi.id).toPromise();
      this.notify('Étape validée avec succès.');
      await this.loadTeacherSuivis();
      await this.loadAll();
    } catch (error) {
      this.showError(error);
    }
  }

  async deleteSuivi(suivi: Suivi): Promise<void> {
    if (!this.selectedTeacherStage || !window.confirm('Voulez-vous supprimer ce suivi ?')) return;
    try {
      await this.api.deleteSuivi(this.selectedTeacherStage.id, suivi.id).toPromise();
      this.notify('Suivi supprimé avec succès.');
      await this.loadTeacherSuivis();
      await this.loadAll();
    } catch (error) {
      this.showError(error);
    }
  }

  async loadStudentStage(): Promise<void> {
    if (!this.studentId) {
      this.studentStage = null;
      this.studentSuivis = [];
      return;
    }
    try {
      this.studentStage = await this.api.getStudentStage(this.studentId).toPromise() ?? null;
      if (this.studentStage) {
        this.studentSuivis = await this.api.getSuivis(this.studentStage.id).toPromise() ?? [];
      }
    } catch (error) {
      this.studentStage = null;
      this.studentSuivis = [];
      this.showError(error);
    }
  }

  closeModal(): void {
    this.modalType = null;
  }

  notify(message: string): void {
    this.notification = { type: 'success', message };
    window.setTimeout(() => this.notification = null, 4200);
  }

  showError(error: unknown): void {
    const message = error instanceof Error ? error.message : 'Une erreur est survenue.';
    this.notification = { type: 'error', message };
    window.setTimeout(() => this.notification = null, 5200);
  }

  chartHeight(value: number): number {
    const maximum = Math.max(...this.stages.map(stage => stage.avancement), 100);
    return Math.max(12, Math.round((value / maximum) * 170));
  }

  distribution(label: '0-25' | '26-50' | '51-75' | '76-100'): number {
    return this.stages.filter(stage => {
      if (label === '0-25') return stage.avancement <= 25;
      if (label === '26-50') return stage.avancement >= 26 && stage.avancement <= 50;
      if (label === '51-75') return stage.avancement >= 51 && stage.avancement <= 75;
      return stage.avancement >= 76;
    }).length;
  }
}
