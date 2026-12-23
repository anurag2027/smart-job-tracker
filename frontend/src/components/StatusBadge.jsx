const STATUS_STYLES = {
  WISHLIST: 'bg-slate-800 text-slate-300 border-slate-700',
  APPLIED: 'bg-sky-500/15 text-sky-300 border-sky-500/30',
  ASSESSMENT: 'bg-violet-500/15 text-violet-300 border-violet-500/30',
  INTERVIEW: 'bg-amber-500/15 text-amber-300 border-amber-500/30',
  OFFER: 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30',
  REJECTED: 'bg-rose-500/15 text-rose-300 border-rose-500/30',
};

export default function StatusBadge({ status }) {
  const cls = STATUS_STYLES[status] || STATUS_STYLES.APPLIED;
  return (
    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border ${cls}`}>
      {status}
    </span>
  );
}
