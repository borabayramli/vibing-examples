import { useAuth } from '../../context/AuthContext';
import './Header.css';

interface HeaderProps {
  currentPage: string;
  onNavigate: (page: string) => void;
}

export function Header({ currentPage, onNavigate }: HeaderProps) {
  const { user, logout } = useAuth();

  const navItems = [
    { key: 'board', label: 'Sprint Board' },
    { key: 'sprints', label: 'Sprint Yönetimi' },
    { key: 'users', label: 'Kullanıcılar' },
  ];

  return (
    <header className="header">
      <div className="header__container">
        <div className="header__brand" onClick={() => onNavigate('board')}>
          Sprint Planner
        </div>
        <nav className="header__nav">
          {navItems.map((item) => (
            <button
              key={item.key}
              className={`header__nav-item ${currentPage === item.key ? 'header__nav-item--active' : ''}`}
              onClick={() => onNavigate(item.key)}
            >
              {item.label}
            </button>
          ))}
        </nav>
        <div className="header__user">
          <span className="header__user-name">{user?.fullName}</span>
          <button className="header__logout" onClick={logout}>
            Çıkış
          </button>
        </div>
      </div>
    </header>
  );
}
