import { Navigate, Route, Routes } from 'react-router-dom';
import Layout from './components/Layout';
import { ProtectedRoute, RoleRoute } from './components/ProtectedRoute';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import StudentManagement from './pages/StudentManagement';
import FacultyManagement from './pages/FacultyManagement';
import SubjectManagement from './pages/SubjectManagement';
import MarksEntry from './pages/MarksEntry';
import ResultPage from './pages/ResultPage';
import StudentProfile from './pages/StudentProfile';
import Reports from './pages/Reports';
import GradingRules from './pages/GradingRules';

const only = (roles, el) => <RoleRoute roles={roles}>{el}</RoleRoute>;

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route element={<ProtectedRoute><Layout /></ProtectedRoute>}>
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/students" element={only(['ADMIN'], <StudentManagement />)} />
        <Route path="/faculty" element={only(['ADMIN'], <FacultyManagement />)} />
        <Route path="/subjects" element={only(['ADMIN'], <SubjectManagement />)} />
        <Route path="/marks" element={only(['FACULTY'], <MarksEntry />)} />
        <Route path="/results" element={only(['ADMIN', 'STUDENT'], <ResultPage />)} />
        <Route path="/profile" element={only(['STUDENT'], <StudentProfile />)} />
        <Route path="/reports" element={only(['ADMIN', 'FACULTY'], <Reports />)} />
        <Route path="/settings" element={only(['ADMIN'], <GradingRules />)} />
      </Route>
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
}
