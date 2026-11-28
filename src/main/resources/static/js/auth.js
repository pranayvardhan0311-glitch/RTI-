/**
 * Authentication and User Role Management
 */

const Auth = {
  getUser() {
    try {
      const u = localStorage.getItem('rti_user');
      return u ? JSON.parse(u) : null;
    } catch {
      return null;
    }
  },

  getToken() {
    return localStorage.getItem('rti_auth_token');
  },

  setUser(user, token) {
    localStorage.setItem('rti_user', JSON.stringify(user));
    if (token) localStorage.setItem('rti_auth_token', token);
  },

  logout() {
    localStorage.removeItem('rti_user');
    localStorage.removeItem('rti_auth_token');
    window.location.href = 'login.html';
  },

  requireAuth(allowedRoles = []) {
    const user = this.getUser();
    if (!user) {
      window.location.href = 'login.html';
      return null;
    }
    if (allowedRoles.length > 0 && !allowedRoles.includes(user.role)) {
      alert(`Access Restricted: This area requires ${allowedRoles.join(' or ')} clearance.`);
      if (user.role === 'APPLICANT') window.location.href = 'applicant-dashboard.html';
      else if (user.role === 'OFFICER') window.location.href = 'officer-dashboard.html';
      else if (user.role === 'ADMIN') window.location.href = 'admin-dashboard.html';
      else window.location.href = 'index.html';
      return null;
    }
    return user;
  },

  renderUserBar() {
    const container = document.getElementById('user-nav-container');
    if (!container) return;

    const user = this.getUser();
    if (user) {
      let dashLink = 'applicant-dashboard.html';
      if (user.role === 'OFFICER') dashLink = 'officer-dashboard.html';
      if (user.role === 'ADMIN') dashLink = 'admin-dashboard.html';

      container.innerHTML = `
        <div class="user-profile-badge">
          <span class="user-role-tag">${user.role}</span>
          <a href="${dashLink}" style="color:#FFF;text-decoration:none;font-weight:600;">${user.fullName}</a>
          <a href="notifications.html" style="color:#FFF;text-decoration:none;position:relative;margin:0 8px;">
            🔔 <span id="global-notif-count" style="display:none;background:#DC2626;color:#FFF;font-size:10px;padding:1px 5px;border-radius:10px;">0</span>
          </a>
          <button onclick="Auth.logout()" class="gov-font-btn" style="background:#DC2626;border-color:#DC2626;">Logout</button>
        </div>
      `;

      // Fetch unread notifications count
      API.getNotifications(user.id).then(notifs => {
        const unread = notifs.filter(n => !n.isRead).length;
        const countEl = document.getElementById('global-notif-count');
        if (countEl && unread > 0) {
          countEl.textContent = unread;
          countEl.style.display = 'inline-block';
        }
      }).catch(() => {});
    } else {
      container.innerHTML = `
        <a href="login.html" class="btn-nav-login">Citizen / Official Login</a>
      `;
    }
  }
};

// Auth.renderUserBar is now called from app.js DOMContentLoaded
