import { useState, useEffect } from 'react';
import { User, UserRequest, Role } from '../types';
import { getUsers, createUser, updateUser, deleteUser } from '../services/userService';
import { Button } from '../components/common/Button';
import { Modal } from '../components/common/Modal';
import { Input } from '../components/common/Input';
import './UserManagement.css';

const ALL_ROLES: { value: Role; label: string }[] = [
  { value: 'DEVELOPER', label: 'Developer' },
  { value: 'ANALYST', label: 'Analist' },
  { value: 'TESTER', label: 'Tester' },
];

export function UserManagement() {
  const [users, setUsers] = useState<User[]>([]);
  const [showModal, setShowModal] = useState(false);
  const [editing, setEditing] = useState<User | null>(null);
  const [form, setForm] = useState<UserRequest>({
    fullName: '', email: '', password: '', roles: [], capacityHours: 40, active: true,
  });
  const [error, setError] = useState('');

  useEffect(() => { loadUsers(); }, []);

  const loadUsers = async () => {
    try {
      setUsers(await getUsers());
    } catch {
      console.error('Kullanıcılar yüklenemedi');
    }
  };

  const handleNew = () => {
    setEditing(null);
    setForm({ fullName: '', email: '', password: '', roles: [], capacityHours: 40, active: true });
    setShowModal(true);
  };

  const handleEdit = (user: User) => {
    setEditing(user);
    setForm({
      fullName: user.fullName,
      email: user.email,
      roles: user.roles,
      capacityHours: user.capacityHours,
      active: user.active,
    });
    setShowModal(true);
  };

  const handleSave = async () => {
    setError('');
    if (form.roles.length === 0) {
      setError('En az bir rol seçilmelidir');
      return;
    }
    try {
      if (editing) {
        await updateUser(editing.id, form);
      } else {
        await createUser(form);
      }
      setShowModal(false);
      loadUsers();
    } catch (err: unknown) {
      const apiErr = err as { error?: string };
      setError(apiErr?.error || 'Kayıt hatası');
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Kullanıcı silinecek, emin misiniz?')) return;
    try {
      await deleteUser(id);
      loadUsers();
    } catch (err: unknown) {
      const apiErr = err as { error?: string };
      alert(apiErr?.error || 'Silme hatası');
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: name === 'capacityHours' ? Number(value) : value,
    }));
  };

  const toggleRole = (role: Role) => {
    setForm((prev) => ({
      ...prev,
      roles: prev.roles.includes(role)
        ? prev.roles.filter((r) => r !== role)
        : [...prev.roles, role],
    }));
  };

  return (
    <div className="user-management">
      <div className="user-management__header">
        <h1 className="page__title">Kullanıcı Yönetimi</h1>
        <Button onClick={handleNew}>+ Yeni Kullanıcı</Button>
      </div>

      <div className="user-list">
        <table className="user-table">
          <thead>
            <tr>
              <th>Ad Soyad</th>
              <th>E-posta</th>
              <th>Roller</th>
              <th>Kapasite</th>
              <th>Durum</th>
              <th>İşlemler</th>
            </tr>
          </thead>
          <tbody>
            {users.map((user) => (
              <tr key={user.id}>
                <td>{user.fullName}</td>
                <td>{user.email}</td>
                <td>
                  <div className="user-table__roles">
                    {user.roles.map((r) => (
                      <span key={r} className={`badge badge--${r.toLowerCase()}`}>{r}</span>
                    ))}
                  </div>
                </td>
                <td>{user.capacityHours}s</td>
                <td>
                  <span className={`badge ${user.active ? 'badge--active' : 'badge--cancelled'}`}>
                    {user.active ? 'Aktif' : 'Pasif'}
                  </span>
                </td>
                <td>
                  <div className="user-table__actions">
                    <Button size="sm" variant="secondary" onClick={() => handleEdit(user)}>Düzenle</Button>
                    <Button size="sm" variant="danger" onClick={() => handleDelete(user.id)}>Sil</Button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showModal && (
        <Modal title={editing ? 'Kullanıcı Düzenle' : 'Yeni Kullanıcı'} isOpen={true} onClose={() => setShowModal(false)}>
          {error && <div className="task-detail__error">{error}</div>}
          <Input label="Ad Soyad" name="fullName" value={form.fullName} onChange={handleChange} required />
          <Input label="E-posta" name="email" type="email" value={form.email} onChange={handleChange} required />
          {!editing && (
            <Input label="Şifre" name="password" type="password" value={form.password || ''} onChange={handleChange} required />
          )}
          <Input label="Kapasite (saat)" name="capacityHours" type="number" value={form.capacityHours} onChange={handleChange} min={0} step="0.5" required />

          <div className="role-selector">
            <label className="input-group__label">Roller *</label>
            <div className="role-selector__options">
              {ALL_ROLES.map((role) => (
                <label key={role.value} className={`role-selector__chip ${form.roles.includes(role.value) ? 'role-selector__chip--selected' : ''}`}>
                  <input
                    type="checkbox"
                    checked={form.roles.includes(role.value)}
                    onChange={() => toggleRole(role.value)}
                  />
                  {role.label}
                </label>
              ))}
            </div>
          </div>

          <div className="task-detail__actions">
            <Button variant="secondary" onClick={() => setShowModal(false)}>İptal</Button>
            <Button onClick={handleSave}>Kaydet</Button>
          </div>
        </Modal>
      )}
    </div>
  );
}
