import React, { useState, useEffect } from 'react';
import './Modal.css';

const TaskModal = ({ task, projects, onClose, onSave }) => {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [status, setStatus] = useState('TO_DO');
  const [projectId, setProjectId] = useState('');

  useEffect(() => {
    if (task) {
      setTitle(task.title);
      setDescription(task.description);
      setStatus(task.status);
      setProjectId(task.projectId);
    } else {
      setTitle('');
      setDescription('');
      setStatus('TO_DO');
      if (projects.length > 0) {
        setProjectId(projects[0].id);
      }
    }
  }, [task, projects]);

  const handleSubmit = (e) => {
    e.preventDefault();
    onSave({ ...task, title, description, status, projectId });
  };

  return (
    <div className="modal-overlay">
      <div className="modal-content">
        <h2>{task ? 'Edit Task' : 'New Task'}</h2>
        <form onSubmit={handleSubmit}>
          <div className="input-group">
            <input
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="Task Title"
              required
            />
          </div>
          <div className="input-group">
            <textarea
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Task Description"
            ></textarea>
          </div>
          <div className="input-group">
            <select value={status} onChange={(e) => setStatus(e.target.value)}>
              <option value="TO_DO">To Do</option>
              <option value="IN_PROGRESS">In Progress</option>
              <option value="DONE">Done</option>
            </select>
          </div>
          <div className="input-group">
            <select value={projectId} onChange={(e) => setProjectId(e.target.value)} required>
              <option value="" disabled>Select Project</option>
              {projects.map(project => (
                <option key={project.id} value={project.id}>{project.name}</option>
              ))}
            </select>
          </div>
          <div className="modal-actions">
            <button type="submit" className="btn-primary">Save</button>
            <button type="button" onClick={onClose} className="btn-secondary">Cancel</button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default TaskModal;