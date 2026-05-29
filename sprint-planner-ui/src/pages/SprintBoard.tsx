import { useState, useEffect, useCallback } from 'react';
import { Sprint, Task, CapacityInfo, TaskStatus } from '../types';
import { getSprints } from '../services/sprintService';
import { getTasksBySprint } from '../services/taskService';
import { getSprintCapacities } from '../services/userService';
import { Select } from '../components/common/Input';
import { Button } from '../components/common/Button';
import { TaskDetailModal } from './TaskDetailModal';
import './SprintBoard.css';

const STATUS_COLUMNS: { key: TaskStatus; label: string }[] = [
  { key: 'BACKLOG', label: 'Backlog' },
  { key: 'TODO', label: 'To Do' },
  { key: 'IN_PROGRESS', label: 'Devam Ediyor' },
  { key: 'IN_REVIEW', label: 'İncelemede' },
  { key: 'DONE', label: 'Tamamlandı' },
];

export function SprintBoard() {
  const [sprints, setSprints] = useState<Sprint[]>([]);
  const [selectedSprintId, setSelectedSprintId] = useState<string>('');
  const [selectedSprint, setSelectedSprint] = useState<Sprint | null>(null);
  const [tasks, setTasks] = useState<Task[]>([]);
  const [capacities, setCapacities] = useState<CapacityInfo[]>([]);
  const [loading, setLoading] = useState(true);
  const [showTaskModal, setShowTaskModal] = useState(false);
  const [editingTask, setEditingTask] = useState<Task | null>(null);

  useEffect(() => {
    loadSprints();
  }, []);

  const loadSprints = async () => {
    try {
      const data = await getSprints();
      setSprints(data);
      const activeSprint = data.find((s) => s.status === 'ACTIVE');
      if (activeSprint) {
        setSelectedSprintId(String(activeSprint.id));
      } else if (data.length > 0) {
        setSelectedSprintId(String(data[0].id));
      }
    } catch {
      console.error('Sprint listesi yüklenemedi');
    } finally {
      setLoading(false);
    }
  };

  const loadSprintData = useCallback(async (sprintId: number) => {
    try {
      const [taskData, capacityData] = await Promise.all([
        getTasksBySprint(sprintId),
        getSprintCapacities(sprintId),
      ]);
      setTasks(taskData);
      setCapacities(capacityData);
      setSelectedSprint(sprints.find((s) => s.id === sprintId) || null);
    } catch {
      console.error('Sprint verileri yüklenemedi');
    }
  }, [sprints]);

  useEffect(() => {
    if (selectedSprintId) {
      loadSprintData(Number(selectedSprintId));
    }
  }, [selectedSprintId, loadSprintData]);

  const handleTaskClick = (task: Task) => {
    setEditingTask(task);
    setShowTaskModal(true);
  };

  const handleNewTask = () => {
    setEditingTask(null);
    setShowTaskModal(true);
  };

  const handleTaskSaved = () => {
    setShowTaskModal(false);
    if (selectedSprintId) {
      loadSprintData(Number(selectedSprintId));
    }
  };

  const getTasksByStatus = (status: TaskStatus) =>
    tasks.filter((t) => t.status === status);

  if (loading) return <div className="page"><p>Yükleniyor...</p></div>;

  return (
    <div className="sprint-board">
      <div className="sprint-board__header">
        <h1 className="page__title">Sprint Planlama</h1>
        <div className="sprint-board__actions">
          <Select
            label=""
            name="sprint"
            value={selectedSprintId}
            onChange={(e) => setSelectedSprintId(e.target.value)}
            options={sprints.map((s) => ({ value: String(s.id), label: s.name }))}
            placeholder="Sprint seçin"
          />
          <Button onClick={handleNewTask}>+ Yeni Task</Button>
        </div>
      </div>

      {selectedSprint && (
        <div className="sprint-board__summary">
          <div className="summary-item">
            <span className="summary-item__label">Tarih</span>
            <span className="summary-item__value">
              {selectedSprint.startDate} - {selectedSprint.endDate}
            </span>
          </div>
          <div className="summary-item">
            <span className="summary-item__label">Task</span>
            <span className="summary-item__value">{selectedSprint.totalTasks}</span>
          </div>
          <div className="summary-item">
            <span className="summary-item__label">Efor</span>
            <span className="summary-item__value">{selectedSprint.totalEffort}s</span>
          </div>
          <div className="summary-item">
            <span className="summary-item__label">Tamamlanan</span>
            <span className="summary-item__value">%{selectedSprint.completionPercentage.toFixed(0)}</span>
          </div>
        </div>
      )}

      <div className="sprint-board__content">
        <div className="sprint-board__capacity">
          <h3 className="capacity-panel__title">Kapasite</h3>
          {capacities.map((cap) => (
            <div key={cap.userId} className={`capacity-card ${cap.overloaded ? 'capacity-card--overloaded' : ''}`}>
              <div className="capacity-card__name">{cap.userFullName}</div>
              {cap.roleLoads.map((rl) => (
                <div key={rl.role} className="capacity-card__role">
                  <span className={`badge badge--${rl.role.toLowerCase()}`}>{rl.role}</span>
                  <span className="capacity-card__load">{rl.load}/{cap.capacityHours}s</span>
                </div>
              ))}
              <div className="capacity-card__total">
                <span>TOPLAM</span>
                <span className={cap.overloaded ? 'capacity-card__overloaded' : ''}>
                  {cap.totalLoad}/{cap.capacityHours}s
                  {cap.overloaded && ' ⚠'}
                </span>
              </div>
              <div className="capacity-card__bar">
                <div
                  className={`capacity-card__bar-fill ${cap.overloaded ? 'capacity-card__bar-fill--over' : ''}`}
                  style={{ width: `${Math.min(cap.usagePercentage, 100)}%` }}
                />
              </div>
            </div>
          ))}
        </div>

        <div className="sprint-board__board">
          <div className="task-board">
            {STATUS_COLUMNS.map((col) => (
              <div key={col.key} className="task-board__column">
                <div className="task-board__column-header">
                  <span>{col.label}</span>
                  <span className="task-board__count">{getTasksByStatus(col.key).length}</span>
                </div>
                <div className="task-board__cards">
                  {getTasksByStatus(col.key).map((task) => (
                    <div
                      key={task.id}
                      className="task-card"
                      onClick={() => handleTaskClick(task)}
                    >
                      <div className="task-card__title">{task.title}</div>
                      <div className="task-card__effort">
                        {task.effortDeveloper > 0 && <span className="badge badge--developer">D:{task.effortDeveloper}s</span>}
                        {task.effortAnalyst > 0 && <span className="badge badge--analyst">A:{task.effortAnalyst}s</span>}
                        {task.effortTester > 0 && <span className="badge badge--tester">T:{task.effortTester}s</span>}
                      </div>
                      <div className="task-card__assignees">
                        {task.assignments.map((a) => (
                          <span key={a.id} className="task-card__assignee">
                            {a.userFullName.split(' ')[0]}({a.assignedRole[0]})
                          </span>
                        ))}
                      </div>
                      {task.priority && (
                        <span className={`badge badge--${task.priority.toLowerCase()}`}>
                          {task.priority}
                        </span>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {showTaskModal && (
        <TaskDetailModal
          task={editingTask}
          sprintId={selectedSprintId ? Number(selectedSprintId) : undefined}
          onClose={() => setShowTaskModal(false)}
          onSaved={handleTaskSaved}
        />
      )}
    </div>
  );
}
