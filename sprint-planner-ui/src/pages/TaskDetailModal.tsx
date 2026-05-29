import { useState, useEffect } from 'react';
import { Task, TaskRequest, TaskAssignmentRequest, User, Role } from '../types';
import { createTask, updateTask, deleteTask, assignUser, removeAssignment } from '../services/taskService';
import { getUsers } from '../services/userService';
import { Modal } from '../components/common/Modal';
import { Input, Textarea, Select } from '../components/common/Input';
import { Button } from '../components/common/Button';
import './TaskDetailModal.css';

interface TaskDetailModalProps {
  task: Task | null;
  sprintId?: number;
  onClose: () => void;
  onSaved: () => void;
}

const STATUS_OPTIONS = [
  { value: 'BACKLOG', label: 'Backlog' },
  { value: 'TODO', label: 'To Do' },
  { value: 'IN_PROGRESS', label: 'Devam Ediyor' },
  { value: 'IN_REVIEW', label: 'İncelemede' },
  { value: 'DONE', label: 'Tamamlandı' },
  { value: 'BLOCKED', label: 'Engelli' },
];

const PRIORITY_OPTIONS = [
  { value: 'LOW', label: 'Düşük' },
  { value: 'MEDIUM', label: 'Orta' },
  { value: 'HIGH', label: 'Yüksek' },
  { value: 'CRITICAL', label: 'Kritik' },
];

const ROLE_OPTIONS = [
  { value: 'DEVELOPER', label: 'Developer' },
  { value: 'ANALYST', label: 'Analist' },
  { value: 'TESTER', label: 'Tester' },
];

export function TaskDetailModal({ task, sprintId, onClose, onSaved }: TaskDetailModalProps) {
  const [form, setForm] = useState<TaskRequest>({
    title: '',
    description: '',
    sprintId: sprintId,
    status: 'BACKLOG',
    priority: 'MEDIUM',
    effortDeveloper: 0,
    effortAnalyst: 0,
    effortTester: 0,
  });
  const [users, setUsers] = useState<User[]>([]);
  const [assignUserId, setAssignUserId] = useState('');
  const [assignRole, setAssignRole] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (task) {
      setForm({
        title: task.title,
        description: task.description || '',
        sprintId: task.sprintId || sprintId,
        status: task.status,
        priority: task.priority,
        effortDeveloper: task.effortDeveloper,
        effortAnalyst: task.effortAnalyst,
        effortTester: task.effortTester,
      });
    }
    loadUsers();
  }, [task, sprintId]);

  const loadUsers = async () => {
    try {
      const data = await getUsers(true);
      setUsers(data);
    } catch {
      console.error('Kullanıcılar yüklenemedi');
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: ['effortDeveloper', 'effortAnalyst', 'effortTester'].includes(name)
        ? Number(value) || 0
        : value,
    }));
  };

  const handleSave = async () => {
    setError('');
    setSaving(true);
    try {
      if (task) {
        await updateTask(task.id, form);
      } else {
        await createTask(form);
      }
      onSaved();
    } catch (err: unknown) {
      const apiErr = err as { error?: string };
      setError(apiErr?.error || 'Kayıt sırasında hata oluştu');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!task) return;
    if (!confirm('Task silinecek, emin misiniz?')) return;
    setError('');
    try {
      await deleteTask(task.id);
      onSaved();
    } catch (err: unknown) {
      const apiErr = err as { error?: string };
      setError(apiErr?.error || 'Silme sırasında hata oluştu');
    }
  };

  const handleAssign = async () => {
    if (!task || !assignUserId || !assignRole) return;
    setError('');
    try {
      const request: TaskAssignmentRequest = {
        taskId: task.id,
        userId: Number(assignUserId),
        assignedRole: assignRole as Role,
      };
      await assignUser(request);
      setAssignUserId('');
      setAssignRole('');
      onSaved();
    } catch (err: unknown) {
      const apiErr = err as { error?: string };
      setError(apiErr?.error || 'Atama sırasında hata oluştu');
    }
  };

  const handleRemoveAssignment = async (assignmentId: number) => {
    try {
      await removeAssignment(assignmentId);
      onSaved();
    } catch {
      setError('Atama kaldırılamadı');
    }
  };

  const selectedUser = users.find((u) => u.id === Number(assignUserId));
  const availableRoles = selectedUser
    ? ROLE_OPTIONS.filter((r) => selectedUser.roles.includes(r.value as Role))
    : [];

  return (
    <Modal
      title={task ? 'Task Düzenle' : 'Yeni Task'}
      isOpen={true}
      onClose={onClose}
    >
      <div className="task-detail">
        {error && <div className="task-detail__error">{error}</div>}

        <Input
          label="Başlık"
          name="title"
          value={form.title}
          onChange={handleChange}
          required
        />

        <Textarea
          label="Açıklama"
          name="description"
          value={form.description || ''}
          onChange={handleChange}
        />

        <div className="task-detail__row">
          <Select
            label="Durum"
            name="status"
            value={form.status || ''}
            onChange={handleChange}
            options={STATUS_OPTIONS}
          />
          <Select
            label="Öncelik"
            name="priority"
            value={form.priority || ''}
            onChange={handleChange}
            options={PRIORITY_OPTIONS}
          />
        </div>

        <div className="task-detail__effort">
          <h4>Efor (Saat)</h4>
          <div className="task-detail__row">
            <Input
              label="Developer"
              name="effortDeveloper"
              type="number"
              value={form.effortDeveloper || 0}
              onChange={handleChange}
              min={0}
              step="0.5"
            />
            <Input
              label="Analist"
              name="effortAnalyst"
              type="number"
              value={form.effortAnalyst || 0}
              onChange={handleChange}
              min={0}
              step="0.5"
            />
            <Input
              label="Tester"
              name="effortTester"
              type="number"
              value={form.effortTester || 0}
              onChange={handleChange}
              min={0}
              step="0.5"
            />
          </div>
          <div className="task-detail__total-effort">
            Toplam: {(form.effortDeveloper || 0) + (form.effortAnalyst || 0) + (form.effortTester || 0)} saat
          </div>
        </div>

        <div className="task-detail__actions">
          {task?.deletable && (
            <Button variant="danger" onClick={handleDelete}>Sil</Button>
          )}
          <div className="task-detail__actions-right">
            <Button variant="secondary" onClick={onClose}>İptal</Button>
            <Button onClick={handleSave} disabled={saving}>
              {saving ? 'Kaydediliyor...' : 'Kaydet'}
            </Button>
          </div>
        </div>

        {task && (
          <div className="task-detail__assignments">
            <h4>Atamalar</h4>
            {task.assignments.length > 0 ? (
              <div className="assignment-list">
                {task.assignments.map((a) => (
                  <div key={a.id} className="assignment-item">
                    <span>{a.userFullName}</span>
                    <span className={`badge badge--${a.assignedRole.toLowerCase()}`}>{a.assignedRole}</span>
                    <button
                      className="assignment-item__remove"
                      onClick={() => handleRemoveAssignment(a.id)}
                    >
                      &times;
                    </button>
                  </div>
                ))}
              </div>
            ) : (
              <p className="task-detail__no-data">Henüz atama yok</p>
            )}

            <div className="task-detail__new-assignment">
              <Select
                label="Kullanıcı"
                name="assignUserId"
                value={assignUserId}
                onChange={(e) => { setAssignUserId(e.target.value); setAssignRole(''); }}
                options={users.map((u) => ({ value: String(u.id), label: u.fullName }))}
                placeholder="Kullanıcı seçin"
              />
              {assignUserId && (
                <Select
                  label="Rol"
                  name="assignRole"
                  value={assignRole}
                  onChange={(e) => setAssignRole(e.target.value)}
                  options={availableRoles}
                  placeholder="Rol seçin"
                />
              )}
              <Button size="sm" onClick={handleAssign} disabled={!assignUserId || !assignRole}>
                Ata
              </Button>
            </div>
          </div>
        )}
      </div>
    </Modal>
  );
}
