import React from 'react';
import { Link, NavLink } from 'react-router-dom';
import { BookOpen, BookMarked, ClipboardCheck, Library, LogOut, UserCircle } from 'lucide-react';
import { useLibrary } from '../context/LibraryContext';

export default function Navbar() {
  const { user, isStaff, logout, toast } = useLibrary();

  const linkClass = ({ isActive }) =>
    `inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-sm font-medium transition ${
      isActive ? 'bg-emerald-700 text-white shadow-sm' : 'text-stone-600 hover:bg-stone-100 hover:text-stone-900'
    }`;

  return (
    <>
      <header className="sticky top-0 z-40 border-b border-stone-200 bg-white/95 backdrop-blur">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-3 px-4 py-3 sm:px-6">
          <div className="flex items-center gap-6">
            <Link to="/" className="flex items-center gap-2.5 text-stone-900">
              <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-emerald-700 text-white shadow-sm">
                <BookOpen className="h-5 w-5" />
              </span>
              <div>
                <div className="text-base font-bold leading-tight tracking-tight">AthenaLMS</div>
                <div className="text-[11px] font-medium text-stone-500">Library Management System</div>
              </div>
            </Link>

            <nav className="hidden items-center gap-1 md:flex">
              <NavLink to="/" end className={linkClass}>
                Catalog
              </NavLink>
              {user && (
                <NavLink to="/my-loans" className={linkClass}>
                  <BookMarked className="h-4 w-4" />
                  My Loans &amp; Fines
                </NavLink>
              )}
              {isStaff && (
                <NavLink to="/desk" className={linkClass}>
                  <ClipboardCheck className="h-4 w-4" />
                  Librarian Desk
                </NavLink>
              )}
              {isStaff && (
                <NavLink to="/manage" className={linkClass}>
                  <Library className="h-4 w-4" />
                  Inventory &amp; Analytics
                </NavLink>
              )}
            </nav>
          </div>

          <div className="flex items-center gap-3">
            {user ? (
              <div className="flex items-center gap-3">
                <div className="hidden text-right sm:block">
                  <div className="text-xs font-semibold text-stone-800">{user.fullName}</div>
                  <div className="text-[11px] font-medium text-emerald-700">
                    {user.role} · {user.membershipCode} ({user.membershipTier})
                  </div>
                </div>
                <button
                  type="button"
                  onClick={logout}
                  className="inline-flex items-center gap-1 rounded-lg border border-stone-200 px-2.5 py-1.5 text-xs font-medium text-stone-600 hover:bg-rose-50 hover:text-rose-700"
                >
                  <LogOut className="h-3.5 w-3.5" />
                  <span className="hidden sm:inline">Logout</span>
                </button>
              </div>
            ) : (
              <Link
                to="/login"
                className="inline-flex items-center gap-1.5 rounded-lg bg-stone-900 px-3 py-1.5 text-sm font-medium text-white hover:bg-stone-800"
              >
                <UserCircle className="h-4 w-4" />
                Sign In
              </Link>
            )}
          </div>
        </div>
      </header>

      {toast && (
        <div className="fixed bottom-5 right-5 z-50">
          <div
            className={`rounded-xl px-4 py-3 text-sm font-medium shadow-lg ${
              toast.type === 'error'
                ? 'bg-rose-600 text-white'
                : toast.type === 'info'
                ? 'bg-stone-800 text-white'
                : 'bg-emerald-700 text-white'
            }`}
          >
            {toast.message}
          </div>
        </div>
      )}
    </>
  );
}
