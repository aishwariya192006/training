import React, { useEffect, useState } from 'react';
import { RefreshCw, CreditCard, XCircle } from 'lucide-react';
import { circulationApi, reservationApi } from '../services/api';
import { useLibrary } from '../context/LibraryContext';
import { formatCurrency, formatDate, LOAN_STATUS_STYLES } from '../utils/formatters';

export default function MyLoansPage() {
  const { showToast } = useLibrary();
  const [loans, setLoans] = useState([]);
  const [reservations, setReservations] = useState([]);
  const [fines, setFines] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadAll = async () => {
    setLoading(true);
    try {
      const [l, r, f] = await Promise.all([
        circulationApi.myLoans(),
        reservationApi.myReservations(),
        circulationApi.myFines(),
      ]);
      setLoans(l);
      setReservations(r);
      setFines(f);
    } catch {
      showToast('Failed to load your library records', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleRenew = async (id) => {
    try {
      await circulationApi.renewLoan(id);
      showToast('Loan renewed by 7 days');
      loadAll();
    } catch (err) {
      showToast(err.response?.data?.message || 'Cannot renew loan', 'error');
    }
  };

  const handlePayFine = async (id) => {
    try {
      await circulationApi.payFine(id);
      showToast('Fine paid successfully');
      loadAll();
    } catch (err) {
      showToast(err.response?.data?.message || 'Payment failed', 'error');
    }
  };

  const handleCancelReservation = async (id) => {
    try {
      await reservationApi.cancel(id);
      showToast('Reservation cancelled', 'info');
      loadAll();
    } catch (err) {
      showToast(err.response?.data?.message || 'Could not cancel reservation', 'error');
    }
  };

  if (loading) {
    return (
      <div className="mx-auto max-w-6xl px-4 py-8">
        <div className="h-48 animate-pulse rounded-2xl border border-stone-200 bg-white" />
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-6xl space-y-8 px-4 py-8 sm:px-6">
      <div>
        <h1 className="text-2xl font-bold text-stone-900">My Borrowed Books, Holds &amp; Fines</h1>
        <p className="text-sm text-stone-500">Track due dates, renew eligible loans, manage hold queues, and settle overdue fines.</p>
      </div>

      {/* Loans */}
      <section className="rounded-2xl border border-stone-200 bg-white p-6 shadow-sm">
        <h2 className="mb-4 text-lg font-bold text-stone-900">Borrowing History ({loans.length})</h2>
        {loans.length === 0 ? (
          <p className="text-sm text-stone-500">You have not borrowed any books yet.</p>
        ) : (
          <div className="space-y-3">
            {loans.map((loan) => (
              <div
                key={loan.id}
                className="flex flex-wrap items-center justify-between gap-4 rounded-xl border border-stone-100 bg-stone-50/60 p-4"
              >
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-mono text-xs font-bold text-stone-700">{loan.loanCode}</span>
                    <span
                      className={`rounded-full border px-2 py-0.5 text-[11px] font-semibold ${
                        LOAN_STATUS_STYLES[loan.status]
                      }`}
                    >
                      {loan.status}
                    </span>
                    <span className="font-mono text-[11px] text-stone-400">{loan.copyBarcode}</span>
                  </div>
                  <div className="mt-1 font-bold text-stone-900">{loan.bookTitle}</div>
                  <div className="text-xs text-stone-500">
                    Borrowed {formatDate(loan.borrowedAt)} · Due <strong>{formatDate(loan.dueAt)}</strong> · Renewals: {loan.renewalCount}/2
                  </div>
                  {loan.daysOverdue > 0 && (
                    <div className="mt-1 text-xs font-semibold text-rose-600">
                      {loan.daysOverdue} day(s) overdue · Fine: {formatCurrency(loan.estimatedOrAssessedFine)}
                    </div>
                  )}
                </div>

                {loan.status === 'BORROWED' && (
                  <button
                    type="button"
                    onClick={() => handleRenew(loan.id)}
                    className="inline-flex items-center gap-1.5 rounded-xl border border-emerald-200 bg-emerald-50 px-3 py-1.5 text-xs font-semibold text-emerald-800 hover:bg-emerald-100"
                  >
                    <RefreshCw className="h-3.5 w-3.5" />
                    Renew (+7d)
                  </button>
                )}
              </div>
            ))}
          </div>
        )}
      </section>

      {/* Reservations & Fines Grid */}
      <div className="grid gap-6 lg:grid-cols-2">
        <section className="rounded-2xl border border-stone-200 bg-white p-6 shadow-sm">
          <h2 className="mb-4 text-lg font-bold text-stone-900">Hold Reservations ({reservations.length})</h2>
          {reservations.length === 0 ? (
            <p className="text-sm text-stone-500">No hold reservations placed.</p>
          ) : (
            <div className="space-y-3">
              {reservations.map((r) => (
                <div key={r.id} className="flex items-center justify-between gap-3 rounded-xl border border-stone-100 p-3.5">
                  <div>
                    <div className="font-bold text-stone-900">{r.bookTitle}</div>
                    <div className="text-xs text-stone-500">
                      Status: <strong>{r.status}</strong>
                      {r.assignedCopyBarcode ? ` · Ready Copy: ${r.assignedCopyBarcode}` : ''}
                    </div>
                  </div>
                  {(r.status === 'PENDING' || r.status === 'READY_FOR_PICKUP') && (
                    <button
                      type="button"
                      onClick={() => handleCancelReservation(r.id)}
                      className="inline-flex items-center gap-1 rounded-lg border border-rose-200 px-2.5 py-1 text-xs font-semibold text-rose-700 hover:bg-rose-50"
                    >
                      <XCircle className="h-3.5 w-3.5" />
                      Cancel
                    </button>
                  )}
                </div>
              ))}
            </div>
          )}
        </section>

        <section className="rounded-2xl border border-stone-200 bg-white p-6 shadow-sm">
          <h2 className="mb-4 text-lg font-bold text-stone-900">Overdue Fines ({fines.length})</h2>
          {fines.length === 0 ? (
            <p className="text-sm text-stone-500">You have no overdue fines.</p>
          ) : (
            <div className="space-y-3">
              {fines.map((f) => (
                <div key={f.id} className="flex items-center justify-between gap-3 rounded-xl border border-stone-100 p-3.5">
                  <div>
                    <div className="font-bold text-stone-900">{f.bookTitle}</div>
                    <div className="text-xs text-stone-500">
                      {f.loanCode} · {f.daysOverdue} days late · <strong>{formatCurrency(f.amount)}</strong> ({f.status})
                    </div>
                  </div>
                  {f.status === 'UNPAID' && (
                    <button
                      type="button"
                      onClick={() => handlePayFine(f.id)}
                      className="inline-flex items-center gap-1 rounded-lg bg-emerald-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-emerald-800"
                    >
                      <CreditCard className="h-3.5 w-3.5" />
                      Pay Fine
                    </button>
                  )}
                </div>
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
