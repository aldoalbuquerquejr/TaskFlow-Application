import React, { useState, useEffect } from 'react';
import api from '../services/api';
import TaskModal from './TaskModal';
import './TasksPage.css';

const TasksPage = () => {
  const [tasks, setTasks] = useState([]);
  const [projects, setProjects] = useState([]);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedTask, setSelectedTask] = useState(null);
  const [selectedProjectId, setSelectedProjectId] = useState('');

  useEffect(() => {
    fetchProjects();
  }, []);

  useEffect(() => {
    if (selectedProjectId) {
      fetchTasks(selectedProjectId);
    }
  }, [selectedProjectId]);

  const fetchProjects = async () => {
    try {
      const response = await api.getProjects();
      setProjects(response.data);
      if (response.data.length > 0) {
        setSelectedProjectId(response.data[0].id);
      }
    } catch (error) {
      console.error('Failed to fetch projects', error);
    }
  };

  const fetchTasks = async (projectId) => {
    try {
      const response = await api.getTasks(projectId);
      setTasks(response.data);
    } catch (error) {
      console.error('Failed to fetch tasks', error);
      setTasks([]);
    }
  };

  const handleNewTask = () => {
    setSelectedTask(null);
    setIsModalOpen(true);
  };

  const handleEditTask = (task) => {
    setSelectedTask(task);
    setIsModalOpen(true);
  };

  const handleDeleteTask = async (taskId) => {
    try {
      await api.deleteTask(taskId);
      if (selectedProjectId) {
        fetchTasks(selectedProjectId);
      }
    } catch (error) {
      console.error('Failed to delete task', error);
    }
  };

  const handleSaveTask = async (task) => {
    try {
      if (task.id) {
        await api.updateTask(task.id, task);
      } else {
        await api.createTask(task);
      }
      if (selectedProjectId) {
        fetchTasks(selectedProjectId);
      }
      setIsModalOpen(false);
    } catch (error) {
      console.error('Failed to save task', error);
    }
  };

  return (
    <div className="tasks-page">
      <div className="page-header">
        <h1>Tasks</h1>
        <div className="header-actions">
          <select onChange={(e) => setSelectedProjectId(e.target.value)} value={selectedProjectId}>
            {projects.map(project => (
              <option key={project.id} value={project.id}>{project.name}</option>
            ))}
          </select>
          <button onClick={handleNewTask} className="btn-primary">New Task</button>
        </div>
      </div>
      <div className="tasks-grid">
        {tasks.map((task) => (
          <div key={task.id} className="task-card">
            <h3>{task.title}</h3>
            <p>{task.description}</p>
            <span className="task-status">{task.status}</span>
            <div className="card-actions">
              <button onClick={() => handleEditTask(task)} className="btn-secondary">Edit</button>
              <button onClick={() => handleDeleteTask(task.id)} className="btn-danger">Delete</button>
            </div>
          </div>
        ))}
      </div>
      {isModalOpen && (
        <TaskModal
          task={selectedTask}
          projects={projects}
          onClose={() => setIsModalOpen(false)}
          onSave={handleSaveTask}
        />
      )}
    </div>
  );
};

export default TasksPage;