import { X, Loader2, Inbox } from 'lucide-react';

export const PageHeader = ({ title, subtitle, children }) => (
  <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
    <div>
      <h1 className="text-2xl font-semibold text-slate-800">{title}</h1>
      {subtitle && <p className="text-sm text-slate-500">{subtitle}</p>}
    </div>
    <div className="flex flex-wrap gap-2">{children}</div>
  </div>
);

export const Card = ({ title, children, className = '' }) => (
  <div className={`card ${className}`}>
    {title && <h2 className="mb-4 font-semibold text-slate-700">{title}</h2>}
    {children}
  </div>
);

export const StatCard = ({ icon: Icon, label, value }) => (
  <div className="card flex items-center gap-4">
    <div className="rounded-lg bg-blue-100 p-3 text-blue-600">
      <Icon size={22} />
    </div>
    <div>
      <p className="text-sm text-slate-500">{label}</p>
      <p className="text-2xl font-semibold text-slate-800">{value ?? '-'}</p>
    </div>
  </div>
);

export const Loading = () => (
  <div className="flex items-center justify-center gap-2 py-16 text-slate-500">
    <Loader2 className="animate-spin" size={20} /> Loading...
  </div>
);

export const Empty = ({ text = 'No records found' }) => (
  <div className="flex flex-col items-center gap-2 py-10 text-slate-400">
    <Inbox size={32} />
    <p className="text-sm">{text}</p>
  </div>
);

const BADGES = {
  PASS: 'bg-green-100 text-green-700',
  FAIL: 'bg-red-100 text-red-700',
  Published: 'bg-green-100 text-green-700',
  Submitted: 'bg-green-100 text-green-700',
  Draft: 'bg-yellow-100 text-yellow-700',
  Pending: 'bg-yellow-100 text-yellow-700',
  Unpublished: 'bg-slate-100 text-slate-600',
};
export const Badge = ({ value }) => (
  <span className={`rounded-full px-2.5 py-0.5 text-xs font-medium ${BADGES[value] || 'bg-slate-100 text-slate-600'}`}>{value}</span>
);

export const Modal = ({ open, onClose, title, children, wide = false }) => {
  if (!open) return null;
  return (
    <div className="fixed inset-0 z-50 flex items-start justify-center overflow-y-auto bg-slate-900/50 p-4">
      <div className={`mt-10 w-full rounded-lg bg-white shadow-xl ${wide ? 'max-w-3xl' : 'max-w-lg'}`}>
        <div className="flex items-center justify-between border-b border-slate-200 px-5 py-3">
          <h3 className="font-semibold text-slate-800">{title}</h3>
          <button onClick={onClose} className="text-slate-400 hover:text-slate-700">
            <X size={20} />
          </button>
        </div>
        <div className="p-5">{children}</div>
      </div>
    </div>
  );
};

export const Field = ({ label, children }) => (
  <div>
    <label className="label">{label}</label>
    {children}
  </div>
);
