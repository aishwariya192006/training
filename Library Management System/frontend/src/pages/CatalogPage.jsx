import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Search, BookOpen, BookmarkPlus, Layers, CheckCircle2, Clock, X } from 'lucide-react';
import { catalogApi, circulationApi, reservationApi } from '../services/api';
import { useLibrary } from '../context/LibraryContext';
import { COPY_STATUS_STYLES } from '../utils/formatters';

export default function CatalogPage() {
  const { user, showToast } = useLibrary();
  const navigate = useNavigate();

  const [categories, setCategories] = useState([]);
  const [books, setBooks] = useState([]);
  const [selectedCategoryId, setSelectedCategoryId] = useState('');
  const [search, setSearch] = useState('');
  const [availableOnly, setAvailableOnly] = useState(false);
  const [loading, setLoading] = useState(true);
  const [selectedBook, setSelectedBook] = useState(null);
  const [busyBookId, setBusyBookId] = useState(null);

  const loadBooks = () => {
    setLoading(true);
    catalogApi
      .listBooks({
        categoryId: selectedCategoryId || undefined,
        search: search || undefined,
        availableOnly,
      })
      .then(setBooks)
      .catch(() => showToast('Failed to load catalog', 'error'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    catalogApi.listCategories().then(setCategories).catch(() => {});
  }, []);

  useEffect(() => {
    loadBooks();
  }, [selectedCategoryId, search, availableOnly]);

  const handleBorrow = async (book) => {
    if (!user) {
      showToast('Please sign in to borrow books', 'info');
      navigate('/login');
      return;
    }
    setBusyBookId(book.id);
    try {
      const loan = await circulationApi.selfBorrow(book.id);
      showToast(`Borrowed '${book.title}' (${loan.copyBarcode})`);
      loadBooks();
    } catch (err) {
      showToast(err.response?.data?.message || 'Could not borrow book', 'error');
    } finally {
      setBusyBookId(null);
    }
  };

  const handleReserve = async (book) => {
    if (!user) {
      showToast('Please sign in to place a reservation', 'info');
      navigate('/login');
      return;
    }
    setBusyBookId(book.id);
    try {
      await reservationApi.create(book.id);
      showToast(`Hold reservation placed for '${book.title}'`);
      loadBooks();
    } catch (err) {
      showToast(err.response?.data?.message || 'Could not place reservation', 'error');
    } finally {
      setBusyBookId(null);
    }
  };

  return (
    <div className="mx-auto max-w-7xl px-4 py-6 sm:px-6">
      <div className="mb-6 rounded-2xl bg-gradient-to-r from-emerald-950 via-emerald-900 to-stone-900 p-6 text-white shadow-md">
        <div className="flex flex-col justify-between gap-4 md:flex-row md:items-center">
          <div>
            <div className="inline-flex items-center gap-2 rounded-full bg-emerald-500/20 px-3 py-1 text-xs font-semibold text-emerald-200">
              <BookOpen className="h-3.5 w-3.5" />
              AthenaLMS Academic &amp; Technical Collection
            </div>
            <h1 className="mt-2 text-2xl font-bold tracking-tight sm:text-3xl">
              Library Catalog &amp; Physical Copy Availability
            </h1>
            <p className="mt-1 text-sm text-emerald-100/80">
              Search titles by ISBN or author, inspect real-time physical copy barcodes on shelves, borrow available copies, or join a hold queue.
            </p>
          </div>
          {user && (
            <div className="rounded-xl border border-white/15 bg-white/10 px-4 py-3 text-xs">
              <div className="text-emerald-200">Your Membership Tier</div>
              <div className="mt-0.5 text-sm font-bold">{user.membershipTier}</div>
              <div className="text-emerald-100/80">
                Max {user.maxBorrowLimit} active books · {user.loanDaysAllowed}-day loan window
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Filters */}
      <div className="mb-6 flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
        <div className="flex flex-1 flex-wrap items-center gap-3">
          <div className="relative flex-1 min-w-[240px] max-w-md">
            <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-stone-400" />
            <input
              type="text"
              placeholder="Search by title, author, or ISBN..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="w-full rounded-xl border border-stone-200 bg-white py-2 pl-9 pr-3 text-sm outline-none focus:border-emerald-600 focus:ring-2 focus:ring-emerald-100"
            />
          </div>
          <label className="inline-flex items-center gap-2 rounded-xl border border-stone-200 bg-white px-3 py-2 text-xs font-semibold text-stone-700">
            <input
              type="checkbox"
              checked={availableOnly}
              onChange={(e) => setAvailableOnly(e.target.checked)}
            />
            Available copies only
          </label>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={() => setSelectedCategoryId('')}
            className={`rounded-lg px-3 py-1.5 text-xs font-semibold transition ${
              selectedCategoryId === ''
                ? 'bg-stone-900 text-white'
                : 'border border-stone-200 bg-white text-stone-600 hover:bg-stone-100'
            }`}
          >
            All Subjects
          </button>
          {categories.map((c) => (
            <button
              key={c.id}
              type="button"
              onClick={() => setSelectedCategoryId(String(c.id))}
              className={`rounded-lg px-3 py-1.5 text-xs font-semibold transition ${
                selectedCategoryId === String(c.id)
                  ? 'bg-stone-900 text-white'
                  : 'border border-stone-200 bg-white text-stone-600 hover:bg-stone-100'
              }`}
            >
              {c.name}
            </button>
          ))}
        </div>
      </div>

      {/* Books Grid */}
      {loading ? (
        <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
          {[1, 2, 3].map((n) => (
            <div key={n} className="h-64 animate-pulse rounded-2xl border border-stone-200 bg-white" />
          ))}
        </div>
      ) : books.length === 0 ? (
        <div className="rounded-2xl border border-dashed border-stone-300 bg-white p-12 text-center text-sm text-stone-500">
          No books match your search filters.
        </div>
      ) : (
        <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
          {books.map((book) => {
            const hasAvailable = book.availableCopies > 0;
            return (
              <div
                key={book.id}
                className="flex flex-col justify-between rounded-2xl border border-stone-200 bg-white p-5 shadow-sm transition hover:shadow-md"
              >
                <div>
                  <div className="flex items-center justify-between gap-2">
                    <span className="rounded-md bg-emerald-50 px-2 py-0.5 text-[11px] font-semibold text-emerald-800">
                      {book.categoryName}
                    </span>
                    <span className="font-mono text-[11px] text-stone-400">
                      Shelf {book.shelfLocation}
                    </span>
                  </div>

                  <h3 className="mt-3 text-lg font-bold leading-snug text-stone-900">{book.title}</h3>
                  <div className="mt-0.5 text-xs font-semibold text-emerald-700">{book.author}</div>
                  <div className="mt-1 font-mono text-[11px] text-stone-400">
                    ISBN {book.isbn} {book.publicationYear ? `· ${book.publicationYear}` : ''}
                  </div>

                  <p className="mt-2.5 line-clamp-3 text-xs leading-relaxed text-stone-600">
                    {book.description}
                  </p>
                </div>

                <div className="mt-5 border-t border-stone-100 pt-4">
                  <div className="flex items-center justify-between text-xs">
                    {hasAvailable ? (
                      <span className="inline-flex items-center gap-1 font-semibold text-emerald-700">
                        <CheckCircle2 className="h-3.5 w-3.5" />
                        {book.availableCopies} of {book.totalCopies} copies available
                      </span>
                    ) : (
                      <span className="inline-flex items-center gap-1 font-semibold text-amber-700">
                        <Clock className="h-3.5 w-3.5" />
                        0 of {book.totalCopies} available ({book.pendingReservations} in queue)
                      </span>
                    )}
                  </div>

                  <div className="mt-3.5 flex gap-2">
                    {hasAvailable ? (
                      <button
                        type="button"
                        disabled={busyBookId === book.id}
                        onClick={() => handleBorrow(book)}
                        className="inline-flex flex-1 items-center justify-center gap-1.5 rounded-xl bg-emerald-700 px-3 py-2 text-xs font-semibold text-white hover:bg-emerald-800 disabled:opacity-50"
                      >
                        <BookOpen className="h-3.5 w-3.5" />
                        {busyBookId === book.id ? 'Borrowing...' : 'Borrow Book'}
                      </button>
                    ) : (
                      <button
                        type="button"
                        disabled={busyBookId === book.id}
                        onClick={() => handleReserve(book)}
                        className="inline-flex flex-1 items-center justify-center gap-1.5 rounded-xl bg-amber-600 px-3 py-2 text-xs font-semibold text-white hover:bg-amber-700 disabled:opacity-50"
                      >
                        <BookmarkPlus className="h-3.5 w-3.5" />
                        {busyBookId === book.id ? 'Reserving...' : 'Place Hold'}
                      </button>
                    )}
                    <button
                      type="button"
                      onClick={() => setSelectedBook(book)}
                      title="Inspect physical copies"
                      className="inline-flex items-center justify-center rounded-xl border border-stone-200 px-2.5 py-2 text-xs font-medium text-stone-600 hover:bg-stone-50"
                    >
                      <Layers className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Physical Copies Modal */}
      {selectedBook && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-stone-900/50 p-4">
          <div className="w-full max-w-xl rounded-2xl bg-white p-6 shadow-xl">
            <div className="flex items-start justify-between">
              <div>
                <h2 className="text-lg font-bold text-stone-900">{selectedBook.title}</h2>
                <p className="text-xs text-stone-500">
                  {selectedBook.author} · Shelf {selectedBook.shelfLocation}
                </p>
              </div>
              <button
                type="button"
                onClick={() => setSelectedBook(null)}
                className="rounded-lg p-1 text-stone-400 hover:bg-stone-100"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <table className="mt-4 w-full text-left text-xs">
              <thead>
                <tr className="border-b border-stone-200 text-stone-400">
                  <th className="py-2">Barcode</th>
                  <th className="py-2">Rack</th>
                  <th className="py-2">Condition</th>
                  <th className="py-2">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-stone-100">
                {selectedBook.copies?.map((c) => (
                  <tr key={c.id}>
                    <td className="py-2 font-mono font-semibold text-stone-800">{c.barcode}</td>
                    <td className="py-2 text-stone-600">{c.rackCode}</td>
                    <td className="py-2">{c.conditionStatus}</td>
                    <td className="py-2">
                      <span className={`rounded-full px-2 py-0.5 font-semibold ${COPY_STATUS_STYLES[c.status]}`}>
                        {c.status}
                      </span>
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
