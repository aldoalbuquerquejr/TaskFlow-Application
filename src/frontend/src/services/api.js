import axios from 'axios';

const apiClient = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json'
  }
});

// Interceptor to add the token to every request
apiClient.interceptors.request.use(config => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
}, error => {
  return Promise.reject(error);
});

export default {
  // Auth
  login(credentials) {
    return apiClient.post('/auth/login', credentials);
  },
  register(user) {
    return apiClient.post('/auth/register', user);
  },

  // Projects
  getProjects() {
    return apiClient.get('/projects');
  },
  createProject(project) {
    return apiClient.post('/projects', project);
  },
  updateProject(projectId, projectDetails) {
    return apiClient.put(`/projects/${projectId}`, projectDetails);
  },
  deleteProject(projectId) {
    return apiClient.delete(`/projects/${projectId}`);
  },

  // Tasks
  getTasks(projectId) {
    return apiClient.get(`/projects/${projectId}/tasks`);
  },
  createTask(task) {
    return apiClient.post('/tasks', task);
  },
  updateTask(taskId, taskDetails) {
    return apiClient.put(`/tasks/${taskId}`, taskDetails);
  },
  deleteTask(taskId) {
    return apiClient.delete(`/tasks/${taskId}`);
  }
};