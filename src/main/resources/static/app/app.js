import { api } from './api.js';

const state = {
  students: [],
  teachers: [],
  companies: [],
  stages: [],
  selectedTeacherStageId: null
};

const pageTitles = {
  dashboard: 'Tableau de bord',
  etudiants: 'Gestion des étudiants',
  enseignants: 'Gestion des enseignants',
  entreprises: 'Gestion des entreprises',
  stages: 'Gestion des stages',
  enseignant: 'Espace enseignant',
  etudiant: 'Espace étudiant'
};

function element(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}

function setText(id, text) {
  const node = document.getElementById(id);
  if (node) node.textContent = text;
}

function showToast(message, type = 'success') {
  const container = document.getElementById('toastContainer');
  const toast = element('div', `toast ${type === 'error' ? 'error' : type === 'warning' ? 'warning' : ''}`, message);
  container.appendChild(toast);
  setTimeout(() => toast.remove(), 4200);
}

function openModal(title, html) {
  setText('modalTitle', title);
  document.getElementById('modalBody').innerHTML = html;
  document.getElementById('modalBackdrop').hidden = false;
}

function closeModal() {
  document.getElementById('modalBackdrop').hidden = true;
  document.getElementById('modalBody').replaceChildren();
}

async function handleRequest(action, successMessage) {
  try {
    await action();
    if (successMessage) showToast(successMessage);
  } catch (error) {
    showToast(error.message, 'error');
  }
}

function formatDate(value) {
  if (!value) return 'Sans date';
  const date = new Date(`${value}T00:00:00`);
  if (Number.isNaN(date.getTime())) return value;
  return new Intl.DateTimeFormat('fr-FR').format(date);
}

function progressMarkup(value) {
  const safeValue = Math.max(0, Math.min(100, Number(value) || 0));
  const doneClass = safeValue === 100 ? ' done' : '';
  return `<div class="progress"><div class="progress-track"><div class="progress-fill${doneClass}" style="width:${safeValue}%"></div></div><strong>${safeValue}%</strong></div>`;
}

async function loadAllData() {
  try {
    const [students, teachers, companies, stages, stats] = await Promise.all([
      api.getContacts('etudiants'),
      api.getContacts('enseignants'),
      api.getContacts('entreprises'),
      api.getStages(),
      api.getStatistics()
    ]);
    state.students = students;
    state.teachers = teachers;
    state.companies = companies;
    state.stages = stages;
    renderDashboard(stats);
    renderContacts();
    renderStages();
    populateSelectors();
  } catch (error) {
    showToast(error.message, 'error');
  }
}

function renderDashboard(stats) {
  setText('statStages', stats.nombreStages);
  setText('statProgress', `${stats.avancementMoyen}%`);
  setText('statDone', stats.nombreStagesTermines);
  setText('statStudents', state.students.length);

  const summary = document.getElementById('contactSummary');
  summary.replaceChildren();
  [
    ['Étudiants', state.students.length],
    ['Enseignants', state.teachers.length],
    ['Entreprises', state.companies.length]
  ].forEach(([label, value]) => {
    const row = element('div', 'mini-row');
    row.append(element('span', '', label), element('strong', '', String(value)));
    summary.appendChild(row);
  });

  const chart = document.getElementById('progressChart');
  chart.replaceChildren();
  const groups = [
    ['0-25', stage => stage.avancement >= 0 && stage.avancement <= 25],
    ['26-50', stage => stage.avancement >= 26 && stage.avancement <= 50],
    ['51-75', stage => stage.avancement >= 51 && stage.avancement <= 75],
    ['76-100', stage => stage.avancement >= 76 && stage.avancement <= 100]
  ];
  const counts = groups.map(([, predicate]) => state.stages.filter(predicate).length);
  const max = Math.max(...counts, 1);
  groups.forEach(([label], index) => {
    const column = element('div', 'chart-column');
    const bar = element('div', 'chart-bar');
    bar.style.height = `${Math.max(8, counts[index] / max * 165)}px`;
    bar.appendChild(element('span', '', String(counts[index])));
    column.append(bar, element('span', 'chart-label', label));
    chart.appendChild(column);
  });

  const dashboardStages = document.getElementById('dashboardStages');
  dashboardStages.replaceChildren();
  state.stages.slice(0, 8).forEach(stage => {
    const row = document.createElement('tr');
    row.append(
      td(stage.etudiant?.nom),
      td(stage.sujet),
      td(stage.entreprise?.nom),
      tdHtml(progressMarkup(stage.avancement))
    );
    dashboardStages.appendChild(row);
  });
  if (!state.stages.length) dashboardStages.appendChild(emptyRow(4, 'Aucun stage enregistré'));
}

function td(text) {
  const cell = document.createElement('td');
  cell.textContent = text ?? '—';
  return cell;
}

function tdHtml(html) {
  const cell = document.createElement('td');
  cell.innerHTML = html;
  return cell;
}

function emptyRow(columnCount, message) {
  const row = document.createElement('tr');
  const cell = document.createElement('td');
  cell.colSpan = columnCount;
  cell.className = 'empty';
  cell.textContent = message;
  row.appendChild(cell);
  return row;
}

function renderContacts() {
  renderContactTable('studentTable', state.students, 'etudiants');
  renderContactTable('teacherTable', state.teachers, 'enseignants');
  renderContactTable('companyTable', state.companies, 'entreprises');
}

function renderContactTable(tableId, contacts, type) {
  const table = document.getElementById(tableId);
  table.replaceChildren();
  contacts.forEach(contact => {
    const row = document.createElement('tr');
    row.append(td(contact.id), td(contact.nom), td(contact.email));
    const actions = document.createElement('td');
    actions.className = 'actions';
    const edit = element('button', 'btn secondary', 'Modifier');
    edit.dataset.editContact = type;
    edit.dataset.id = contact.id;
    const remove = element('button', 'btn danger', 'Supprimer');
    remove.dataset.deleteContact = type;
    remove.dataset.id = contact.id;
    actions.append(edit, remove);
    row.appendChild(actions);
    table.appendChild(row);
  });
  if (!contacts.length) table.appendChild(emptyRow(4, 'Aucun résultat'));
}

function renderStages() {
  const table = document.getElementById('stageTable');
  table.replaceChildren();
  state.stages.forEach(stage => {
    const row = document.createElement('tr');
    row.append(
      td(stage.id),
      td(stage.etudiant?.nom),
      td(stage.entreprise?.nom),
      td(stage.enseignant?.nom),
      td(stage.sujet),
      tdHtml(progressMarkup(stage.avancement))
    );
    const actions = document.createElement('td');
    actions.className = 'actions';
    const details = element('button', 'btn secondary', 'Détails');
    details.dataset.stageDetails = stage.id;
    const edit = element('button', 'btn primary', 'Modifier');
    edit.dataset.editStage = stage.id;
    actions.append(details, edit);
    row.appendChild(actions);
    table.appendChild(row);
  });
  if (!state.stages.length) table.appendChild(emptyRow(7, 'Aucun stage enregistré'));
}

function populateSelectors() {
  populateSelect('teacherSelect', state.teachers, 'Choisir un enseignant');
  populateSelect('studentSelect', state.students, 'Choisir un étudiant');
}

function populateSelect(selectId, contacts, placeholder) {
  const select = document.getElementById(selectId);
  const previous = select.value;
  select.replaceChildren();
  select.appendChild(new Option(placeholder, ''));
  contacts.forEach(contact => select.appendChild(new Option(contact.nom, String(contact.id))));
  if (previous && contacts.some(contact => String(contact.id) === previous)) select.value = previous;
}

function openContactModal(type, contact = null) {
  const titles = {etudiants: 'étudiant', enseignants: 'enseignant', entreprises: 'entreprise'};
  openModal(`${contact ? 'Modifier' : 'Ajouter'} un ${titles[type]}`, `
    <form class="form" id="contactForm" novalidate>
      <div class="form-row"><label for="contactName">Nom</label><input id="contactName" name="nom" required maxlength="255"></div>
      <div class="form-row"><label for="contactEmail">Email</label><input id="contactEmail" name="email" type="email" required></div>
      <div class="form-actions"><button type="button" class="btn secondary" data-close-modal>Annuler</button><button type="submit" class="btn primary">Enregistrer</button></div>
    </form>
  `);
  if (contact) {
    document.getElementById('contactName').value = contact.nom;
    document.getElementById('contactEmail').value = contact.email;
  }
  document.getElementById('contactForm').addEventListener('submit', async event => {
    event.preventDefault();
    const form = event.currentTarget;
    if (!form.reportValidity()) return;
    const payload = {id: contact?.id ?? null, nom: form.elements.nom.value.trim(), email: form.elements.email.value.trim()};
    await handleRequest(async () => {
      if (contact) await api.updateContact(type, contact.id, payload);
      else await api.createContact(type, payload);
      closeModal();
      await loadAllData();
    }, contact ? 'Contact modifié avec succès.' : 'Contact ajouté avec succès.');
  });
}

async function openStageModal(stage = null) {
  try {
    const [students, teachers, companies] = await Promise.all([
      api.getContacts('etudiants'),
      api.getContacts('enseignants'),
      api.getContacts('entreprises')
    ]);
    openModal(stage ? 'Modifier le stage' : 'Affecter un stage', `
      <form class="form" id="stageForm" novalidate>
        <div class="form-row"><label for="stageStudent">Étudiant</label><select id="stageStudent" required></select></div>
        <div class="form-row"><label for="stageTeacher">Enseignant</label><select id="stageTeacher" required></select></div>
        <div class="form-row"><label for="stageCompany">Entreprise</label><select id="stageCompany" required></select></div>
        <div class="form-row"><label for="stageSubject">Sujet</label><input id="stageSubject" required maxlength="255"></div>
        <div class="form-actions"><button type="button" class="btn secondary" data-close-modal>Annuler</button><button type="submit" class="btn primary">Enregistrer</button></div>
      </form>
    `);
    fillSelectOptions('stageStudent', students);
    fillSelectOptions('stageTeacher', teachers);
    fillSelectOptions('stageCompany', companies);
    if (stage) {
      document.getElementById('stageStudent').value = String(stage.etudiant.id);
      document.getElementById('stageTeacher').value = String(stage.enseignant.id);
      document.getElementById('stageCompany').value = String(stage.entreprise.id);
      document.getElementById('stageSubject').value = stage.sujet;
    }
    document.getElementById('stageForm').addEventListener('submit', async event => {
      event.preventDefault();
      const form = event.currentTarget;
      if (!form.reportValidity()) return;
      const payload = {
        etudiant: Number(document.getElementById('stageStudent').value),
        enseignant: Number(document.getElementById('stageTeacher').value),
        entreprise: Number(document.getElementById('stageCompany').value),
        sujet: document.getElementById('stageSubject').value.trim()
      };
      await handleRequest(async () => {
        await api.affectStage(payload);
        closeModal();
        await loadAllData();
      }, stage ? 'Stage actualisé avec succès.' : 'Stage affecté avec succès.');
    });
  } catch (error) {
    showToast(error.message, 'error');
  }
}

function fillSelectOptions(selectId, contacts) {
  const select = document.getElementById(selectId);
  select.replaceChildren();
  select.appendChild(new Option('Sélectionner...', ''));
  contacts.forEach(contact => select.appendChild(new Option(contact.nom, String(contact.id))));
}

async function openStageDetails(stageId) {
  try {
    const [stage, suivis] = await Promise.all([
      api.getStage(stageId),
      api.getSuivis(stageId)
    ]);
    openModal(`Détails du stage n°${stage.id}`, `
      <div class="form">
        <div class="mini-list">
          <div class="mini-row"><span>Étudiant</span><strong id="detailStudent"></strong></div>
          <div class="mini-row"><span>Enseignant</span><strong id="detailTeacher"></strong></div>
          <div class="mini-row"><span>Entreprise</span><strong id="detailCompany"></strong></div>
          <div class="mini-row"><span>Sujet</span><strong id="detailSubject"></strong></div>
        </div>
        <div id="detailProgress"></div>
        <h3>Historique des suivis</h3>
        <div class="timeline" id="detailHistory"></div>
        <div class="form-actions"><button type="button" class="btn secondary" data-close-modal>Fermer</button></div>
      </div>
    `);
    setText('detailStudent', stage.etudiant?.nom);
    setText('detailTeacher', stage.enseignant?.nom);
    setText('detailCompany', stage.entreprise?.nom);
    setText('detailSubject', stage.sujet);
    document.getElementById('detailProgress').innerHTML = progressMarkup(stage.avancement);
    renderTimeline('detailHistory', suivis);
  } catch (error) {
    showToast(error.message, 'error');
  }
}

function renderTimeline(containerId, suivis, options = {}) {
  const container = document.getElementById(containerId);
  container.replaceChildren();
  if (!suivis.length) {
    container.appendChild(element('p', 'empty', 'Aucun suivi enregistré.'));
    return;
  }
  suivis.forEach(suivi => {
    const item = element('article', `timeline-item ${suivi.valide ? 'validated' : ''}`);
    const header = element('div', 'timeline-item-header');
    const title = element('h3', '', suivi.type);
    const status = element('span', `badge ${suivi.valide ? 'validated' : ''}`, suivi.valide ? 'Validé' : 'En attente');
    header.append(title, status);
    item.append(header);
    item.appendChild(element('p', '', suivi.texte));
    item.appendChild(element('span', 'badge', formatDate(suivi.date)));
    if (options.stageId && options.teacherActions) {
      const actions = element('div', 'timeline-actions');
      if (suivi.type === 'ETAPE' && !suivi.valide) {
        const validate = element('button', 'btn success', 'Valider');
        validate.dataset.validateSuivi = suivi.id;
        actions.appendChild(validate);
      }
      const remove = element('button', 'btn danger', 'Supprimer');
      remove.dataset.deleteSuivi = suivi.id;
      actions.appendChild(remove);
      item.appendChild(actions);
    }
    container.appendChild(item);
  });
}

function openSuiviModal(stageId, role) {
  const teacherTypes = ['REUNION', 'OBSERVATION', 'RECOMMANDATION', 'ETAPE'];
  const studentTypes = ['AVANCEMENT', 'LIVRABLE'];
  const types = role === 'enseignant' ? teacherTypes : studentTypes;
  openModal(role === 'enseignant' ? 'Ajouter un suivi enseignant' : 'Ajouter une déclaration étudiant', `
    <form class="form" id="suiviForm" novalidate>
      <div class="form-row"><label for="suiviType">Type</label><select id="suiviType" required></select></div>
      <div class="form-row"><label for="suiviDate">Date</label><input id="suiviDate" type="date"></div>
      <div class="form-row"><label for="suiviText">Description</label><textarea id="suiviText" required maxlength="1000"></textarea></div>
      <div class="form-row" id="avancementRow" hidden><label for="suiviProgress">Avancement (0 à 100)</label><input id="suiviProgress" type="number" min="0" max="100"></div>
      <div class="form-actions"><button type="button" class="btn secondary" data-close-modal>Annuler</button><button type="submit" class="btn primary">Ajouter</button></div>
    </form>
  `);
  const typeSelect = document.getElementById('suiviType');
  types.forEach(type => typeSelect.appendChild(new Option(type, type)));
  const avancementRow = document.getElementById('avancementRow');
  const avancementInput = document.getElementById('suiviProgress');
  function updateAvancementVisibility() {
    const isProgress = typeSelect.value === 'AVANCEMENT';
    avancementRow.hidden = !isProgress;
    avancementInput.required = isProgress;
  }
  typeSelect.addEventListener('change', updateAvancementVisibility);
  updateAvancementVisibility();

  document.getElementById('suiviForm').addEventListener('submit', async event => {
    event.preventDefault();
    const form = event.currentTarget;
    if (!form.reportValidity()) return;
    const type = typeSelect.value;
    const payload = {
      type,
      date: document.getElementById('suiviDate').value || null,
      texte: document.getElementById('suiviText').value.trim(),
      avancement: type === 'AVANCEMENT' ? Number(avancementInput.value) : null
    };
    await handleRequest(async () => {
      await api.addSuivi(stageId, role, payload);
      closeModal();
      if (role === 'enseignant') await loadTeacherWorkspace();
      if (role === 'etudiant') await loadStudentWorkspace();
      await loadAllData();
    }, 'Suivi ajouté avec succès.');
  });
}

async function loadTeacherWorkspace() {
  const teacherId = document.getElementById('teacherSelect').value;
  const table = document.getElementById('teacherStudents');
  table.replaceChildren();
  document.getElementById('teacherHistoryPanel').hidden = true;
  state.selectedTeacherStageId = null;
  document.getElementById('addTeacherFollowUp').disabled = true;
  if (!teacherId) {
    table.appendChild(emptyRow(4, 'Sélectionnez un enseignant.'));
    return;
  }
  try {
    const stages = await api.getTeacherStages(Number(teacherId));
    stages.forEach(stage => {
      const row = document.createElement('tr');
      row.append(td(stage.etudiant?.nom), td(stage.sujet), tdHtml(progressMarkup(stage.avancement)));
      const actionCell = document.createElement('td');
      const view = element('button', 'btn secondary', 'Voir les suivis');
      view.dataset.teacherStage = stage.id;
      actionCell.appendChild(view);
      row.appendChild(actionCell);
      table.appendChild(row);
    });
    if (!stages.length) table.appendChild(emptyRow(4, 'Aucun étudiant affecté.'));
  } catch (error) {
    showToast(error.message, 'error');
  }
}

async function loadTeacherHistory(stageId) {
  state.selectedTeacherStageId = stageId;
  document.getElementById('addTeacherFollowUp').disabled = false;
  try {
    const [stage, suivis] = await Promise.all([
      api.getStage(stageId),
      api.getSuivis(stageId)
    ]);
    setText('teacherHistoryTitle', `Suivis de ${stage.etudiant?.nom ?? 'l’étudiant'}`);
    document.getElementById('teacherHistoryPanel').hidden = false;
    renderTimeline('teacherHistory', suivis, {stageId, teacherActions: true});
  } catch (error) {
    showToast(error.message, 'error');
  }
}

async function loadStudentWorkspace() {
  const studentId = document.getElementById('studentSelect').value;
  const workspace = document.getElementById('studentWorkspace');
  workspace.replaceChildren();
  if (!studentId) {
    const panel = element('article', 'panel');
    panel.appendChild(element('p', 'empty', 'Sélectionnez un étudiant pour consulter son stage.'));
    workspace.appendChild(panel);
    return;
  }
  try {
    const stage = await api.getStudentStage(Number(studentId));
    const suivis = await api.getSuivis(stage.id);
    const panel = element('article', 'panel');
    panel.innerHTML = `
      <div class="panel-header"><div><p class="eyebrow">Mon stage</p><h2 id="studentStageTitle"></h2></div><button class="btn primary" id="studentAddSuivi">+ Ajouter une déclaration</button></div>
      <div class="mini-list">
        <div class="mini-row"><span>Encadrant</span><strong id="studentTeacher"></strong></div>
        <div class="mini-row"><span>Entreprise</span><strong id="studentCompany"></strong></div>
        <div class="mini-row"><span>Avancement</span><strong id="studentProgress"></strong></div>
      </div>
      <h3>Observations et recommandations</h3>
      <div class="timeline" id="studentHistory"></div>
    `;
    setText('studentStageTitle', stage.sujet);
    setText('studentTeacher', stage.enseignant?.nom);
    setText('studentCompany', stage.entreprise?.nom);
    setText('studentProgress', `${stage.avancement}%`);
    const relevant = suivis.filter(suivi =>
      ['OBSERVATION', 'RECOMMANDATION', 'AVANCEMENT', 'LIVRABLE', 'ETAPE', 'REUNION'].includes(suivi.type)
    );
    renderTimeline('studentHistory', relevant);
    document.getElementById('studentAddSuivi').addEventListener('click', () => openSuiviModal(stage.id, 'etudiant'));
    workspace.appendChild(panel);
  } catch (error) {
    if (error.message.includes('introuvable')) {
      const panel = element('article', 'panel');
      panel.appendChild(element('p', 'empty', 'Cet étudiant ne possède pas encore de stage.'));
      workspace.appendChild(panel);
    } else {
      showToast(error.message, 'error');
    }
  }
}

function applySearch(inputId, tableId, columns) {
  const input = document.getElementById(inputId);
  input.addEventListener('input', () => {
    const query = input.value.trim().toLocaleLowerCase('fr');
    document.querySelectorAll(`#${tableId} tr`).forEach(row => {
      row.hidden = query ? !columns(row).toLocaleLowerCase('fr').includes(query) : false;
    });
  });
}

function switchView(viewName) {
  document.querySelectorAll('.view').forEach(view => view.classList.remove('active'));
  document.querySelectorAll('.nav-link').forEach(link => link.classList.remove('active'));
  document.getElementById(`${viewName}-view`).classList.add('active');
  document.querySelector(`.nav-link[data-view="${viewName}"]`)?.classList.add('active');
  setText('pageTitle', pageTitles[viewName]);
  document.getElementById('sidebar').classList.remove('open');
}

document.querySelectorAll('.nav-link').forEach(link => {
  link.addEventListener('click', () => switchView(link.dataset.view));
});

document.getElementById('menuButton').addEventListener('click', () => {
  document.getElementById('sidebar').classList.toggle('open');
});

document.getElementById('modalClose').addEventListener('click', closeModal);
document.getElementById('modalBackdrop').addEventListener('click', event => {
  if (event.target === event.currentTarget) closeModal();
});
document.addEventListener('keydown', event => {
  if (event.key === 'Escape') closeModal();
});

document.querySelectorAll('[data-add-contact]').forEach(button => {
  button.addEventListener('click', () => openContactModal(button.dataset.addContact));
});
document.getElementById('addStageButton').addEventListener('click', () => openStageModal());

document.addEventListener('click', async event => {
  const closeButton = event.target.closest('[data-close-modal]');
  if (closeButton) closeModal();

  const editContact = event.target.closest('[data-edit-contact]');
  if (editContact) {
    const type = editContact.dataset.editContact;
    const id = Number(editContact.dataset.id);
    const list = type === 'etudiants' ? state.students : type === 'enseignants' ? state.teachers : state.companies;
    openContactModal(type, list.find(contact => contact.id === id));
  }

  const deleteContact = event.target.closest('[data-delete-contact]');
  if (deleteContact) {
    const type = deleteContact.dataset.deleteContact;
    const id = Number(deleteContact.dataset.id);
    if (!window.confirm('Voulez-vous vraiment supprimer ce contact ?')) return;
    await handleRequest(async () => {
      await api.deleteContact(type, id);
      await loadAllData();
    }, 'Contact supprimé avec succès.');
  }

  const editStage = event.target.closest('[data-edit-stage]');
  if (editStage) {
    const stage = state.stages.find(item => item.id === Number(editStage.dataset.editStage));
    if (stage) openStageModal(stage);
  }
  const stageDetails = event.target.closest('[data-stage-details]');
  if (stageDetails) openStageDetails(Number(stageDetails.dataset.stageDetails));

  const teacherStage = event.target.closest('[data-teacher-stage]');
  if (teacherStage) loadTeacherHistory(Number(teacherStage.dataset.teacherStage));

  const validateSuivi = event.target.closest('[data-validate-suivi]');
  if (validateSuivi) {
    await handleRequest(async () => {
      await api.validateSuivi(state.selectedTeacherStageId, Number(validateSuivi.dataset.validateSuivi));
      await loadTeacherHistory(state.selectedTeacherStageId);
      await loadAllData();
    }, 'Étape validée avec succès.');
  }
  const deleteSuivi = event.target.closest('[data-delete-suivi]');
  if (deleteSuivi) {
    if (!window.confirm('Voulez-vous vraiment supprimer ce suivi ?')) return;
    await handleRequest(async () => {
      await api.deleteSuivi(state.selectedTeacherStageId, Number(deleteSuivi.dataset.deleteSuivi));
      await loadTeacherHistory(state.selectedTeacherStageId);
      await loadAllData();
    }, 'Suivi supprimé avec succès.');
  }
});

document.getElementById('teacherSelect').addEventListener('change', loadTeacherWorkspace);
document.getElementById('studentSelect').addEventListener('change', loadStudentWorkspace);
document.getElementById('addTeacherFollowUp').addEventListener('click', () => {
  if (state.selectedTeacherStageId) openSuiviModal(state.selectedTeacherStageId, 'enseignant');
});

applySearch('studentSearch', 'studentTable', row => row.textContent);
applySearch('teacherSearch', 'teacherTable', row => row.textContent);
applySearch('companySearch', 'companyTable', row => row.textContent);
applySearch('stageSearch', 'stageTable', row => row.textContent);

loadAllData();
