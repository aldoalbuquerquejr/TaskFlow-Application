import React, { useState, useEffect } from 'react';
import api from '../services/api';
import ProjectModal from './ProjectModal';
import './ProjectsPage.css';

const ProjectsPage = () => {
  const [projects, setProjects] = useState([]);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedProject, setSelectedProject] = useState(null);

  useEffect(() => {
    fetchProjects();
  }, []);

  const fetchProjects = async () => {
    try {
      const response = await api.getProjects();
      setProjects(response.data);
    } catch (error) {
      console.error('Failed to fetch projects', error);
    }
  };

  const handleNewProject = () => {
    setSelectedProject(null);
    setIsModalOpen(true);
  };

  const handleEditProject = (project) => {
    setSelectedProject(project);
    setIsModalOpen(true);
  };

  const handleDeleteProject = async (projectId) => {
    try {
      await api.deleteProject(projectId);
      fetchProjects();
    } catch (error) {
      console.error('Failed to delete project', error);
    }
  };

  const handleSaveProject = async (project) => {
    try {
      if (project.id) {
        await api.updateProject(project.id, project);
      } else {
        await api.createProject(project);
      }
      fetchProjects();
      setIsModalOpen(false);
    } catch (error) {
      console.error('Failed to save project', error);
    }
  };

  return (
    <div className="projects-page">
      <div className="page-header">
        <h1>Projects</h1>
        <button onClick={handleNewProject} className="btn-primary">New Project</button>
      </div>
      <div className="projects-grid">
        {projects.map((project) => (
          <div key={project.id} className="project-card">
            <h3>{project.name}</h3>
            <p>{project.description}</p>
            <div className="card-actions">
              <button onClick={() => handleEditProject(project)} className="btn-secondary">Edit</button>
              <button onClick={() => handleDeleteProject(project.id)} className="btn-danger">Delete</button>
            </div>
          </div>
        ))}
      </div>
      {isModalOpen && (
        <ProjectModal
          project={selectedProject}
          onClose={() => setIsModalOpen(false)}
          onSave={handleSaveProject}
        />
      )}
    </div>
  );
};

export default ProjectsPage;