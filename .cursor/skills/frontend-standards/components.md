# React Component Patterns

## Temel Component Yapısı

```tsx
// Component dosya sıralaması
import { useState, useEffect } from 'react';  // 1. React imports
import { useAuth } from '../hooks/useAuth';    // 2. Custom hooks
import { fetchUser } from '../services/api';   // 3. Services
import { User } from '../types';               // 4. Types
import './UserProfile.css';                    // 5. Styles

// Interface tanımı
interface UserProfileProps {
  userId: string;
  showEmail?: boolean;
  onEdit?: (user: User) => void;
}

// Named export tercih et
export function UserProfile({ 
  userId, 
  showEmail = true,
  onEdit 
}: UserProfileProps) {
  // State tanımları
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Effects
  useEffect(() => {
    setIsLoading(true);
    fetchUser(userId)
      .then(setUser)
      .catch((err) => setError(err.message))
      .finally(() => setIsLoading(false));
  }, [userId]);

  // Early returns
  if (isLoading) return <div className="loading">Yükleniyor...</div>;
  if (error) return <div className="error">{error}</div>;
  if (!user) return null;

  // Event handlers
  function handleEditClick() {
    onEdit?.(user);
  }

  // Render
  return (
    <div className="user-profile">
      <h2 className="user-profile__name">{user.name}</h2>
      {showEmail && <p className="user-profile__email">{user.email}</p>}
      <button onClick={handleEditClick}>Düzenle</button>
    </div>
  );
}
```

## Custom Hooks

```tsx
// hooks/useFetch.ts
import { useState, useEffect } from 'react';

interface UseFetchResult<T> {
  data: T | null;
  isLoading: boolean;
  error: string | null;
  refetch: () => void;
}

export function useFetch<T>(url: string): UseFetchResult<T> {
  const [data, setData] = useState<T | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  async function fetchData() {
    setIsLoading(true);
    setError(null);
    
    try {
      const response = await fetch(url);
      if (!response.ok) throw new Error('Bir hata oluştu');
      const json = await response.json();
      setData(json);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Bilinmeyen hata');
    } finally {
      setIsLoading(false);
    }
  }

  useEffect(() => {
    fetchData();
  }, [url]);

  return { data, isLoading, error, refetch: fetchData };
}

// Kullanım
function UserList() {
  const { data: users, isLoading, error } = useFetch<User[]>('/api/users');
  
  if (isLoading) return <Loading />;
  if (error) return <Error message={error} />;
  
  return <List items={users} />;
}
```

## Form Handling

```tsx
interface LoginFormData {
  email: string;
  password: string;
}

export function LoginForm() {
  const [formData, setFormData] = useState<LoginFormData>({
    email: '',
    password: '',
  });
  const [errors, setErrors] = useState<Partial<LoginFormData>>({});
  const [isSubmitting, setIsSubmitting] = useState(false);

  function handleChange(e: React.ChangeEvent<HTMLInputElement>) {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
    // Clear error when user types
    setErrors((prev) => ({ ...prev, [name]: undefined }));
  }

  function validate(): boolean {
    const newErrors: Partial<LoginFormData> = {};
    
    if (!formData.email) {
      newErrors.email = 'E-posta zorunludur';
    } else if (!/\S+@\S+\.\S+/.test(formData.email)) {
      newErrors.email = 'Geçerli bir e-posta girin';
    }
    
    if (!formData.password) {
      newErrors.password = 'Şifre zorunludur';
    } else if (formData.password.length < 8) {
      newErrors.password = 'Şifre en az 8 karakter olmalı';
    }
    
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!validate()) return;
    
    setIsSubmitting(true);
    try {
      await login(formData);
    } catch (err) {
      setErrors({ email: 'Giriş başarısız' });
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <form onSubmit={handleSubmit} className="login-form">
      <div className="form-field">
        <label htmlFor="email">E-posta</label>
        <input
          id="email"
          name="email"
          type="email"
          value={formData.email}
          onChange={handleChange}
          className={errors.email ? 'input--error' : ''}
        />
        {errors.email && <span className="error-text">{errors.email}</span>}
      </div>
      
      <div className="form-field">
        <label htmlFor="password">Şifre</label>
        <input
          id="password"
          name="password"
          type="password"
          value={formData.password}
          onChange={handleChange}
          className={errors.password ? 'input--error' : ''}
        />
        {errors.password && <span className="error-text">{errors.password}</span>}
      </div>
      
      <button type="submit" disabled={isSubmitting}>
        {isSubmitting ? 'Giriş yapılıyor...' : 'Giriş Yap'}
      </button>
    </form>
  );
}
```

## Conditional Rendering

```tsx
// ✅ Early return kullan
function UserProfile({ user }: { user: User | null }) {
  if (!user) return <EmptyState />;
  
  return <div>{user.name}</div>;
}

// ✅ && operatörü - basit koşullar için
function Notification({ count }: { count: number }) {
  return (
    <div>
      {count > 0 && <Badge count={count} />}
    </div>
  );
}

// ✅ Ternary - iki durum için
function Button({ isLoading }: { isLoading: boolean }) {
  return (
    <button disabled={isLoading}>
      {isLoading ? 'Yükleniyor...' : 'Gönder'}
    </button>
  );
}

// ✅ Object mapping - çok durum için
const statusComponents = {
  loading: <LoadingSpinner />,
  error: <ErrorMessage />,
  success: <SuccessMessage />,
  idle: null,
};

function StatusDisplay({ status }: { status: keyof typeof statusComponents }) {
  return statusComponents[status];
}
```

## List Rendering

```tsx
interface User {
  id: string;
  name: string;
  email: string;
}

function UserList({ users }: { users: User[] }) {
  if (users.length === 0) {
    return <p className="empty-state">Kullanıcı bulunamadı</p>;
  }

  return (
    <ul className="user-list">
      {users.map((user) => (
        <li key={user.id} className="user-list__item">
          <UserCard user={user} />
        </li>
      ))}
    </ul>
  );
}

// ❌ Index'i key olarak kullanma (sıralama değişebiliyorsa)
{users.map((user, index) => <UserCard key={index} user={user} />)}

// ✅ Unique ID kullan
{users.map((user) => <UserCard key={user.id} user={user} />)}
```

## Composition Pattern

```tsx
// Card component with slots
interface CardProps {
  children: React.ReactNode;
  className?: string;
}

function Card({ children, className }: CardProps) {
  return <div className={`card ${className ?? ''}`}>{children}</div>;
}

function CardHeader({ children }: { children: React.ReactNode }) {
  return <div className="card__header">{children}</div>;
}

function CardBody({ children }: { children: React.ReactNode }) {
  return <div className="card__body">{children}</div>;
}

function CardFooter({ children }: { children: React.ReactNode }) {
  return <div className="card__footer">{children}</div>;
}

// Namespace olarak export et
Card.Header = CardHeader;
Card.Body = CardBody;
Card.Footer = CardFooter;

export { Card };

// Kullanım
<Card>
  <Card.Header>
    <h3>Başlık</h3>
  </Card.Header>
  <Card.Body>
    <p>İçerik buraya</p>
  </Card.Body>
  <Card.Footer>
    <button>Kaydet</button>
  </Card.Footer>
</Card>
```
