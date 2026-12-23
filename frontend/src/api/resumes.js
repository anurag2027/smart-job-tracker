import api from '../services/api';

export async function fetchResumes() {
  const { data } = await api.get('/resumes');
  return data;
}

export async function uploadResume({ label, file }) {
  const formData = new FormData();
  formData.append('file', file);
  if (label && label.trim()) {
    formData.append('label', label.trim());
  }

  const { data } = await api.post('/resumes', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
  return data;
}

export async function downloadResume(resumeId, fallbackFilename = 'resume.pdf') {
  const response = await api.get(`/resumes/${resumeId}/download`, {
    responseType: 'blob',
  });

  const url = window.URL.createObjectURL(new Blob([response.data]));
  const link = document.createElement('a');
  link.href = url;
  link.setAttribute('download', fallbackFilename);
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
}
