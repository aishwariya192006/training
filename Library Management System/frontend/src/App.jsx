import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { LibraryProvider } from './context/LibraryContext';
import Navbar from './components/Navbar';
import CatalogPage from './pages/CatalogPage';
import MyLoansPage from './pages/MyLoansPage';
import LibrarianDeskPage from './pages/LibrarianDeskPage';
import ManageAnalyticsPage from './pages/ManageAnalyticsPage';
import LoginPage from './pages/LoginPage';

export default function App() {
  return (
    <BrowserRouter>
      <LibraryProvider>
        <div className="min-h-screen bg-stone-50">
          <Navbar />
          <main>
            <Routes>
              <Route path="/" element={<CatalogPage />} />
              <Route path="/my-loans" element={<MyLoansPage />} />
              <Route path="/desk" element={<LibrarianDeskPage />} />
              <Route path="/manage" element={<ManageAnalyticsPage />} />
              <Route path="/login" element={<LoginPage />} />
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </main>
        </div>
      </LibraryProvider>
    </BrowserRouter>
  );
}
