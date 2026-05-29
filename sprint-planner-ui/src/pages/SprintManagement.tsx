import { useState, useEffect } from 'react';
import { Sprint, SprintRequest } from '../types';
import { getSprints, createSprint, updateSprint, deleteSprint, activateSprint, completeSprint } from '../services/sprintService';
import { Button } from '../components/common/Button';
import { Modal } from '../components/common/Modal';
import { Input, Textarea } from '../components/common/Input';
import './SprintManagement.css';

export function SprintManagement() {
  const [sprints, setSprints] = useState<Sprint[]>([]);
  const [showModal, setShowModal] = useState(false);
  const [editing, setEditing] = useState<Sprint | null>(null);
  const [form, setForm] = useState<SprintRequest>({ name: '', startDate: '', endDate: '' });
  const [error, setError] = useState('');

  useEffect(() => { loadSprints(); }, []);

  const loadSprints = async () => {
    try {
      setSprints(await getSprints());
    } catch {
      console.error('Sprintler yüklenemedi');
    }
  };

  const handleNew = () => {
    setEditing(null);
    const today = new Date();
    const endDate = new Date(today);
    endDate.setDate(endDate.getDate() + 14);
    setForm({
      name: '',
      goal: '',
      startDate: today.toISOString().split('T')[0],
      endDate: endDate.toISOString().split('T')[0],
    });
    setShowModal(true);
  };

  const handleEdit = (sprint: Sprint) => {
    setEditing(sprint);
    setForm({
      name: sprint.name,
      goal: sprint.goal,
      startDate: sprint.startDate,
      endDate: sprint.endDate,
    });
    setShowModal(true);
  };

  const handleSave = async () => {
    setError('');
    try {
      if (editing) {
        await updateSprint(editing.id, form);
      } else {
        await createSprint(form);
      }
      setShowModal(false);
      loadSprints();
    } catch (err: unknown) {
      const apiErr = err as { error?: string };
      setError(apiErr?.error || 'Kayıt hatası');
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Sprint silinecek, emin misiniz?')) return;
    try {
      await deleteSprint(id);
      loadSprints();
    } catch (err: unknown) {
      const apiErr = err as { error?: string };
      alert(apiErr?.error || 'Silme hatası');
    }
  };

  const handleActivate = async (id: number) => {
    try {
      await activateSprint(id);
      loadSprints();
    } catch (err: unknown) {
      const apiErr = err as { error?: string };
      alert(apiErr?.error || 'Aktivasyon hatası');
    }
  };

  const handleComplete = async (id: number) => {
    try {
      await completeSprint(id);
      loadSprints();
    } catch (err: unknown) {
      const apiErr = err as { error?: string };
      alert(apiErr?.error || 'Tamamlama hatası');
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  return (
    <div className="sprint-management">
      <div className="sprint-management__header">
        <h1 className="page__title">Sprint Yönetimi</h1>
        <Button onClick={handleNew}>+ Yeni Sprint</Button>
      </div>

      <div className="sprint-list">
        {sprints.map((sprint) => (
          <div key={sprint.id} className="sprint-item card">
            <div className="sprint-item__header">
              <h3 className="sprint-item__name">{sprint.name}</h3>
              <span className={`badge badge--${sprint.status.toLowerCase()}`}>{sprint.status}</span>
            </div>
            {sprint.goal && <p className="sprint-item__goal">{sprint.goal}</p>}
            <div className="sprint-item__meta">
              <span>{sprint.startDate} - {sprint.endDate}</span>
              <span>{sprint.totalTasks} task</span>
              <span>{sprint.totalEffort}s efor</span>
              <span>%{sprint.completionPercentage.toFixed(0)} tamamlandı</span>
            </div>
            <div className="sprint-item__actions">
              <Button size="sm" variant="secondary" onClick={() => handleEdit(sprint)}>Düzenle</Button>
              {sprint.status === 'PLANNED' && (
                <Button size="sm" onClick={() => handleActivate(sprint.id)}>Aktifleştir</Button>
              )}
              {sprint.status === 'ACTIVE' && (
                <Button size="sm" variant="secondary" onClick={() => handleComplete(sprint.id)}>Tamamla</Button>
              )}
              {sprint.status !== 'ACTIVE' && (
                <Button size="sm" variant="danger" onClick={() => handleDelete(sprint.id)}>Sil</Button>
              )}
            </div>
          </div>
        ))}
      </div>

      {showModal && (
        <Modal title={editing ? 'Sprint Düzenle' : 'Yeni Sprint'} isOpen={true} onClose={() => setShowModal(false)}>
          {error && <div className="task-detail__error">{error}</div>}
          <Input label="Sprint Adı" name="name" value={form.name} onChange={handleChange} required />
          <Textarea label="Hedef" name="goal" value={form.goal || ''} onChange={handleChange} />
          <div className="task-detail__row">
            <Input label="Başlangıç" name="startDate" type="date" value={form.startDate} onChange={handleChange} required />
            <Input label="Bitiş" name="endDate" type="date" value={form.endDate} onChange={handleChange} required />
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
