import { Navigate, Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import LoginPage from './pages/LoginPage.jsx';
import OAuthCallback from './pages/OAuthCallback.jsx';
import CourseListPage from './pages/CourseListPage.jsx';
import CreateCoursePage from './pages/CreateCoursePage.jsx';
import NotAuthorizedPage from './pages/NotAuthorizedPage.jsx';
import NotFoundPage from './pages/NotFoundPage.jsx';

export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/" element={<Navigate to="/courses" replace />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/oauth/callback" element={<OAuthCallback />} />
          <Route
            path="/courses"
            element={<ProtectedRoute><CourseListPage /></ProtectedRoute>}
          />
          <Route
            path="/courses/new"
            element={<ProtectedRoute role="ADMIN"><CreateCoursePage /></ProtectedRoute>}
          />
          <Route path="/not-authorized" element={<NotAuthorizedPage />} />
          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </main>
    </>
  );
}
