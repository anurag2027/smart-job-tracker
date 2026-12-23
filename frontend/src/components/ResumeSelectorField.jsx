import { useEffect, useState } from 'react';
import { fetchResumes, uploadResume } from '../api/resumes';

const UPLOAD_NEW_VALUE = '__UPLOAD_NEW__';

export default function ResumeSelectorField({
  value,
  onChange,
  refreshKey = 0,
  onUploaded,
}) {
  const [resumes, setResumes] = useState([]);
  const [loading, setLoading] = useState(false);
  const [showUploadForm, setShowUploadForm] = useState(false);
  const [label, setLabel] = useState('');
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError('');

    fetchResumes()
      .then((data) => {
        if (active) {
          setResumes(Array.isArray(data) ? data : []);
        }
      })
      .catch((err) => {
        if (active) {
          setError(err?.response?.data?.message || 'Could not load saved resumes');
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [refreshKey]);

  const handleSelectChange = (e) => {
    const selected = e.target.value;
    setError('');

    if (selected === UPLOAD_NEW_VALUE) {
      setShowUploadForm(true);
      return;
    }

    setShowUploadForm(false);
    onChange(selected === '' ? null : Number(selected));
  };

  const handleFileChange = (e) => {
    const chosen = e.target.files?.[0] || null;
    setFile(chosen);
    if (chosen && !label.trim()) {
      setLabel(chosen.name.replace(/\.[^.]+$/, ''));
    }
  };

  const handleUpload = async () => {
    if (!file) {
      setError('Please choose a PDF, DOC, or DOCX file first.');
      return;
    }

    setUploading(true);
    setError('');

    try {
      const saved = await uploadResume({ label, file });
      setResumes((prev) => [saved, ...prev]);
      onChange(saved.id);
      setShowUploadForm(false);
      setLabel('');
      setFile(null);
      if (onUploaded) onUploaded(saved);
    } catch (err) {
      setError(err?.response?.data?.message || err.message || 'Resume upload failed');
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="space-y-2">
      <label className="block text-xs font-medium text-slate-400">Resume</label>

      <select
        value={showUploadForm ? UPLOAD_NEW_VALUE : (value ?? '')}
        onChange={handleSelectChange}
        disabled={loading || uploading}
        className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
      >
        <option value="" className="bg-slate-950 text-slate-300">
          {loading ? 'Loading resumes...' : 'No resume linked'}
        </option>
        {resumes.map((resume) => (
          <option
            key={resume.id}
            value={resume.id}
            className="bg-slate-950 text-slate-100"
          >
            {resume.label} ({resume.originalFilename})
          </option>
        ))}
        <option value={UPLOAD_NEW_VALUE} className="bg-slate-950 text-indigo-300">
          + Upload new resume
        </option>
      </select>

      {showUploadForm && (
        <div className="rounded-lg border border-slate-700 bg-slate-950/80 p-3 space-y-2.5">
          <div className="text-xs font-medium text-slate-300">
            Save a new resume to your library
          </div>

          <input
            type="text"
            placeholder="Label (e.g. Backend_Java_v3)"
            value={label}
            onChange={(e) => setLabel(e.target.value)}
            className="w-full rounded-lg border border-slate-700 bg-slate-900 px-3 py-1.5 text-sm text-slate-100 placeholder:text-slate-500 focus:border-indigo-500 focus:outline-none"
          />

          <input
            type="file"
            accept=".pdf,.doc,.docx,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            onChange={handleFileChange}
            className="block w-full text-xs text-slate-300 file:mr-3 file:rounded-md file:border file:border-slate-700 file:bg-slate-800 file:px-2.5 file:py-1 file:text-xs file:font-medium file:text-slate-100 hover:file:bg-slate-700"
          />

          <div className="flex items-center gap-2 pt-1">
            <button
              type="button"
              onClick={handleUpload}
              disabled={uploading || !file}
              className="rounded-lg bg-indigo-600 px-3 py-1.5 text-xs font-medium text-white hover:bg-indigo-500 disabled:opacity-50"
            >
              {uploading ? 'Uploading...' : 'Save & Select Resume'}
            </button>

            <button
              type="button"
              onClick={() => {
                setShowUploadForm(false);
                setError('');
              }}
              disabled={uploading}
              className="rounded-lg border border-slate-700 px-3 py-1.5 text-xs text-slate-300 hover:bg-slate-800"
            >
              Cancel
            </button>
          </div>
        </div>
      )}

      {error && <p className="text-xs text-rose-400">{error}</p>}
    </div>
  );
}
