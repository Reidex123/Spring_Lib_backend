import { api } from './api.js';
import { closeModal, esc, openModal, statusBadge, toast } from './components.js';
import { clearAuth, hasRole, isAuthenticated, parseRoute, setAuth, state } from './state.js';
import {
  renderAccessDenied,
  renderAdminBooks,
  renderAdminUsers,
  renderBookDetail,
  renderCatalogue,
  renderFines,
  renderFooter,
  renderHeader,
  renderHelp,
  renderHome,
  renderLoans,
  renderLogin,
  renderReservations,
  renderSecurity,
  renderStaff
} from './views.js';

const headerEl = document.getElementById('site-header');
const mainEl = document.getElementById('main-content');
const footerEl = document.getElementById('site-footer');

async function renderApp() {
  const route = parseRoute();
  headerEl.innerHTML = renderHeader(route);
  footerEl.innerHTML = renderFooter();
  mainEl.innerHTML = `<div class="container page-section"><p class="mono loading-note">Loading…</p></div>`;

  try {
    let html = '';
    switch (route.name) {
      case 'home': html = await renderHome(); break;
      case 'catalogue': html = await renderCatalogue(); break;
      case 'book-detail': html = await renderBookDetail(route.id); break;
      case 'login': html = renderLogin(); break;
      case 'loans': html = isAuthenticated() ? await renderLoans() : renderAccessDenied('signed-in'); break;
      case 'reservations': html = isAuthenticated() ? await renderReservations() : renderAccessDenied('signed-in'); break;
      case 'fines': html = isAuthenticated() ? await renderFines() : renderAccessDenied('signed-in'); break;
      case 'staff': html = hasRole('STAFF', 'ADMIN') ? await renderStaff() : renderAccessDenied('STAFF or ADMIN'); break;
      case 'admin-books': html = hasRole('STAFF', 'ADMIN') ? await renderAdminBooks() : renderAccessDenied('STAFF or ADMIN'); break;
      case 'admin-users': html = hasRole('ADMIN') ? await renderAdminUsers() : renderAccessDenied('ADMIN'); break;
      case 'security': html = await renderSecurity(); break;
      case 'help': html = renderHelp(); break;
      default: html = await renderHome();
    }
    mainEl.innerHTML = html;
  } catch (err) {
    mainEl.innerHTML = `
      <div class="container page-section">
        <div class="callout callout-err">
          <div>
            <strong>Unable to load this view</strong>
            <p class="callout-copy">${esc(err.message || 'An unexpected error occurred.')}</p>
          </div>
          <button type="button" class="btn btn-secondary btn-sm" data-action="reload-view">Retry</button>
        </div>
      </div>
    `;
  }
}

function redirectAfterLogin(role) {
  if (role === 'ADMIN') window.location.hash = '#/admin/users';
  else if (role === 'STAFF') window.location.hash = '#/staff';
  else window.location.hash = '#/loans';
}

function openBookFormModal(existing = null) {
  const b = existing || {
    title: '', subtitle: '', author: '', isbn: '', category: 'Computer Science',
    edition: '', publisher: '', publicationYear: 2026, callNumber: '',
    coverAccent: '#1E4D3B', pickupLocation: 'Main Library', loanPeriodDays: 14,
    description: '', pullQuote: ''
  };
  openModal({
    title: existing ? `Edit book: ${existing.title}` : 'Add new book',
    wide: true,
    bodyHtml: `
      <form data-form="save-book" data-book-id="${existing ? existing.id : ''}">
        <div class="form-grid-2">
          <div class="field"><label for="bk-title">Title *</label><input id="bk-title" name="title" class="input" required value="${esc(b.title)}"></div>
          <div class="field"><label for="bk-author">Author *</label><input id="bk-author" name="author" class="input" required value="${esc(b.author)}"></div>
          <div class="field"><label for="bk-isbn">ISBN *</label><input id="bk-isbn" name="isbn" class="input mono" required value="${esc(b.isbn)}"></div>
          <div class="field"><label for="bk-cat">Category *</label><input id="bk-cat" name="category" class="input" required value="${esc(b.category)}"></div>
          <div class="field"><label for="bk-ed">Edition</label><input id="bk-ed" name="edition" class="input" value="${esc(b.edition || '')}"></div>
          <div class="field"><label for="bk-pub">Publisher</label><input id="bk-pub" name="publisher" class="input" value="${esc(b.publisher || '')}"></div>
          <div class="field"><label for="bk-year">Publication year</label><input id="bk-year" name="publicationYear" type="number" class="input" value="${esc(b.publicationYear || '')}"></div>
          <div class="field"><label for="bk-call">Call number</label><input id="bk-call" name="callNumber" class="input mono" value="${esc(b.callNumber || '')}"></div>
          <div class="field"><label for="bk-accent">Cover cloth color</label><input id="bk-accent" name="coverAccent" class="input mono" value="${esc(b.coverAccent || '#1E4D3B')}"></div>
          <div class="field"><label for="bk-days">Loan period (days)</label><input id="bk-days" name="loanPeriodDays" type="number" min="1" max="90" class="input" value="${esc(b.loanPeriodDays || 14)}"></div>
        </div>
        <div class="field"><label for="bk-desc">Description</label><textarea id="bk-desc" name="description" class="textarea">${esc(b.description || '')}</textarea></div>
        <div class="field"><label for="bk-quote">Pull quote</label><input id="bk-quote" name="pullQuote" class="input" value="${esc(b.pullQuote || '')}"></div>
        <div class="modal-footer">
          <button type="button" class="btn btn-secondary" data-modal-close="button">Cancel</button>
          <button type="submit" class="btn btn-primary">${existing ? 'Save changes' : 'Add book'}</button>
        </div>
      </form>
    `
  });
}

async function openCopiesModal(bookId, bookTitle) {
  const res = await api.listCopies(bookId);
  const copies = res.data || [];
  const isAdmin = hasRole('ADMIN');
  const rows = copies.map(c => `
    <tr>
      <td class="mono cell-primary">${esc(c.barcode)}</td>
      <td>${statusBadge(c.status)}</td>
      <td>${statusBadge(c.condition)}</td>
      <td>${esc(c.shelfLocation || 'Main Library')}</td>
      <td>
        <div class="actions-cell">
          <select class="select select-compact" data-copy-status="${c.id}">
            ${['ON_SHELF', 'RESERVED', 'ON_LOAN', 'MAINTENANCE', 'LOST'].map(st => `<option value="${st}" ${c.status === st ? 'selected' : ''}>${st}</option>`).join('')}
          </select>
          <select class="select select-compact" data-copy-condition="${c.id}">
            ${['EXCELLENT', 'GOOD', 'FAIR', 'DAMAGED'].map(cn => `<option value="${cn}" ${c.condition === cn ? 'selected' : ''}>${cn}</option>`).join('')}
          </select>
          <button type="button" class="btn btn-primary btn-sm" data-action="save-copy" data-copy-id="${c.id}" data-book-id="${bookId}" data-book-title="${esc(bookTitle)}">Save</button>
          ${isAdmin ? `<button type="button" class="btn btn-danger btn-sm" data-action="delete-copy" data-copy-id="${c.id}" data-book-id="${bookId}" data-book-title="${esc(bookTitle)}">Del</button>` : ''}
        </div>
      </td>
    </tr>
  `).join('');

  openModal({
    title: `Copies for ${bookTitle}`,
    wide: true,
    bodyHtml: `
      <div class="table-wrap mb-2xl">
        <table class="data-table">
          <thead><tr><th>Barcode</th><th>Status</th><th>Condition</th><th>Location</th><th>Manage</th></tr></thead>
          <tbody>${rows || '<tr><td colspan="5">No copies registered.</td></tr>'}</tbody>
        </table>
      </div>
      <h4 class="heading-sans">Add copy</h4>
      <form data-form="add-copy" data-book-id="${bookId}" data-book-title="${esc(bookTitle)}">
        <div class="form-grid-2">
          <div class="field"><label for="cp-code">Barcode *</label><input id="cp-code" name="barcode" class="input mono" required placeholder="LIB-XX-005"></div>
          <div class="field"><label for="cp-cond">Condition</label><select id="cp-cond" name="condition" class="select"><option value="EXCELLENT">Excellent</option><option value="GOOD" selected>Good</option><option value="FAIR">Fair</option><option value="DAMAGED">Damaged</option></select></div>
        </div>
        <div class="field"><label for="cp-loc">Shelf location</label><input id="cp-loc" name="shelfLocation" class="input" value="Main Library · Stacks A"></div>
        <div class="modal-footer">
          <button type="button" class="btn btn-secondary" data-modal-close="button">Done</button>
          <button type="submit" class="btn btn-primary">+ Add copy</button>
        </div>
      </form>
    `
  });
}

function openAddUserModal() {
  openModal({
    title: 'Add library account',
    bodyHtml: `
      <form data-form="create-user">
        <div class="field"><label for="u-name">Full name *</label><input id="u-name" name="fullName" class="input" required></div>
        <div class="field"><label for="u-email">University email *</label><input id="u-email" name="email" type="email" class="input" required></div>
        <div class="field"><label for="u-pass">Temporary password *</label><input id="u-pass" name="password" type="password" minlength="8" class="input" required placeholder="Min 8 characters"></div>
        <div class="field"><label for="u-role">Role</label><select id="u-role" name="role" class="select"><option value="STUDENT" selected>Student</option><option value="STAFF">Staff</option><option value="ADMIN">Admin</option></select></div>
        <div class="modal-footer">
          <button type="button" class="btn btn-secondary" data-modal-close="button">Cancel</button>
          <button type="submit" class="btn btn-primary">Create account</button>
        </div>
      </form>
    `
  });
}

// Delegated Click Handler (strict CSP compliant — zero inline onclick!)
document.addEventListener('click', async (event) => {
  const closeTrigger = event.target.closest('[data-modal-close]');
  if (closeTrigger) {
    if (closeTrigger.dataset.modalClose === 'backdrop' && event.target !== closeTrigger) return;
    closeModal();
    return;
  }

  const btn = event.target.closest('[data-action]');
  if (!btn) return;
  const action = btn.dataset.action;

  try {
    if (action === 'toggle-mobile-nav') {
      state.mobileNavOpen = !state.mobileNavOpen;
      document.getElementById('mobile-drawer')?.classList.toggle('open', state.mobileNavOpen);
      btn.setAttribute('aria-expanded', String(state.mobileNavOpen));
    } else if (action === 'logout') {
      try { await api.logout(); } catch { /* clear locally even if token expired */ }
      clearAuth();
      toast('Signed out.');
      window.location.hash = '#/';
      await renderApp();
    } else if (action === 'reload-view') {
      await renderApp();
    } else if (action === 'auth-tab') {
      const targetTab = btn.dataset.tab;
      document.querySelectorAll('[data-action="auth-tab"]').forEach(t => {
        const isActive = t.dataset.tab === targetTab;
        t.classList.toggle('active', isActive);
        t.setAttribute('aria-selected', String(isActive));
      });
      ['login', 'register', 'forgot'].forEach(id => {
        const panel = document.getElementById(`auth-panel-${id}`);
        if (panel) panel.hidden = (id !== targetTab);
      });
    } else if (action === 'fill-demo') {
      const emailInput = document.getElementById('login-email');
      const passInput = document.getElementById('login-password');
      if (emailInput && passInput) {
        emailInput.value = btn.dataset.email;
        passInput.value = btn.dataset.pass;
        toast(`Filled demo credentials for ${btn.dataset.email}.`);
      }
    } else if (action === 'filter-category') {
      state.catalogueCategory = btn.dataset.category;
      await renderApp();
    } else if (action === 'reset-catalogue') {
      state.catalogueQuery = '';
      state.catalogueCategory = 'All';
      await renderApp();
    } else if (action === 'request-loan') {
      if (!isAuthenticated()) {
        toast('Please log in to request a loan.', 'err');
        window.location.hash = '#/login';
        return;
      }
      await api.requestLoan(Number(btn.dataset.bookId));
      toast('Loan requested! Pick up at Main Library before the deadline.');
      await renderApp();
    } else if (action === 'reserve-book') {
      if (!isAuthenticated()) {
        toast('Please log in to place a reservation.', 'err');
        window.location.hash = '#/login';
        return;
      }
      const res = await api.createReservation(Number(btn.dataset.bookId));
      toast(res.message || 'Reservation placed.');
      await renderApp();
    } else if (action === 'renew-loan') {
      await api.renewLoan(Number(btn.dataset.loanId));
      toast('Loan renewed for 14 more days.');
      await renderApp();
    } else if (action === 'cancel-loan') {
      await api.cancelLoan(Number(btn.dataset.loanId));
      toast('Loan request cancelled.');
      await renderApp();
    } else if (action === 'cancel-reservation') {
      await api.cancelReservation(Number(btn.dataset.reservationId));
      toast('Reservation cancelled and queue updated.');
      await renderApp();
    } else if (action === 'pay-fine') {
      const res = await api.payFine(Number(btn.dataset.fineId));
      toast(res.message || 'Fine paid.');
      await renderApp();
    } else if (action === 'pay-all-fines') {
      const res = await api.payAllFines();
      toast(res.message || 'All unpaid fines settled.');
      await renderApp();
    } else if (action === 'staff-tab') {
      state.staffTab = btn.dataset.tab;
      await renderApp();
    } else if (action === 'confirm-pickup') {
      await api.confirmPickup(Number(btn.dataset.loanId));
      toast('Pickup confirmed — loan is now active.');
      await renderApp();
    } else if (action === 'process-return') {
      await api.processReturn(Number(btn.dataset.loanId));
      toast('Return processed and copy availability updated.');
      await renderApp();
    } else if (action === 'send-reminder') {
      const res = await api.sendReminder(Number(btn.dataset.loanId));
      toast(res.message || 'Reminder sent.');
    } else if (action === 'open-add-book') {
      openBookFormModal(null);
    } else if (action === 'edit-book') {
      const res = await api.getBook(Number(btn.dataset.bookId));
      openBookFormModal(res.data);
    } else if (action === 'delete-book') {
      if (!window.confirm(`Delete "${btn.dataset.bookTitle}" from the catalogue?`)) return;
      await api.deleteBook(Number(btn.dataset.bookId));
      toast('Book removed.');
      await renderApp();
    } else if (action === 'manage-copies') {
      await openCopiesModal(Number(btn.dataset.bookId), btn.dataset.bookTitle);
    } else if (action === 'save-copy') {
      const copyId = Number(btn.dataset.copyId);
      const statusVal = document.querySelector(`[data-copy-status="${copyId}"]`)?.value;
      const condVal = document.querySelector(`[data-copy-condition="${copyId}"]`)?.value;
      await api.updateCopy(copyId, { status: statusVal, condition: condVal });
      toast('Copy updated.');
      await openCopiesModal(Number(btn.dataset.bookId), btn.dataset.bookTitle);
      await renderApp();
    } else if (action === 'delete-copy') {
      await api.deleteCopy(Number(btn.dataset.copyId));
      toast('Copy deleted.');
      await openCopiesModal(Number(btn.dataset.bookId), btn.dataset.bookTitle);
      await renderApp();
    } else if (action === 'filter-users') {
      state.adminUserRole = btn.dataset.role;
      await renderApp();
    } else if (action === 'open-add-user') {
      openAddUserModal();
    } else if (action === 'toggle-user-status') {
      await api.updateUserStatus(Number(btn.dataset.userId), btn.dataset.nextStatus);
      toast(`Account status updated to ${btn.dataset.nextStatus}.`);
      await renderApp();
    }
  } catch (err) {
    toast(err.message || 'Action failed.', 'err');
  }
});

// Delegated Change Handler
document.addEventListener('change', async (event) => {
  const target = event.target;
  if (target.matches('[data-action="sort-catalogue"]')) {
    state.catalogueSort = target.value;
    await renderApp();
  }
});

// Delegated Form Submit Handler
document.addEventListener('submit', async (event) => {
  const form = event.target.closest('form[data-form]');
  if (!form) return;
  event.preventDefault();
  const type = form.dataset.form;
  const fd = new FormData(form);

  try {
    if (type === 'quick-search') {
      state.catalogueQuery = String(fd.get('q') || '').trim();
      state.catalogueCategory = 'All';
      window.location.hash = '#/catalogue';
    } else if (type === 'catalogue-search') {
      state.catalogueQuery = String(fd.get('q') || '').trim();
      await renderApp();
    } else if (type === 'login') {
      const errEl = document.getElementById('login-error');
      if (errEl) errEl.textContent = '';
      const res = await api.login(String(fd.get('email') || ''), String(fd.get('password') || ''));
      setAuth(res.data.accessToken, res.data.user);
      toast(`Welcome back, ${res.data.user.fullName}.`);
      redirectAfterLogin(res.data.user.role);
    } else if (type === 'register') {
      const errEl = document.getElementById('register-error');
      if (errEl) errEl.textContent = '';
      const res = await api.register(
        String(fd.get('fullName') || ''),
        String(fd.get('email') || ''),
        String(fd.get('password') || '')
      );
      setAuth(res.data.accessToken, res.data.user);
      toast('Student account created.');
      window.location.hash = '#/loans';
    } else if (type === 'forgot-password') {
      const res = await api.forgotPassword(String(fd.get('email') || ''));
      const fb = document.getElementById('forgot-feedback');
      if (fb) fb.textContent = res.message;
      toast('Password reset request accepted.');
    } else if (type === 'save-book') {
      const id = form.dataset.bookId;
      const payload = {
        title: String(fd.get('title') || ''),
        author: String(fd.get('author') || ''),
        isbn: String(fd.get('isbn') || ''),
        category: String(fd.get('category') || ''),
        edition: String(fd.get('edition') || ''),
        publisher: String(fd.get('publisher') || ''),
        publicationYear: fd.get('publicationYear') ? Number(fd.get('publicationYear')) : null,
        callNumber: String(fd.get('callNumber') || ''),
        coverAccent: String(fd.get('coverAccent') || '#1E4D3B'),
        loanPeriodDays: fd.get('loanPeriodDays') ? Number(fd.get('loanPeriodDays')) : 14,
        pickupLocation: 'Main Library',
        description: String(fd.get('description') || ''),
        pullQuote: String(fd.get('pullQuote') || '')
      };
      if (id) {
        await api.updateBook(Number(id), payload);
        toast('Book updated.');
      } else {
        await api.createBook(payload);
        toast('Book added to catalogue.');
      }
      closeModal();
      await renderApp();
    } else if (type === 'add-copy') {
      const bookId = Number(form.dataset.bookId);
      const bookTitle = form.dataset.bookTitle;
      await api.addCopy(bookId, {
        barcode: String(fd.get('barcode') || ''),
        condition: String(fd.get('condition') || 'GOOD'),
        shelfLocation: String(fd.get('shelfLocation') || 'Main Library · Stacks A')
      });
      toast('Copy added.');
      await openCopiesModal(bookId, bookTitle);
      await renderApp();
    } else if (type === 'create-user') {
      await api.createUser({
        fullName: String(fd.get('fullName') || ''),
        email: String(fd.get('email') || ''),
        password: String(fd.get('password') || ''),
        role: String(fd.get('role') || 'STUDENT')
      });
      toast('Account created.');
      closeModal();
      await renderApp();
    }
  } catch (err) {
    if (type === 'login') {
      const errEl = document.getElementById('login-error');
      if (errEl) errEl.textContent = err.message;
    } else if (type === 'register') {
      const errEl = document.getElementById('register-error');
      if (errEl) errEl.textContent = err.message;
    }
    toast(err.message || 'Please check the form fields.', 'err');
  }
});

// Close modal on Escape
document.addEventListener('keydown', (event) => {
  if (event.key === 'Escape') closeModal();
});

// Session expiration hook
window.addEventListener('auth:expired', () => {
  toast('Your session has expired. Please sign in again.', 'err');
  if (!['#/login', '#/', '#/catalogue'].includes(window.location.hash)) {
    window.location.hash = '#/login';
  }
});

window.addEventListener('hashchange', () => {
  state.mobileNavOpen = false;
  window.scrollTo({ top: 0, behavior: 'auto' });
  renderApp();
});

// Bootstrap
renderApp();
