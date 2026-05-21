---
name: frontend-standards
description: React ve TypeScript projelerinde kod yazım standartlarını uygular. Component yapısı, adlandırma kuralları, CSS organizasyonu ve TypeScript kullanımını içerir. Frontend kodu yazarken veya review ederken kullan.
---

# Frontend Kod Standartları (React + TypeScript)

## Adlandırma Kuralları

| Tip | Format | Örnek |
|-----|--------|-------|
| Component | PascalCase | `UserProfile`, `NavBar` |
| Hook | camelCase, "use" ile başla | `useAuth`, `useFetch` |
| Fonksiyon | camelCase | `handleClick`, `formatDate` |
| Değişken | camelCase | `userName`, `isLoading` |
| Sabit | SCREAMING_SNAKE_CASE | `API_URL`, `MAX_ITEMS` |
| CSS class | kebab-case | `user-profile`, `nav-bar` |
| Dosya (component) | PascalCase | `UserProfile.tsx` |
| Dosya (hook/util) | camelCase | `useAuth.ts`, `formatDate.ts` |

## Proje Yapısı

```
src/
├── components/           # Yeniden kullanılabilir componentler
│   ├── common/          # Button, Input, Modal vb.
│   └── layout/          # Header, Footer, Sidebar
├── pages/               # Sayfa componentleri
├── hooks/               # Custom hook'lar
├── services/            # API çağrıları
├── types/               # TypeScript type tanımları
├── utils/               # Yardımcı fonksiyonlar
├── constants/           # Sabit değerler
├── styles/              # Global CSS dosyaları
│   ├── variables.css    # CSS değişkenleri
│   ├── reset.css        # CSS reset
│   └── global.css       # Global stiller
└── assets/              # Resimler, fontlar
```

## Component Yapısı

```tsx
// UserProfile.tsx
import { useState, useEffect } from 'react';
import './UserProfile.css';

interface UserProfileProps {
  userId: string;
  onUpdate?: (user: User) => void;
}

export function UserProfile({ userId, onUpdate }: UserProfileProps) {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    fetchUser(userId).then(setUser).finally(() => setIsLoading(false));
  }, [userId]);

  if (isLoading) return <div className="loading">Yükleniyor...</div>;
  if (!user) return <div className="error">Kullanıcı bulunamadı</div>;

  return (
    <div className="user-profile">
      <h2 className="user-profile__name">{user.name}</h2>
      <p className="user-profile__email">{user.email}</p>
    </div>
  );
}
```

## TypeScript Kuralları

Detaylı açıklamalar için [typescript.md](typescript.md) dosyasına bak.

### Temel Kurallar

- **`any` kullanma:** Her zaman tip tanımla
- **Interface vs Type:** Object tipleri için `interface`, union/intersection için `type`
- **Props tipi:** Component adı + `Props` (örn: `UserProfileProps`)
- **Optional props:** `?` kullan, default değer ver

```tsx
// ✅ Doğru
interface ButtonProps {
  label: string;
  variant?: 'primary' | 'secondary';
  onClick: () => void;
}

// ❌ Yanlış
function Button(props: any) { }
```

## CSS Organizasyonu

Detaylı açıklamalar için [styling.md](styling.md) dosyasına bak.

### BEM Metodolojisi

```css
/* Block */
.user-card { }

/* Block__Element */
.user-card__title { }
.user-card__avatar { }

/* Block--Modifier */
.user-card--highlighted { }
.user-card__title--large { }
```

### CSS Değişkenleri

```css
/* variables.css */
:root {
  --color-primary: #3b82f6;
  --color-secondary: #64748b;
  --color-error: #ef4444;
  --color-success: #22c55e;
  
  --spacing-xs: 4px;
  --spacing-sm: 8px;
  --spacing-md: 16px;
  --spacing-lg: 24px;
  
  --font-size-sm: 14px;
  --font-size-md: 16px;
  --font-size-lg: 20px;
  
  --border-radius: 8px;
}
```

## Component Patterns

Detaylı açıklamalar için [components.md](components.md) dosyasına bak.

### Temel Prensipler

- **Tek sorumluluk:** Her component tek bir iş yapsın
- **Props drilling kaçın:** 3+ seviye geçiyorsa Context veya composition kullan
- **Early return:** Loading/error durumlarını önce kontrol et
- **Controlled components:** Form elemanlarını kontrollü tut

## Hızlı Kontrol Listesi

- [ ] Component ve dosya adları PascalCase mi?
- [ ] Props için interface tanımlanmış mı?
- [ ] `any` tipi kullanılmamış mı?
- [ ] CSS class'ları BEM formatında mı?
- [ ] CSS değişkenleri kullanılmış mı (magic number yok)?
- [ ] Loading ve error durumları ele alınmış mı?
