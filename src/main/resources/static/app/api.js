const API_ROOT = '/api';

async function request(path, options = {}) {
  const config = {
    ...options,
    headers: {
      Accept: 'application/problem+json, application/json',
      ...(options.body ? {'Content-Type': 'application/json'} : {}),
      ...(options.headers || {})
    }
  };

  const response = await fetch(API_ROOT + path, config);

  if (!response.ok) {
    let problem = null;
    try {
      problem = await response.json();
    } catch (error) {
      problem = null;
    }

    const details = problem?.champs
      ? Object.entries(problem.champs).map(([field, message]) => `${field}: ${message}`).join(' — ')
      : problem?.detail;
    throw new Error(details || `Erreur HTTP ${response.status}`);
  }

  if (response.status === 204 || response.status === 201) {
    return null;
  }

  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

export const api = {
  getContacts: type => request(`/${type}`),
  getContact: (type, id) => request(`/${type}/${id}`),
  createContact: (type, contact) => request(`/${type}`, {method: 'POST', body: JSON.stringify(contact)}),
  updateContact: (type, id, contact) => request(`/${type}/${id}`, {method: 'PUT', body: JSON.stringify(contact)}),
  deleteContact: (type, id) => request(`/${type}/${id}`, {method: 'DELETE'}),

  getStages: () => request('/stages'),
  getStage: id => request(`/stages/${id}`),
  getTeacherStages: id => request(`/enseignants/${id}/stages`),
  getStudentStage: id => request(`/etudiants/${id}/stage`),
  affectStage: affectation => request('/stages', {method: 'POST', body: JSON.stringify(affectation)}),
  getStatistics: () => request('/statistiques'),

  getSuivis: stageId => request(`/stages/${stageId}/suivis`),
  addSuivi: (stageId, role, suivi) => request(
    `/stages/${stageId}/suivis?role=${encodeURIComponent(role)}`,
    {method: 'POST', body: JSON.stringify(suivi)}
  ),
  validateSuivi: (stageId, suiviId) => request(
    `/stages/${stageId}/suivis/${suiviId}/validation?role=enseignant`,
    {method: 'PUT'}
  ),
  deleteSuivi: (stageId, suiviId) => request(
    `/stages/${stageId}/suivis/${suiviId}?role=enseignant`,
    {method: 'DELETE'}
  )
};
