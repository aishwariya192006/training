import React, { useEffect, useState } from 'react';
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
} from 'recharts';
import { BarChart3, BookPlus, CopyPlus, Users, Plus } from 'lucide-react';
import { analyticsApi, authApi, catalogApi } from '../services/api';
import { useLibrary } from '../context/LibraryContext';
import { COPY_STATUS_STYLES, formatCurrency } from '../utils/formatters';

const PIE_COLORS = ['#10b981', '#f59e0b', '#6366f1', '#ef4444', '#78716c'];

export default function ManageAnalyticsPage() {
  const { user, isStaff, showToast } = useLibrary();
  const [tab, setTab] = useState('analytics');
  const [dashboard, setDashboard] = useState(null);
  const [categories, setCategories] = useState([]);
  const [books, setBooks] = useState([]);
  const [members, setMembers] = useState([]);

  const [newBook, setNewBook] = useState({
    isbn: '',
    title: '',
    author: '',
    publisher: '',
    publicationYear: 2024,
    shelfLocation: '',
    description: '',
    categoryId: '',
    initialCopies: 2,
  });

  const [newCopy, setNewCopy] = useState({
    bookId: '',
    barcode: '',
    conditionStatus: 'NEW',
    rackCode: '',
  });

  const loadAll = async () => {
    try {
      const [dash, cats, bks, mems] = await Promise.all([
        analyticsApi.dashboard(),
        catalogApi.listCategories(),
        catalogApi.listBooks({ activeOnly: false }),
        authApi.listMembers(),
      ]);
      setDashboard(dash);
      setCategories(cats);
      setBooks(bks);
      setMembers(mems);
      if (cats.length > 0 && !newBook.categoryId) {
        setNewBook((prev) => ({ ...prev, categoryId: String(cats[0].id) }));
      }
      if (bks.length > 0 && !newCopy.bookId) {
        setNewCopy((prev) => ({ ...prev, bookId: String(bks[0].id) }));
      }
    } catch {
      showToast('Failed to load management dashboard', 'error');
    }
  };

  useEffect(() => {
    if (isStaff) loadAll();
  }, [isStaff]);

  const handleCreateBook = async (e) => {
    e.preventDefault();
    try {
      await catalogApi.createBook({
        ...newBook,
        publicationYear: newBook.publicationYear ? Number(newBook.publicationYear) : null,
        categoryId: Number(newBook.categoryId),
        initialCopies: Number(newBook.initialCopies),
      });
      showToast('Book & physical copies added to catalog');
      setNewBook({
        isbn: '',
        title: '',
        author: '',
        publisher: '',
        publicationYear: 2024,
        shelfLocation: '',
        description: '',
        categoryId: categories[0]?.id ? String(categories[0].id) : '',
        initialCopies: 2,
      });
      loadAll();
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to add book', 'error');
    }
  };

  const handleAddCopy = async (e) => {
    e.preventDefault();
    try {
      await catalogApi.addCopy({
        bookId: Number(newCopy.bookId),
        barcode: newCopy.barcode,
        conditionStatus: newCopy.conditionStatus,
        rackCode: newCopy.rackCode,
      });
      showToast(`Added physical copy ${newCopy.barcode}`);
      setNewCopy((prev) => ({ ...prev, barcode: '', rackCode: '' }));
      loadAll();
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to add copy', 'error');
    }
  };

  const handleCopyStatusChange = async (copy, nextStatus) => {
    try {
      await catalogApi.updateCopy(copy.id, {
        conditionStatus: copy.conditionStatus,
        status: nextStatus,
        rackCode: copy.rackCode,
      });
      showToast(`Copy ${copy.barcode} set to ${nextStatus}`);
      loadAll();
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to update copy', 'error');
    }
  };

  const handleMemberUpdate = async (member, tier, status) => {
    try {
      await authApi.updateMember(member.id, {
        membershipTier: tier,
        accountStatus: status,
      });
      showToast(`Updated ${member.fullName}`);
      loadAll();
    } catch (err) {
      showToast(err.response?.data?.message || 'Member update failed', 'error');
    }
  };

  if (!user || !isStaff) {
    return (
      <div className="mx-auto max-w-xl px-4 py-16 text-center">
        <div className="rounded-2xl border border-stone-200 bg-white p-8">
          <h2 className="text-lg font-bold">Staff Access Required</h2>
        </div>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-7xl space-y-6 px-4 py-6 sm:px-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-stone-900">Library Inventory &amp; Analytics</h1>
          <p className="text-sm text-stone-500">Catalog titles, manage physical barcodes, adjust member tiers, and monitor circulation metrics.</p>
        </div>

        <div className="flex flex-wrap gap-2 rounded-xl border border-stone-200 bg-white p-1">
          {[
            { id: 'analytics', label: 'Analytics', icon: BarChart3 },
            { id: 'books', label: 'Books & Copies', icon: BookPlus },
            { id: 'members', label: 'Members', icon: Users },
          ].map((item) => {
            const Icon = item.icon;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setTab(item.id)}
                className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-semibold transition ${
                  tab === item.id ? 'bg-emerald-700 text-white' : 'text-stone-600 hover:bg-stone-100'
                }`}
              >
                <Icon className="h-3.5 w-3.5" />
                {item.label}
              </button>
            );
          })}
        </div>
      </div>

      {/* TAB 1: ANALYTICS */}
      {tab === 'analytics' && dashboard && (
        <div className="space-y-6">
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            <div className="rounded-2xl border border-stone-200 bg-white p-5 shadow-sm">
              <div className="text-xs font-semibold uppercase text-stone-400">Titles / Physical Copies</div>
              <div className="mt-1 text-2xl font-extrabold text-stone-900">
                {dashboard.totalBooks} / {dashboard.totalCopies}
              </div>
              <div className="mt-1 text-xs text-emerald-700">{dashboard.availableCopies} copies on shelf</div>
            </div>
            <div className="rounded-2xl border border-stone-200 bg-white p-5 shadow-sm">
              <div className="text-xs font-semibold uppercase text-stone-400">Active / Overdue Loans</div>
              <div className="mt-1 text-2xl font-extrabold text-stone-900">
                {dashboard.activeLoans} / <span className="text-rose-600">{dashboard.overdueLoans}</span>
              </div>
            </div>
            <div className="rounded-2xl border border-stone-200 bg-white p-5 shadow-sm">
              <div className="text-xs font-semibold uppercase text-stone-400">Active Hold Queue</div>
              <div className="mt-1 text-2xl font-extrabold text-indigo-700">{dashboard.pendingReservations}</div>
            </div>
            <div className="rounded-2xl border border-stone-200 bg-white p-5 shadow-sm">
              <div className="text-xs font-semibold uppercase text-stone-400">Unpaid Fines Total</div>
              <div className="mt-1 text-2xl font-extrabold text-amber-700">
                {formatCurrency(dashboard.unpaidFinesTotal)}
              </div>
            </div>
          </div>

          <div className="grid gap-6 lg:grid-cols-2">
            <div className="rounded-2xl border border-stone-200 bg-white p-5 shadow-sm">
              <h3 className="mb-4 text-sm font-bold text-stone-800">Physical Copies by Subject Category</h3>
              <div className="h-64">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={dashboard.booksByCategory}>
                    <XAxis dataKey="categoryName" tick={{ fontSize: 11 }} />
                    <YAxis tick={{ fontSize: 12 }} />
                    <Tooltip />
                    <Bar dataKey="copyCount" name="Physical Copies" fill="#047857" radius={[6, 6, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="rounded-2xl border border-stone-200 bg-white p-5 shadow-sm">
              <h3 className="mb-4 text-sm font-bold text-stone-800">Copy Inventory Status</h3>
              <div className="h-64">
                <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                    <Pie
                      data={dashboard.copiesByStatus.filter((s) => s.count > 0)}
                      dataKey="count"
                      nameKey="status"
                      cx="50%"
                      cy="50%"
                      outerRadius={85}
                      label={(e) => `${e.status} (${e.count})`}
                    >
                      {dashboard.copiesByStatus.map((entry, idx) => (
                        <Cell key={entry.status} fill={PIE_COLORS[idx % PIE_COLORS.length]} />
                      ))}
                    </Pie>
                    <Tooltip />
                  </PieChart>
                </ResponsiveContainer>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* TAB 2: BOOKS & PHYSICAL COPIES */}
      {tab === 'books' && (
        <div className="space-y-6">
          <div className="grid gap-6 lg:grid-cols-12">
            <form
              onSubmit={handleCreateBook}
              className="space-y-3 rounded-2xl border border-stone-200 bg-white p-5 shadow-sm lg:col-span-7"
            >
              <h3 className="flex items-center gap-1.5 text-base font-bold text-stone-900">
                <Plus className="h-4 w-4 text-emerald-700" />
                Catalog New Book
              </h3>
              <div className="grid grid-cols-2 gap-3">
                <input
                  required
                  placeholder="ISBN-13"
                  value={newBook.isbn}
                  onChange={(e) => setNewBook({ ...newBook, isbn: e.target.value })}
                  className="rounded-xl border border-stone-200 px-3 py-2 text-xs"
                />
                <input
                  required
                  placeholder="Author"
                  value={newBook.author}
                  onChange={(e) => setNewBook({ ...newBook, author: e.target.value })}
                  className="rounded-xl border border-stone-200 px-3 py-2 text-xs"
                />
              </div>
              <input
                required
                placeholder="Book Title"
                value={newBook.title}
                onChange={(e) => setNewBook({ ...newBook, title: e.target.value })}
                className="w-full rounded-xl border border-stone-200 px-3 py-2 text-xs"
              />
              <div className="grid grid-cols-3 gap-3">
                <select
                  value={newBook.categoryId}
                  onChange={(e) => setNewBook({ ...newBook, categoryId: e.target.value })}
                  className="rounded-xl border border-stone-200 bg-white px-3 py-2 text-xs"
                >
                  {categories.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name}
                    </option>
                  ))}
                </select>
                <input
                  required
                  placeholder="Shelf (e.g. B-301)"
                  value={newBook.shelfLocation}
                  onChange={(e) => setNewBook({ ...newBook, shelfLocation: e.target.value })}
                  className="rounded-xl border border-stone-200 px-3 py-2 text-xs"
                />
                <input
                  type="number"
                  min="1"
                  max="20"
                  placeholder="Copies"
                  value={newBook.initialCopies}
                  onChange={(e) => setNewBook({ ...newBook, initialCopies: e.target.value })}
                  className="rounded-xl border border-stone-200 px-3 py-2 text-xs"
                />
              </div>
              <textarea
                rows={2}
                placeholder="Description"
                value={newBook.description}
                onChange={(e) => setNewBook({ ...newBook, description: e.target.value })}
                className="w-full rounded-xl border border-stone-200 px-3 py-2 text-xs"
              />
              <button
                type="submit"
                className="w-full rounded-xl bg-emerald-700 py-2.5 text-xs font-bold text-white hover:bg-emerald-800"
              >
                Save Book &amp; Generate Barcodes
              </button>
            </form>

            <form
              onSubmit={handleAddCopy}
              className="space-y-3 rounded-2xl border border-stone-200 bg-white p-5 shadow-sm lg:col-span-5"
            >
              <h3 className="flex items-center gap-1.5 text-base font-bold text-stone-900">
                <CopyPlus className="h-4 w-4 text-emerald-700" />
                Register Physical Copy Barcode
              </h3>
              <select
                value={newCopy.bookId}
                onChange={(e) => setNewCopy({ ...newCopy, bookId: e.target.value })}
                className="w-full rounded-xl border border-stone-200 bg-white px-3 py-2 text-xs"
              >
                {books.map((b) => (
                  <option key={b.id} value={b.id}>
                    {b.title}
                  </option>
                ))}
              </select>
              <div className="grid grid-cols-2 gap-3">
                <input
                  required
                  placeholder="Barcode (e.g. LIB-9001)"
                  value={newCopy.barcode}
                  onChange={(e) => setNewCopy({ ...newCopy, barcode: e.target.value })}
                  className="rounded-xl border border-stone-200 px-3 py-2 text-xs"
                />
                <input
                  required
                  placeholder="Rack Code (e.g. RACK-B2)"
                  value={newCopy.rackCode}
                  onChange={(e) => setNewCopy({ ...newCopy, rackCode: e.target.value })}
                  className="rounded-xl border border-stone-200 px-3 py-2 text-xs"
                />
              </div>
              <select
                value={newCopy.conditionStatus}
                onChange={(e) => setNewCopy({ ...newCopy, conditionStatus: e.target.value })}
                className="w-full rounded-xl border border-stone-200 bg-white px-3 py-2 text-xs"
              >
                <option value="NEW">NEW</option>
                <option value="GOOD">GOOD</option>
                <option value="FAIR">FAIR</option>
              </select>
              <button
                type="submit"
                className="w-full rounded-xl bg-stone-900 py-2.5 text-xs font-bold text-white hover:bg-emerald-700"
              >
                Add Copy to Shelf
              </button>
            </form>
          </div>

          <div className="rounded-2xl border border-stone-200 bg-white p-5 shadow-sm">
            <h3 className="mb-3 text-base font-bold text-stone-900">Physical Copies Ledger</h3>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead>
                  <tr className="border-b border-stone-200 text-stone-400">
                    <th className="py-2">Barcode</th>
                    <th className="py-2">Book Title</th>
                    <th className="py-2">Rack</th>
                    <th className="py-2">Condition</th>
                    <th className="py-2">Status</th>
                    <th className="py-2">Quick Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-stone-100">
                  {books.flatMap((b) => b.copies || []).map((c) => (
                    <tr key={c.id}>
                      <td className="py-2 font-mono font-bold">{c.barcode}</td>
                      <td className="py-2">{c.bookTitle}</td>
                      <td className="py-2">{c.rackCode}</td>
                      <td className="py-2">{c.conditionStatus}</td>
                      <td className="py-2">
                        <span className={`rounded-full px-2 py-0.5 font-semibold ${COPY_STATUS_STYLES[c.status]}`}>
                          {c.status}
                        </span>
                      </td>
                      <td className="py-2">
                        {c.status !== 'BORROWED' && (
                          <select
                            value={c.status}
                            onChange={(e) => handleCopyStatusChange(c, e.target.value)}
                            className="rounded-lg border border-stone-200 bg-white px-2 py-1 text-[11px]"
                          >
                            <option value="AVAILABLE">AVAILABLE</option>
                            <option value="MAINTENANCE">MAINTENANCE</option>
                            <option value="LOST">LOST</option>
                          </select>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* TAB 3: MEMBERS */}
      {tab === 'members' && (
        <div className="rounded-2xl border border-stone-200 bg-white p-5 shadow-sm">
          <h3 className="mb-3 text-base font-bold text-stone-900">Library Members &amp; Borrowing Tiers</h3>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead>
                <tr className="border-b border-stone-200 text-stone-400">
                  <th className="py-2">Card Code</th>
                  <th className="py-2">Member</th>
                  <th className="py-2">Role</th>
                  <th className="py-2">Tier (Limit / Days)</th>
                  <th className="py-2">Account Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-stone-100">
                {members.map((m) => (
                  <tr key={m.id}>
                    <td className="py-2.5 font-mono font-semibold">{m.membershipCode}</td>
                    <td className="py-2.5">
                      <div className="font-semibold text-stone-900">{m.fullName}</div>
                      <div className="text-stone-400">{m.email}</div>
                    </td>
                    <td className="py-2.5">{m.role}</td>
                    <td className="py-2.5">
                      <select
                        value={m.membershipTier}
                        onChange={(e) => handleMemberUpdate(m, e.target.value, m.accountStatus)}
                        className="rounded-lg border border-stone-200 bg-white px-2 py-1"
                      >
                        <option value="STANDARD">STANDARD (3 / 14d)</option>
                        <option value="PREMIUM">PREMIUM (5 / 21d)</option>
                        <option value="FACULTY">FACULTY (8 / 30d)</option>
                      </select>
                    </td>
                    <td className="py-2.5">
                      <select
                        value={m.accountStatus}
                        onChange={(e) => handleMemberUpdate(m, m.membershipTier, e.target.value)}
                        className="rounded-lg border border-stone-200 bg-white px-2 py-1"
                      >
                        <option value="ACTIVE">ACTIVE</option>
                        <option value="SUSPENDED">SUSPENDED</option>
                      </select>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
