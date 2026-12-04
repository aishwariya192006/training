import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { vi, describe, it, expect, beforeEach } from 'vitest';
import CatalogPage from '../pages/CatalogPage';
import { LibraryProvider } from '../context/LibraryContext';
import { catalogApi } from '../services/api';

vi.mock('../services/api', () => ({
  catalogApi: { listCategories: vi.fn(), listBooks: vi.fn() },
  circulationApi: { selfBorrow: vi.fn() },
  reservationApi: { create: vi.fn() },
}));

describe('CatalogPage', () => {
  beforeEach(() => {
    localStorage.clear();
    catalogApi.listCategories.mockResolvedValue([
      { id: 1, name: 'Computer Science', code: 'CS' },
    ]);
    catalogApi.listBooks.mockResolvedValue([
      {
        id: 1,
        isbn: '978-0134685991',
        title: 'Effective Java',
        author: 'Joshua Bloch',
        publicationYear: 2018,
        shelfLocation: 'A-101',
        description: 'Best practices for Java platform.',
        categoryName: 'Computer Science',
        totalCopies: 3,
        availableCopies: 2,
        pendingReservations: 0,
        copies: [],
      },
      {
        id: 2,
        isbn: '978-1449373320',
        title: 'Designing Data-Intensive Applications',
        author: 'Martin Kleppmann',
        publicationYear: 2017,
        shelfLocation: 'B-204',
        description: 'Distributed data systems.',
        categoryName: 'Software Architecture',
        totalCopies: 2,
        availableCopies: 0,
        pendingReservations: 1,
        copies: [],
      },
    ]);
  });

  it('renders available copy counts and hold queue state', async () => {
    render(
      <MemoryRouter>
        <LibraryProvider>
          <CatalogPage />
        </LibraryProvider>
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText('Effective Java')).toBeInTheDocument();
      expect(screen.getByText('2 of 3 copies available')).toBeInTheDocument();
      expect(screen.getByText('0 of 2 available (1 in queue)')).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /Borrow Book/i })).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /Place Hold/i })).toBeInTheDocument();
    });
  });
});
