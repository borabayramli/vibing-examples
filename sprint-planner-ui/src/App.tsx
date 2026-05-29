import { useState } from 'react';
import { AuthProvider, useAuth } from './context/AuthContext';
import { Header } from './components/layout/Header';
import { LoginPage } from './pages/LoginPage';
import { SprintBoard } from './pages/SprintBoard';
import { SprintManagement } from './pages/SprintManagement';
import { UserManagement } from './pages/UserManagement';

function AppContent() {
  const { isLoggedIn } = useAuth();
  const [currentPage, setCurrentPage] = useState('board');

  if (!isLoggedIn) {
    return <LoginPage />;
  }

  const renderPage = () => {
    switch (currentPage) {
      case 'board': return <SprintBoard />;
      case 'sprints': return <SprintManagement />;
      case 'users': return <UserManagement />;
      default: return <SprintBoard />;
    }
  };

  return (
    <>
      <Header currentPage={currentPage} onNavigate={setCurrentPage} />
      <main className="page">
        {renderPage()}
      </main>
    </>
  );
}

export function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  );
}
