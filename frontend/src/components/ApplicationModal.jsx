import { useEffect, useId, useState } from 'react';
import { X } from 'lucide-react';
import ResumeSelectorField from './ResumeSelectorField';

const STATUSES = ['WISHLIST', 'APPLIED', 'ASSESSMENT', 'INTERVIEW', 'OFFER', 'REJECTED'];

const EMPTY_FORM = {
  company: '',
  role: '',
  status: 'APPLIED',
  location: '',
  jobUrl: '',
  salaryRange: '',
  appliedDate: new Date().toISOString().slice(0, 10),
  notes: '',
  resumeId: null,
  reminderEnabled: false,
  interviewDate: '',
  interviewTime: '00:00',
  reminderMessage: '',
};

function normalizeTimeInput(timeValue) {
  if (!timeValue) return '00:00';
  return String(timeValue).slice(0, 5);
}

export default function ApplicationModal({ open, initialData, onClose, onSave }) {
  const formId = useId();
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (open) {
      setError('');
      setForm(
        initialData
          ? {
              ...EMPTY_FORM,
              ...initialData,
              role: initialData.role ?? initialData.roleTitle ?? '',
              resumeId: initialData.resumeId ?? null,
              reminderEnabled: Boolean(initialData.reminderEnabled),
              interviewDate: initialData.interviewDate ?? '',
              interviewTime: normalizeTimeInput(initialData.interviewTime),
              reminderMessage: initialData.reminderMessage ?? '',
            }
          : EMPTY_FORM
      );
    }
  }, [open, initialData]);

  if (!open) return null;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSaving(true);
    try {
      const payload = {
        ...form,
        interviewDate: form.interviewDate || null,
        interviewTime: form.interviewTime ? normalizeTimeInput(form.interviewTime) : null,
        reminderEnabled: form.status === 'INTERVIEW' && Boolean(form.reminderEnabled),
        reminderMessage: form.reminderMessage?.trim() ? form.reminderMessage : null,
      };
      await onSave(payload);
      onClose();
    } catch (err) {
      setError(
        err?.response?.data?.message ||
          err?.message ||
          'Failed to save application. Please check your inputs.'
      );
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4">
      <div className="w-full max-w-lg max-h-[90vh] flex flex-col overflow-hidden rounded-2xl border border-slate-800 bg-slate-900 shadow-xl">
        <div className="flex items-center justify-between border-b border-slate-800 px-6 py-4 shrink-0">
          <h2 className="text-lg font-semibold">
            {initialData ? 'Edit Application' : 'Add Job Application'}
          </h2>
          <button
            type="button"
            onClick={onClose}
            className="text-slate-400 hover:text-slate-100"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <form id={formId} onSubmit={handleSubmit} className="p-6 space-y-4 overflow-y-auto">
          {error && (
            <div className="rounded-lg border border-rose-500/40 bg-rose-950/50 px-3 py-2 text-sm text-rose-200">
              {error}
            </div>
          )}

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1">Company *</label>
              <input
                required
                value={form.company}
                onChange={(e) => setForm({ ...form, company: e.target.value })}
                className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
                placeholder="e.g. Stripe"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1">Role *</label>
              <input
                required
                value={form.role}
                onChange={(e) => setForm({ ...form, role: e.target.value })}
                className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
                placeholder="e.g. Backend Engineer"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1">Status</label>
              <select
                value={form.status}
                onChange={(e) => setForm({ ...form, status: e.target.value })}
                className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              >
                {STATUSES.map((s) => (
                  <option key={s} value={s} className="bg-slate-950 text-slate-100">
                    {s}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1">Applied Date</label>
              <input
                type="date"
                value={form.appliedDate || ''}
                onChange={(e) => setForm({ ...form, appliedDate: e.target.value })}
                className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>
          </div>

          {form.status === 'INTERVIEW' && (
            <div className="rounded-xl border border-indigo-500/30 bg-slate-950/80 p-4 space-y-3">
              <label className="flex items-center gap-2 text-sm font-medium text-slate-200 cursor-pointer">
                <input
                  type="checkbox"
                  checked={Boolean(form.reminderEnabled)}
                  onChange={(e) => setForm({ ...form, reminderEnabled: e.target.checked })}
                  className="rounded border-slate-700 bg-slate-900 text-indigo-600 focus:ring-indigo-500"
                />
                Send email alert for this interview (IST)
              </label>

              {form.reminderEnabled && (
                <>
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <div>
                      <label className="block text-xs font-medium text-slate-400 mb-1">
                        Interview Date *
                      </label>
                      <input
                        type="date"
                        required={form.reminderEnabled}
                        value={form.interviewDate || ''}
                        onChange={(e) => setForm({ ...form, interviewDate: e.target.value })}
                        className="w-full rounded-lg border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-medium text-slate-400 mb-1">
                        Alert Time (IST)
                      </label>
                      <input
                        type="time"
                        value={form.interviewTime || '00:00'}
                        onChange={(e) => setForm({ ...form, interviewTime: e.target.value })}
                        className="w-full rounded-lg border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
                      />
                    </div>
                  </div>

                  <div>
                    <label className="block text-xs font-medium text-slate-400 mb-1">
                      Email Message (Round, Timing, Meeting Link)
                    </label>
                    <textarea
                      rows={4}
                      value={form.reminderMessage || ''}
                      onChange={(e) => setForm({ ...form, reminderMessage: e.target.value })}
                      placeholder={
                        'Round: Technical Round 1\nTiming: 11:00 AM IST\nMeeting Link: https://meet.google.com/...'
                      }
                      className="w-full rounded-lg border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-slate-100 placeholder:text-slate-500 focus:border-indigo-500 focus:outline-none"
                    />
                  </div>
                </>
              )}
            </div>
          )}

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1">Location</label>
              <input
                value={form.location || ''}
                onChange={(e) => setForm({ ...form, location: e.target.value })}
                className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
                placeholder="Remote / Bengaluru"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1">Salary Range</label>
              <input
                value={form.salaryRange || ''}
                onChange={(e) => setForm({ ...form, salaryRange: e.target.value })}
                className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
                placeholder="e.g. 18-24 LPA"
              />
            </div>
          </div>

          <ResumeSelectorField
            value={form.resumeId}
            onChange={(resumeId) => setForm((prev) => ({ ...prev, resumeId }))}
          />

          <div>
            <label className="block text-xs font-medium text-slate-400 mb-1">Job Posting URL</label>
            <input
              value={form.jobUrl || ''}
              onChange={(e) => setForm({ ...form, jobUrl: e.target.value })}
              className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              placeholder="https://..."
            />
          </div>

          <div>
            <label className="block text-xs font-medium text-slate-400 mb-1">Notes</label>
            <textarea
              rows={3}
              value={form.notes || ''}
              onChange={(e) => setForm({ ...form, notes: e.target.value })}
              className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              placeholder="Recruiter name, interview rounds, follow-up reminders..."
            />
          </div>
        </form>

        <div className="flex justify-end gap-3 border-t border-slate-800 px-6 py-4 shrink-0">
          <button
            type="button"
            onClick={onClose}
            className="rounded-lg border border-slate-700 px-4 py-2 text-sm hover:bg-slate-800"
          >
            Cancel
          </button>
          <button
            type="submit"
            form={formId}
            disabled={saving}
            className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-500 disabled:opacity-50"
          >
            {saving ? 'Saving...' : initialData ? 'Save Changes' : 'Create Application'}
          </button>
        </div>
      </div>
    </div>
  );
}
