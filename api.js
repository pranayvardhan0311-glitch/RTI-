/**
 * RTI Online - Centralized API Service Layer
 * Interacts dynamically with Spring Boot / Live REST backend.
 */

const API = {
  baseUrl: '',

  async request(endpoint, options = {}) {
    const token = localStorage.getItem('rti_auth_token');
    const headers = {
      'Content-Type': 'application/json',
      ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
      ...(options.headers || {})
    };

    try {
      const response = await fetch(`${this.baseUrl}${endpoint}`, {
        ...options,
        headers
      });

      if (response.status === 204) {
        return null;
      }

      const data = await response.json();
      if (!response.ok) {
        throw new Error(data.message || `Request failed with status ${response.status}`);
      }
      return data;
    } catch (err) {
      console.error(`API Error [${endpoint}]:`, err);
      throw err;
    }
  },

  // Auth
  login(email, password) {
    return this.request('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password })
    });
  },

  register(userData) {
    return this.request('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify(userData)
    });
  },

  resetPassword(email, phone, newPassword) {
    return this.request('/api/auth/reset-password', {
      method: 'POST',
      body: JSON.stringify({ email, phone, newPassword })
    });
  },

  // RTI Requests
  getRequests(params = {}) {
    const qs = new URLSearchParams(params).toString();
    return this.request(`/api/requests${qs ? '?' + qs : ''}`);
  },

  getRequestById(id) {
    return this.request(`/api/requests/${id}`);
  },

  trackRequest(requestId) {
    return this.request(`/api/requests/track/${encodeURIComponent(requestId)}`);
  },

  submitRequest(requestData) {
    return this.request('/api/requests', {
      method: 'POST',
      body: JSON.stringify(requestData)
    });
  },

  assignOfficer(requestId, officerId, actorId) {
    return this.request(`/api/requests/${requestId}/assign`, {
      method: 'PUT',
      body: JSON.stringify({ officerId, actorId })
    });
  },

  updateStatus(requestId, status, remarks, actorId) {
    return this.request(`/api/requests/${requestId}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status, remarks, actorId })
    });
  },

  updatePriority(requestId, priority, remarks, actorId) {
    return this.request(`/api/requests/${requestId}/priority`, {
      method: 'PUT',
      body: JSON.stringify({ priority, remarks, actorId })
    });
  },

  submitReply(requestId, replySummary, documentUrl, actorId) {
    return this.request(`/api/requests/${requestId}/reply`, {
      method: 'POST',
      body: JSON.stringify({ replySummary, documentUrl, actorId })
    });
  },

  // PriorityQueue
  getPriorityQueue() {
    return this.request('/api/priority-queue');
  },

  getPriorityQueueMetrics() {
    return this.request('/api/priority-queue/metrics');
  },

  dequeueHighestPriority() {
    return this.request('/api/priority-queue/dequeue', { method: 'POST' });
  },

  rebuildPriorityQueue() {
    return this.request('/api/priority-queue/rebuild', { method: 'POST' });
  },

  // Dashboard Stats
  getDashboardStats() {
    return this.request('/api/dashboard/stats');
  },

  // Departments
  getDepartments() {
    return this.request('/api/departments');
  },

  createDepartment(dept) {
    return this.request('/api/departments', {
      method: 'POST',
      body: JSON.stringify(dept)
    });
  },

  updateDepartment(id, dept) {
    return this.request(`/api/departments/${id}`, {
      method: 'PUT',
      body: JSON.stringify(dept)
    });
  },

  deleteDepartment(id) {
    return this.request(`/api/departments/${id}`, { method: 'DELETE' });
  },

  // Gemini AI Recommendation
  classifyWithAI(subject, description) {
    return this.request('/api/ai/classify', {
      method: 'POST',
      body: JSON.stringify({ subject, description })
    });
  },

  // Escalations
  getEscalations() {
    return this.request('/api/escalations');
  },

  fileAppeal(requestId, applicantId, applicantName, reason) {
    return this.request('/api/escalations/appeal', {
      method: 'POST',
      body: JSON.stringify({ requestId, applicantId, applicantName, reason })
    });
  },

  resolveEscalation(id, resolutionRemarks, officerId) {
    return this.request(`/api/escalations/${id}/resolve`, {
      method: 'PUT',
      body: JSON.stringify({ resolutionRemarks, officerId })
    });
  },

  // Notifications
  getNotifications(userId) {
    return this.request(`/api/notifications/user/${userId}`);
  },

  markNotificationRead(id) {
    return this.request(`/api/notifications/${id}/read`, { method: 'PUT' });
  },

  // Documents
  getDocuments(requestId) {
    return this.request(`/api/documents/request/${requestId}`);
  },

  uploadDocument(docData) {
    return this.request('/api/documents', {
      method: 'POST',
      body: JSON.stringify(docData)
    });
  },

  uploadFile(file) {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = async () => {
        try {
          const res = await this.request('/api/upload', {
            method: 'POST',
            body: JSON.stringify({
              fileName: file.name,
              fileType: file.type,
              fileData: reader.result
            })
          });
          resolve(res);
        } catch (err) {
          reject(err);
        }
      };
      reader.onerror = () => reject(new Error('Failed to read file from device'));
      reader.readAsDataURL(file);
    });
  },

  // Users Management (Admin)
  getUsers(role) {
    const qs = role ? `?role=${role}` : '';
    return this.request(`/api/users${qs}`);
  },

  deleteUser(id) {
    return this.request(`/api/users/${id}`, { method: 'DELETE' });
  }
};
