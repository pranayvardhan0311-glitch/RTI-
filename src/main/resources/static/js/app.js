/**
 * RTI Online - Global Utilities & Accessibility Controls
 */

const App = {
  fontSizeStep: 0,

  initAccessibility() {
    const currentTheme = localStorage.getItem('gov_theme');
    if (currentTheme === 'high-contrast') {
      document.body.classList.add('high-contrast');
    }
  },

  changeFontSize(step) {
    if (step === 0) {
      this.fontSizeStep = 0;
      document.documentElement.style.fontSize = '15px';
    } else {
      this.fontSizeStep = Math.max(-2, Math.min(3, this.fontSizeStep + step));
      document.documentElement.style.fontSize = `${15 + this.fontSizeStep}px`;
    }
  },

  toggleContrast() {
    document.body.classList.toggle('high-contrast');
    const isHigh = document.body.classList.contains('high-contrast');
    localStorage.setItem('gov_theme', isHigh ? 'high-contrast' : 'standard');
  },

  getStatusBadge(status) {
    const map = {
      'SUBMITTED': { cls: 'badge-submitted', text: 'Submitted' },
      'ASSIGNED': { cls: 'badge-assigned', text: 'Assigned to CPIO' },
      'UNDER_REVIEW': { cls: 'badge-under-review', text: 'Under Review' },
      'IN_PROGRESS': { cls: 'badge-in-progress', text: 'In Progress' },
      'REPLY_PREPARED': { cls: 'badge-reply-prepared', text: 'Reply Prepared' },
      'COMPLETED': { cls: 'badge-completed', text: 'Completed' },
      'OVERDUE': { cls: 'badge-overdue', text: '⚠️ Overdue' },
      'ESCALATED': { cls: 'badge-escalated', text: '⚡ Escalated (FAA)' }
    };
    const s = map[status] || { cls: 'badge-submitted', text: status };
    return `<span class="badge ${s.cls}">${s.text}</span>`;
  },

  getPriorityBadge(priority, isLifeOrLiberty) {
    if (isLifeOrLiberty) {
      return `<span class="priority-high" title="Section 7(1) - 48 Hours statutory urgency">🚨 LIFE / LIBERTY</span>`;
    }
    if (priority === 'HIGH') {
      return `<span class="priority-high">🔴 HIGH</span>`;
    }
    if (priority === 'MEDIUM') {
      return `<span class="priority-med">🟠 MEDIUM</span>`;
    }
    return `<span class="priority-low">🔵 LOW</span>`;
  },

  getDeadlineBadge(remainingDays, status) {
    if (status === 'COMPLETED') {
      return `<span style="color:#059669;font-weight:600;">Disposed</span>`;
    }
    if (remainingDays < 0) {
      return `<span style="color:#DC2626;font-weight:800;">${Math.abs(remainingDays)} days Overdue</span>`;
    }
    if (remainingDays <= 5) {
      return `<span style="color:#D97706;font-weight:700;">⚠️ ${remainingDays} days remaining</span>`;
    }
    return `<span style="color:#4B5563;">${remainingDays} days remaining</span>`;
  },

  formatDate(dateStr) {
    if (!dateStr) return '—';
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric'
    });
  },

  formatDateTime(dateStr) {
    if (!dateStr) return '—';
    const d = new Date(dateStr);
    return d.toLocaleString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  },

  showModal(modalId) {
    const el = document.getElementById(modalId);
    if (el) el.classList.add('active');
  },

  hideModal(modalId) {
    const el = document.getElementById(modalId);
    if (el) el.classList.remove('active');
  }
};

document.addEventListener('DOMContentLoaded', () => {
  App.initAccessibility();
  Auth.renderUserBar();
});
