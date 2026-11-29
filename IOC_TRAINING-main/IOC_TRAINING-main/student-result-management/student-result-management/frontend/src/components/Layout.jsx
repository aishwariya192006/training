import { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  LayoutDashboard, GraduationCap, Users, BookOpen, ClipboardList, FileText,
  BarChart3, Settings, UserCircle, LogOut, Menu,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const MENUS = {
  ADMIN: [
    { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/students', label: 'Students', icon: GraduationCap },
    { to: '/faculty', label: 'Faculty', icon: Users },
    { to: '/subjects', label: 'Subjects', icon: BookOpen },
    { to: '/results', label: 'Results', icon: FileText },
    { to: '/reports', label: 'Reports', icon: BarChart3 },
    { to: '/settings', label: 'Grading Rules', icon: Settings },
  ],
  FACULTY: [
    { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/marks', label: 'Marks Entry', icon: ClipboardList },
    { to: '/reports', label: 'Reports', icon: BarChart3 },
  ],
  STUDENT: [
    { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/results', label: 'My Results', icon: FileText },
    { to: '/profile', label: 'My Profile', icon: UserCircle },
  ],
};

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="min-h-screen md:flex">
      {open && <div className="fixed inset-0 z-30 bg-slate-900/40 md:hidden" onClick={() => setOpen(false)} />}

      <aside
        className={`fixed inset-y-0 left-0 z-40 w-60 transform bg-blue-800 text-blue-50 transition-transform md:static md:translate-x-0 ${
          open ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex h-16 items-center gap-2 border-b border-blue-700 px-5 text-lg font-semibold">
          <GraduationCap /> Result System
        </div>
        <nav className="space-y-1 p-3">
          {MENUS[user.role].map(({ to, label, icon: Icon }) => (
            <NavLink
              key={to}
              to={to}
              onClick={() => setOpen(false)}
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-md px-3 py-2 text-sm ${isActive ? 'bg-white text-blue-800 font-medium' : 'hover:bg-blue-700'}`
              }
            >
              <Icon size={18} /> {label}
            </NavLink>
          ))}
        </nav>
      </aside>

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="flex h-16 items-center justify-between border-b border-slate-200 bg-white px-4 md:px-6">
          <button className="md:hidden" onClick={() => setOpen(true)}>
            <Menu />
          </button>
          <div className="hidden text-sm text-slate-500 md:block">College Examination Portal</div>
          <div className="flex items-center gap-4">
            <div className="text-right text-sm">
              <p className="font-medium text-slate-800">{user.name}</p>
              <p className="text-xs text-slate-500">{user.role}</p>
            </div>
            <button onClick={handleLogout} className="btn-secondary btn-sm" title="Logout">
              <LogOut size={14} /> Logout
            </button>
          </div>
        </header>
        <main className="flex-1 p-4 md:p-6">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
