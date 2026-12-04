export function formatDate(value) {
  if (!value) return '—';
  return new Date(value).toLocaleDateString(undefined, {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  });
}

export function formatCurrency(amount) {
  return `₹${Number(amount ?? 0).toFixed(2)}`;
}

export const LOAN_STATUS_STYLES = {
  BORROWED: 'bg-emerald-100 text-emerald-800 border-emerald-200',
  OVERDUE: 'bg-rose-100 text-rose-800 border-rose-200',
  RETURNED: 'bg-stone-100 text-stone-700 border-stone-200',
};

export const COPY_STATUS_STYLES = {
  AVAILABLE: 'bg-emerald-100 text-emerald-800',
  BORROWED: 'bg-amber-100 text-amber-800',
  RESERVED: 'bg-indigo-100 text-indigo-800',
  MAINTENANCE: 'bg-rose-100 text-rose-800',
  LOST: 'bg-stone-200 text-stone-700',
};
