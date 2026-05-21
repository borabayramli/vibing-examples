# TypeScript Standartları

## Tip Tanımları

### Interface vs Type

```tsx
// Interface - object tipleri için tercih et
interface User {
  id: string;
  name: string;
  email: string;
}

// Interface - extend edilebilir
interface AdminUser extends User {
  permissions: string[];
}

// Type - union ve intersection için
type Status = 'idle' | 'loading' | 'success' | 'error';
type ButtonVariant = 'primary' | 'secondary' | 'danger';

// Type - utility types için
type PartialUser = Partial<User>;
type UserWithoutId = Omit<User, 'id'>;
```

### Props Tipleri

```tsx
// Component props
interface ButtonProps {
  children: React.ReactNode;
  variant?: 'primary' | 'secondary';
  size?: 'sm' | 'md' | 'lg';
  disabled?: boolean;
  onClick?: () => void;
}

// Default değerler ile
function Button({
  children,
  variant = 'primary',
  size = 'md',
  disabled = false,
  onClick,
}: ButtonProps) {
  return (
    <button 
      className={`btn btn--${variant} btn--${size}`}
      disabled={disabled}
      onClick={onClick}
    >
      {children}
    </button>
  );
}
```

### Event Tipleri

```tsx
// Form events
function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
  e.preventDefault();
}

// Input change
function handleChange(e: React.ChangeEvent<HTMLInputElement>) {
  setValue(e.target.value);
}

// Click events
function handleClick(e: React.MouseEvent<HTMLButtonElement>) {
  console.log(e.currentTarget);
}

// Keyboard events
function handleKeyDown(e: React.KeyboardEvent<HTMLInputElement>) {
  if (e.key === 'Enter') {
    submit();
  }
}
```

## State Tipleri

```tsx
// Basit state
const [count, setCount] = useState<number>(0);
const [name, setName] = useState<string>('');

// Object state
interface FormData {
  email: string;
  password: string;
}

const [formData, setFormData] = useState<FormData>({
  email: '',
  password: '',
});

// Nullable state
const [user, setUser] = useState<User | null>(null);

// Array state
const [items, setItems] = useState<Item[]>([]);
```

## API Response Tipleri

```tsx
// API response wrapper
interface ApiResponse<T> {
  data: T;
  status: number;
  message?: string;
}

// Pagination response
interface PaginatedResponse<T> {
  items: T[];
  total: number;
  page: number;
  pageSize: number;
  hasMore: boolean;
}

// Kullanım
async function fetchUsers(): Promise<ApiResponse<User[]>> {
  const response = await fetch('/api/users');
  return response.json();
}
```

## Generic Components

```tsx
// Generic list component
interface ListProps<T> {
  items: T[];
  renderItem: (item: T) => React.ReactNode;
  keyExtractor: (item: T) => string;
}

function List<T>({ items, renderItem, keyExtractor }: ListProps<T>) {
  return (
    <ul>
      {items.map((item) => (
        <li key={keyExtractor(item)}>{renderItem(item)}</li>
      ))}
    </ul>
  );
}

// Kullanım
<List
  items={users}
  renderItem={(user) => <span>{user.name}</span>}
  keyExtractor={(user) => user.id}
/>
```

## Utility Types

```tsx
// Partial - tüm property'leri optional yapar
type PartialUser = Partial<User>;

// Required - tüm property'leri zorunlu yapar
type RequiredUser = Required<User>;

// Pick - belirli property'leri seçer
type UserName = Pick<User, 'name' | 'email'>;

// Omit - belirli property'leri çıkarır
type UserWithoutId = Omit<User, 'id'>;

// Record - key-value map
type UserMap = Record<string, User>;

// ReturnType - fonksiyon dönüş tipini alır
type FetchResult = ReturnType<typeof fetchUser>;
```

## Kaçınılması Gerekenler

```tsx
// ❌ any kullanma
function process(data: any) { }

// ✅ unknown kullan, sonra type guard ile kontrol et
function process(data: unknown) {
  if (typeof data === 'string') {
    console.log(data.toUpperCase());
  }
}

// ❌ Type assertion'ı gereksiz kullanma
const user = data as User;

// ✅ Type guard kullan
function isUser(data: unknown): data is User {
  return (
    typeof data === 'object' &&
    data !== null &&
    'id' in data &&
    'name' in data
  );
}

// ❌ Non-null assertion (!) dikkatli kullan
const name = user!.name;

// ✅ Optional chaining tercih et
const name = user?.name ?? 'Unknown';
```
