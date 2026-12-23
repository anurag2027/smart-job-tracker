import { useCallback, useEffect, useState } from 'react';
import { Briefcase, LogOut, Pencil, Plus, Search, Trash2, ExternalLink, FileDown } from 'lucide-react';
import api from '../services/api';
import { downloadResume } from '../api/resumes';
import { useAuth } from '../context/AuthContext';
import StatusBadge from '../components/StatusBadge';
import ApplicationModal from '../components/ApplicationModal';

const STATUS_FILTERS = ['', 'WISHLIST', 'APPLIED', 'ASSESSMENT', 'INTERVIEW', 'OFFER', 'REJECTED'];

export default function DashboardPage() {
  const { user, logout } = useAuth();
  const [applications, setApplications] = useState([]);
  const [summary, setSummary] = useState({
    total: 0, wishlist: 0, applied: 0, assessment: 0, interview: 0, offer: 0, rejected: 0, responseRatePercent: 0,
  });
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(false);

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const params = { page, size: 10, sortBy: 'updatedAt', direction: 'desc' };
      if (statusFilter) params.status = statusFilter;
      if (search.trim()) params.search = search.trim();

      const [listRes, sumRes] = await Promise.all([
        api.get('/applications', { params }),
        api.get('/applications/summary'),
      ]);
      setApplications(listRes.data.content || []);
      setTotalPages(listRes.data.totalPages || 0);
      setSummary(sumRes.data);
    } finally {
      setLoading(false);
    }
  }, [page, statusFilter, search]);

  useEffect(() => {
    const t = setTimeout(fetchData, 200);
    return () => clearTimeout(t);
  }, [fetchData]);

  const handleSave = async (payload) => {
    if (editing) {
      await api.put(`/applications/${editing.id}`, payload);
    } else {
      await api.post('/applications', payload);
    }
    setEditing(null);
    fetchData();
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this application?')) return;
    await api.delete(`/applications/${id}`);
    fetchData();
  };

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100">
      <header className="border-b border-slate-800 bg-slate-900/70 backdrop-blur">
        <div className="mx-auto max-w-6xl px-6 py-4 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="p-2 rounded-lg bg-indigo-600/20 text-indigo-400">
              <Briefcase className="h-5 w-5" />
            </div>
            <div>
              <h1 className="font-semibold">Smart Job Tracker</h1>
              <p className="text-xs text-slate-400">{user?.fullName} • {user?.email}</p>
            </div>
          </div>
          <div className="flex items-center gap-3">
            <button
              onClick={() => { setEditing(null); setModalOpen(true); }}
              className="inline-flex items-center gap-2 rounded-lg bg-indigo-600 px-3.5 py-2 text-sm font-medium hover:bg-indigo-500"
            >
              <Plus className="h-4 w-4" /> Add Application
            </button>
            <button
              onClick={logout}
              className="inline-flex items-center gap-1.5 rounded-lg border border-slate-700 px-3 py-2 text-sm text-slate-300 hover:bg-slate-800"
            >
              <LogOut className="h-4 w-4" /> Logout
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-6 py-8 space-y-6">
        {/* Phase 6: Analytics Summary Cards */}
        <section className="grid grid-cols-2 sm:grid-cols-4 gap-4">
          <div className="rounded-xl border border-slate-800 bg-slate-900 p-4">
            <p className="text-xs text-slate-400">Total Applications</p>
            <p className="mt-1 text-2xl font-bold">{summary.total}</p>
          </div>
          <div className="rounded-xl border border-slate-800 bg-slate-900 p-4">
            <p className="text-xs text-slate-400">Interviews</p>
            <p className="mt-1 text-2xl font-bold text-amber-400">{summary.interview}</p>
          </div>
          <div className="rounded-xl border border-slate-800 bg-slate-900 p-4">
            <p className="text-xs text-slate-400">Offers</p>
            <p className="mt-1 text-2xl font-bold text-emerald-400">{summary.offer}</p>
          </div>
          <div className="rounded-xl border border-slate-800 bg-slate-900 p-4">
            <p className="text-xs text-slate-400">Response Rate</p>
            <p className="mt-1 text-2xl font-bold text-indigo-400">{summary.responseRatePercent}%</p>
          </div>
        </section>

        {/* Phase 5: Search & Filter */}
        <section className="flex flex-col sm:flex-row gap-3">
          <div className="relative flex-1">
            <Search className="absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
            <input
              value={search}
              onChange={(e) => { setSearch(e.target.value); setPage(0); }}
              placeholder="Search by company or role..."
              className="w-full rounded-lg border border-slate-800 bg-slate-900 pl-9 pr-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
          </div>
          <select
            value={statusFilter}
            onChange={(e) => { setStatusFilter(e.target.value); setPage(0); }}
            className="rounded-lg border border-slate-800 bg-slate-900 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          >
            {STATUS_FILTERS.map((s) => (
              <option key={s || 'ALL'} value={s}>{s || 'All Statuses'}</option>
            ))}
          </select>
        </section>

        {/* Applications Table */}
        <section className="rounded-xl border border-slate-800 bg-slate-900 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-800 bg-slate-950/60 text-xs uppercase text-slate-400">
                <tr>
                  <th className="px-4 py-3">Company</th>
                  <th className="px-4 py-3">Role</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Resume</th>
                  <th className="px-4 py-3">Location</th>
                  <th className="px-4 py-3">Applied</th>
                  <th className="px-4 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {loading ? (
                  <tr><td colSpan={7} className="px-4 py-8 text-center text-slate-400">Loading applications...</td></tr>
                ) : applications.length === 0 ? (
                  <tr><td colSpan={7} className="px-4 py-8 text-center text-slate-400">No applications yet. Click "Add Application" to get started.</td></tr>
                ) : (
                  applications.map((app) => (
                    <tr key={app.id} className="hover:bg-slate-800/40">
                      <td className="px-4 py-3 font-medium">
                        <div className="flex items-center gap-2">
                          {app.company}
                          {app.jobUrl && (
                            <a href={app.jobUrl} target="_blank" rel="noreferrer" className="text-slate-400 hover:text-indigo-400">
                              <ExternalLink className="h-3.5 w-3.5" />
                            </a>
                          )}
                        </div>
                      </td>
                      <td className="px-4 py-3 text-slate-300">{app.role}</td>
                      <td className="px-4 py-3">
                        <StatusBadge status={app.status} />
                        {app.status === 'INTERVIEW' && app.reminderEnabled && (
                          <div className="mt-1 text-[11px] text-indigo-300">
                            {app.reminderSentAt
                              ? `Alert sent (${app.interviewDate || ''})`
                              : `Alert: ${app.interviewDate || ''} ${String(app.interviewTime || '00:00').slice(0, 5)} IST`}
                          </div>
                        )}
                      </td>
                      <td className="px-4 py-3">
                        {app.resumeId ? (
                          <button
                            type="button"
                            onClick={() => downloadResume(app.resumeId, app.resumeFilename)}
                            className="inline-flex items-center gap-1.5 text-indigo-400 hover:text-indigo-300 underline"
                            title={app.resumeFilename || 'Download resume'}
                          >
                            <FileDown className="h-3.5 w-3.5" />
                            <span>{app.resumeLabel || app.resumeFilename}</span>
                          </button>
                        ) : (
                          <span className="text-slate-500">—</span>
                        )}
                      </td>
                      <td className="px-4 py-3 text-slate-400">{app.location || '—'}</td>
                      <td className="px-4 py-3 text-slate-400">{app.appliedDate || '—'}</td>
                      <td className="px-4 py-3 text-right space-x-2">
                        <button
                          onClick={() => { setEditing(app); setModalOpen(true); }}
                          className="p-1.5 rounded hover:bg-slate-700 text-slate-300"
                          title="Edit"
                        >
                          <Pencil className="h-4 w-4" />
                        </button>
                        <button
                          onClick={() => handleDelete(app.id)}
                          className="p-1.5 rounded hover:bg-rose-500/20 text-rose-400"
                          title="Delete"
                        >
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>

          {totalPages > 1 && (
            <div className="flex items-center justify-between border-t border-slate-800 px-4 py-3 text-xs text-slate-400">
              <span>Page {page + 1} of {totalPages}</span>
              <div className="space-x-2">
                <button
                  disabled={page === 0}
                  onClick={() => setPage((p) => p - 1)}
                  className="rounded border border-slate-700 px-2.5 py-1 disabled:opacity-40"
                >
                  Previous
                </button>
                <button
                  disabled={page + 1 >= totalPages}
                  onClick={() => setPage((p) => p + 1)}
                  className="rounded border border-slate-700 px-2.5 py-1 disabled:opacity-40"
                >
                  Next
                </button>
              </div>
            </div>
          )}
        </section>
      </main>

      <ApplicationModal
        open={modalOpen}
        initialData={editing}
        onClose={() => { setModalOpen(false); setEditing(null); }}
        onSave={handleSave}
      />
    </div>
  );
}
