import React, { createContext, useCallback, useContext, useState } from 'react';

const LibraryContext = createContext(null);

export function LibraryProvider({ children }) {
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('lms_user');
    return raw ? JSON.parse(raw) : null;
  });
  const [toast, setToast] = useState(null);

  const showToast = useCallback((message, type = 'success') => {
    setToast({ message, type, id: Date.now() });
    setTimeout(() => {
      setToast((prev) => (prev && Date.now() - prev.id >= 3400 ? null : prev));
    }, 3500);
  }, []);

  const loginSuccess = (authData) => {
    localStorage.setItem('lms_token', authData.accessToken);
    localStorage.setItem('lms_user', JSON.stringify(authData.user));
    setUser(authData.user);
  };

  const logout = () => {
    localStorage.removeItem('lms_token');
    localStorage.removeItem('lms_user');
    setUser(null);
    showToast('Signed out', 'info');
  };

  const isStaff = user?.role === 'ADMIN' || user?.role === 'LIBRARIAN';

  return (
    <LibraryContext.Provider value={{ user, isStaff, loginSuccess, logout, toast, showToast }}>
      {children}
    </LibraryContext.Provider>
  );
}

export function useLibrary() {
  return useContext(LibraryContext);
}
