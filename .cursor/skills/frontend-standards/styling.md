# CSS Organizasyon Standartları

## BEM Metodolojisi

### Temel Yapı

```css
/* Block - bağımsız component */
.card { }

/* Element - block'un parçası (çift alt çizgi) */
.card__header { }
.card__body { }
.card__footer { }

/* Modifier - varyasyon (çift tire) */
.card--featured { }
.card--compact { }
.card__header--large { }
```

### Örnek: User Card

```css
/* UserCard.css */
.user-card {
  background: var(--color-white);
  border-radius: var(--border-radius);
  padding: var(--spacing-md);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.user-card__avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
}

.user-card__name {
  font-size: var(--font-size-lg);
  font-weight: 600;
  margin: var(--spacing-sm) 0;
}

.user-card__email {
  color: var(--color-secondary);
  font-size: var(--font-size-sm);
}

.user-card--highlighted {
  border: 2px solid var(--color-primary);
}

.user-card--compact {
  padding: var(--spacing-sm);
}

.user-card--compact .user-card__avatar {
  width: 40px;
  height: 40px;
}
```

## CSS Değişkenleri

### variables.css

```css
:root {
  /* Renkler */
  --color-primary: #3b82f6;
  --color-primary-hover: #2563eb;
  --color-secondary: #64748b;
  --color-success: #22c55e;
  --color-warning: #f59e0b;
  --color-error: #ef4444;
  
  --color-white: #ffffff;
  --color-black: #000000;
  --color-gray-100: #f1f5f9;
  --color-gray-200: #e2e8f0;
  --color-gray-300: #cbd5e1;
  --color-gray-500: #64748b;
  --color-gray-700: #334155;
  --color-gray-900: #0f172a;
  
  /* Tipografi */
  --font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
  --font-size-xs: 12px;
  --font-size-sm: 14px;
  --font-size-md: 16px;
  --font-size-lg: 20px;
  --font-size-xl: 24px;
  --font-size-2xl: 32px;
  
  --font-weight-normal: 400;
  --font-weight-medium: 500;
  --font-weight-semibold: 600;
  --font-weight-bold: 700;
  
  --line-height-tight: 1.25;
  --line-height-normal: 1.5;
  --line-height-relaxed: 1.75;
  
  /* Spacing */
  --spacing-xs: 4px;
  --spacing-sm: 8px;
  --spacing-md: 16px;
  --spacing-lg: 24px;
  --spacing-xl: 32px;
  --spacing-2xl: 48px;
  
  /* Border */
  --border-radius-sm: 4px;
  --border-radius: 8px;
  --border-radius-lg: 12px;
  --border-radius-full: 9999px;
  
  /* Shadows */
  --shadow-sm: 0 1px 2px rgba(0, 0, 0, 0.05);
  --shadow-md: 0 4px 6px rgba(0, 0, 0, 0.1);
  --shadow-lg: 0 10px 15px rgba(0, 0, 0, 0.1);
  
  /* Transitions */
  --transition-fast: 150ms ease;
  --transition-normal: 300ms ease;
}
```

## Dosya Organizasyonu

```
styles/
├── variables.css      # CSS değişkenleri
├── reset.css          # CSS reset/normalize
├── global.css         # Global stiller
└── utilities.css      # Utility class'lar (opsiyonel)

components/
├── Button/
│   ├── Button.tsx
│   └── Button.css     # Component'e özel stiller
└── Card/
    ├── Card.tsx
    └── Card.css
```

## Global Stiller

### reset.css

```css
*,
*::before,
*::after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

html {
  font-size: 16px;
  -webkit-font-smoothing: antialiased;
}

body {
  font-family: var(--font-family);
  font-size: var(--font-size-md);
  line-height: var(--line-height-normal);
  color: var(--color-gray-900);
  background-color: var(--color-gray-100);
}

img {
  max-width: 100%;
  display: block;
}

button {
  cursor: pointer;
  font: inherit;
}

a {
  color: inherit;
  text-decoration: none;
}

ul, ol {
  list-style: none;
}
```

## Responsive Design

```css
/* Mobile first yaklaşımı */
.container {
  padding: var(--spacing-md);
}

/* Tablet */
@media (min-width: 768px) {
  .container {
    padding: var(--spacing-lg);
    max-width: 720px;
    margin: 0 auto;
  }
}

/* Desktop */
@media (min-width: 1024px) {
  .container {
    max-width: 960px;
  }
}

/* Large desktop */
@media (min-width: 1280px) {
  .container {
    max-width: 1200px;
  }
}
```

## Kaçınılması Gerekenler

```css
/* ❌ Magic number kullanma */
.card {
  padding: 17px;
  margin-top: 23px;
}

/* ✅ CSS değişkenleri kullan */
.card {
  padding: var(--spacing-md);
  margin-top: var(--spacing-lg);
}

/* ❌ !important kullanmaktan kaçın */
.button {
  color: red !important;
}

/* ❌ Çok derin nesting */
.header .nav .menu .item .link { }

/* ✅ BEM ile düz tutun */
.nav__link { }

/* ❌ ID selector kullanma */
#main-button { }

/* ✅ Class kullan */
.main-button { }
```
