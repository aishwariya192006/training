import React, { useEffect, useState } from 'react';
import { BookPlus, CornerDownLeft, AlertTriangle, CheckCircle2, Ban } from 'lucide-react';
import { authApi, catalogApi, circulationApi, reservationApi } from '../services/api';
import { useLibrary } from '../context/LibraryContext';
import { formatCurrency, formatDate, LOAN_STATUS_STYLES } from '../utils/formatters';

export default function LibrarianDeskPage() {
  const { user, isStaff, showToast } = useLibrary();

  const [members, setMembers] = useState([]);
  const [books, setBooks] = useState([]);
  const [loans, setLoans] = useState([]);
  const [fines, setFines] = useState([]);
  const [reservations, setReservations] = useState([]);
  const [loanFilter, setLoanFilter] = useState('');

  const [issueForm, setIssueForm] = useState({ memberId: '', bookId: '', remarks: '' });
  const [returnConditions, setReturnConditions] = useState({});

  const loadData = async () => {
    try {
      const [m, b, l, f, r] = await Promise.all([
        authApi.listMembers(),
        catalogApi.listBooks({}),
        circulationApi.allLoans({ status: loanFilter || undefined }),
        circulationApi.allFines(),
        reservationApi.allReservations(),
      ]);
      setMembers(m);
      setBooks(b);
      setLoans(l);
      setFines(f);
      setReservations(r);
      if (m.length > 0 && !issueForm.memberId) {
        setIssueForm((prev) => ({ ...prev, memberId: String(m[0].id) }));
      }
      if (b.length > 0 && !issueForm.bookId) {
        setIssueForm((prev) => ({ ...prev, bookId: String(b[0].id) }));
      }
    } catch {
      showToast('Failed to load circulation desk data', 'error');
    }
  };

  useEffect(() => {
    if (isStaff) loadData();
  }, [loanFilter, isStaff]);

  const handleIssue = async (e) => {
    e.preventDefault();
    try {
      const created = await circulationApi.issueLoan({
        memberId: Number(issueForm.memberId),
        bookId: Number(issueForm.bookId),
        remarks: issueForm.remarks || undefined,
      });
      showToast(`Issued ${created.loanCode} (${created.copyBarcode})`);
      setIssueForm((prev) => ({ ...prev, remarks: '' }));
      loadData();
    } catch (err) {
      showToast(err.response?.data?.message || 'Issue failed', 'error');
    }
  };

  const handleReturn = async (loanId) => {
    try {
      const res = await circulationApi.returnLoan(loanId, {
        conditionOnReturn: returnConditions[loanId] || 'GOOD',
      });
      showToast(
        res.daysOverdue > 0
          ? `Returned ${res.loanCode} with ${formatCurrency(res.estimatedOrAssessedFine)} overdue fine`
          : `Returned ${res.loanCode} cleanly`
      );
      loadData();
    } catch (err) {
      showToast(err.response?.data?.message || 'Return failed', 'error');
    }
  };

  const handleSyncOverdue = async () => {
    try {
      const res = await circulationApi.syncOverdue();
      showToast(`Overdue sweep complete (${res.flaggedOverdueCount} flagged)`, 'info');
      loadData();
    } catch {
      showToast('Overdue sync failed', 'error');
    }
  };

  const handlePayFine = async (id) => {
    try {
      await circulationApi.payFine(id);
      showToast('Fine marked PAID');
      loadData();
    } catch (err) {
      showToast(err.response?.data?.message || 'Action failed', 'error');
    }
  };

  const handleWaiveFine = async (id) => {
    try {
      await circulationApi.waiveFine(id, 'Waived at librarian desk');
      showToast('Fine waived');
      loadData();
    } catch (err) {
      showToast(err.response?.data?.message || 'Action failed', 'error');
    }
  };

  if (!user || !isStaff) {
    return (
      <div className="mx-auto max-w-xl px-4 py-16 text-center">
        <div className="rounded-2xl border border-stone-200 bg-white p-8">
          <h2 className="text-lg font-bold">Librarian or Admin Access Required</h2>
        </div>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-7xl space-y-6 px-4 py-6 sm:px-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-stone-900">Librarian Circulation Desk</h1>
          <p className="text-sm text-stone-500">Issue copies, process returns with condition checks, track overdue loans, and settle fines.</p>
        </div>
        <button
          type="button"
          onClick={handleSyncOverdue}
          className="inline-flex items-center gap-1.5 rounded-xl border border-amber-300 bg-amber-50 px-3.5 py-2 text-xs font-semibold text-amber-900 hover:bg-amber-100"
        >
          <AlertTriangle className="h-4 w-4" />
          Sync Overdue Loans
        </button>
      </div>

      {/* Issue Book Panel */}
      <form
        onSubmit={handleIssue}
        className="grid gap-3 rounded-2xl border border-stone-200 bg-white p-5 shadow-sm md:grid-cols-12 md:items-end"
      >
        <div className="md:col-span-4">
          <label className="mb-1 block text-xs font-semibold text-stone-600">Select Member</label>
          <select
            value={issueForm.memberId}
            onChange={(e) => setIssueForm({ ...issueForm, memberId: e.target.value })}
            className="w-full rounded-xl border border-stone-200 bg-white px-3 py-2 text-xs"
          >
            {members.map((m) => (
              <option key={m.id} value={m.id}>
                {m.fullName} ({m.membershipCode} · {m.membershipTier})
              </option>
            ))}
          </select>
        </div>
        <div className="md:col-span-4">
          <label className="mb-1 block text-xs font-semibold text-stone-600">Select Book Title</label>
          <select
            value={issueForm.bookId}
            onChange={(e) => setIssueForm({ ...issueForm, bookId: e.target.value })}
            className="w-full rounded-xl border border-stone-200 bg-white px-3 py-2 text-xs"
          >
            {books.map((b) => (
              <option key={b.id} value={b.id}>
                {b.title} ({b.availableCopies}/{b.totalCopies} avail)
              </option>
            ))}
          </select>
        </div>
        <div className="md:col-span-2">
          <label className="mb-1 block text-xs font-semibold text-stone-600">Remarks</label>
          <input
            value={issueForm.remarks}
            onChange={(e) => setIssueForm({ ...issueForm, remarks: e.target.value })}
            placeholder="Desk note"
            className="w-full rounded-xl border border-stone-200 px-3 py-2 text-xs"
          />
        </div>
        <div className="md:col-span-2">
          <button
            type="submit"
            className="inline-flex w-full items-center justify-center gap-1.5 rounded-xl bg-emerald-700 py-2 text-xs font-bold text-white hover:bg-emerald-800"
          >
            <BookPlus className="h-4 w-4" />
            Issue Copy
          </button>
        </div>
      </form>

      {/* Active & Past Loans */}
      <div className="rounded-2xl border border-stone-200 bg-white p-5 shadow-sm">
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-base font-bold text-stone-900">All Circulation Records</h2>
          <select
            value={loanFilter}
            onChange={(e) => setLoanFilter(e.target.value)}
            className="rounded-xl border border-stone-200 bg-white px-3 py-1.5 text-xs font-semibold"
          >
            <option value="">All Statuses</option>
            <option value="BORROWED">BORROWED</option>
            <option value="OVERDUE">OVERDUE</option>
            <option value="RETURNED">RETURNED</option>
          </select>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-stone-200 text-stone-400">
                <th className="py-2">Loan / Barcode</th>
                <th className="py-2">Title</th>
                <th className="py-2">Member</th>
                <th className="py-2">Due Date</th>
                <th className="py-2">Status / Fine</th>
                <th className="py-2">Return Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-stone-100">
              {loans.map((loan) => (
                <tr key={loan.id}>
                  <td className="py-2.5">
                    <div className="font-mono font-bold text-stone-800">{loan.loanCode}</div>
                    <div className="font-mono text-[11px] text-stone-400">{loan.copyBarcode}</div>
                  </td>
                  <td className="py-2.5 font-semibold text-stone-800">{loan.bookTitle}</td>
                  <td className="py-2.5">
                    <div>{loan.memberName}</div>
                    <div className="text-[11px] text-stone-400">{loan.memberCode}</div>
                  </td>
                  <td className="py-2.5">{formatDate(loan.dueAt)}</td>
                  <td className="py-2.5">
                    <span className={`rounded-full border px-2 py-0.5 font-semibold ${LOAN_STATUS_STYLES[loan.status]}`}>
                      {loan.status}
                    </span>
                    {loan.daysOverdue > 0 && (
                      <div className="mt-1 font-semibold text-rose-600">
                        {loan.daysOverdue}d · {formatCurrency(loan.estimatedOrAssessedFine)}
                      </div>
                    )}
                  </td>
                  <td className="py-2.5">
                    {loan.status !== 'RETURNED' ? (
                      <div className="flex items-center gap-2">
                        <select
                          value={returnConditions[loan.id] || 'GOOD'}
                          onChange={(e) =>
                            setReturnConditions((prev) => ({ ...prev, [loan.id]: e.target.value }))
                          }
                          className="rounded-lg border border-stone-200 bg-white px-2 py-1 text-[11px]"
                        >
                          <option value="GOOD">GOOD</option>
                          <option value="FAIR">FAIR</option>
                          <option value="DAMAGED">DAMAGED</option>
                        </select>
                        <button
                          type="button"
                          onClick={() => handleReturn(loan.id)}
                          className="inline-flex items-center gap-1 rounded-lg bg-stone-900 px-2.5 py-1 text-white hover:bg-emerald-700"
                        >
                          <CornerDownLeft className="h-3 w-3" /> Return
                        </button>
                      </div>
                    ) : (
                      <span className="text-stone-400">Returned {formatDate(loan.returnedAt)}</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Fines & Hold Queue */}
      <div className="grid gap-6 lg:grid-cols-2">
        <div className="rounded-2xl border border-stone-200 bg-white p-5 shadow-sm">
          <h2 className="mb-3 text-base font-bold text-stone-900">Fine Ledger</h2>
          <div className="space-y-2.5">
            {fines.map((f) => (
              <div key={f.id} className="flex items-center justify-between gap-3 rounded-xl border border-stone-100 p-3 text-xs">
                <div>
                  <div className="font-bold text-stone-800">
                    {f.memberName} · {formatCurrency(f.amount)} ({f.status})
                  </div>
                  <div className="text-stone-500">
                    {f.loanCode} — {f.bookTitle} ({f.daysOverdue}d late)
                  </div>
                </div>
                {f.status === 'UNPAID' && (
                  <div className="flex gap-1.5">
                    <button
                      type="button"
                      onClick={() => handlePayFine(f.id)}
                      className="inline-flex items-center gap-1 rounded-lg bg-emerald-700 px-2.5 py-1 font-semibold text-white hover:bg-emerald-800"
                    >
                      <CheckCircle2 className="h-3 w-3" /> Paid
                    </button>
                    <button
                      type="button"
                      onClick={() => handleWaiveFine(f.id)}
                      className="inline-flex items-center gap-1 rounded-lg border border-stone-200 px-2.5 py-1 font-semibold text-stone-700 hover:bg-stone-100"
                    >
                      <Ban className="h-3 w-3" /> Waive
                    </button>
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>

        <div className="rounded-2xl border border-stone-200 bg-white p-5 shadow-sm">
          <h2 className="mb-3 text-base font-bold text-stone-900">Active &amp; Recent Hold Queue</h2>
          <div className="space-y-2.5">
            {reservations.map((r) => (
              <div key={r.id} className="rounded-xl border border-stone-100 p-3 text-xs">
                <div className="flex items-center justify-between">
                  <span className="font-bold text-stone-800">{r.bookTitle}</span>
                  <span className="rounded-full bg-indigo-50 px-2 py-0.5 font-semibold text-indigo-700">
                    {r.status}
                  </span>
                </div>
                <div className="mt-1 text-stone-500">
                  Member: {r.memberName} ({r.memberCode})
                  {r.assignedCopyBarcode ? ` · Assigned Copy: ${r.assignedCopyBarcode}` : ''}
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
