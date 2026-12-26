import { api } from './api.js';
import { bookCoverSvg, brandLogoSvg, esc, formatDate, formatMoney, statusBadge } from './components.js';
import { hasRole, isAuthenticated, state } from './state.js';

export function renderHeader(currentRoute) {
  const isAuth = isAuthenticated();
  const links = [
    { href: '#/', label: 'Home', match: 'home' },
    { href: '#/catalogue', label: 'Catalogue', match: 'catalogue' }
  ];

  if (isAuth && hasRole('STUDENT', 'STAFF', 'ADMIN')) {
    links.push(
      { href: '#/loans', label: 'My loans', match: 'loans' },
      { href: '#/reservations', label: 'Reservations', match: 'reservations' },
      { href: '#/fines', label: 'Fines', match: 'fines' }
    );
  }
  if (hasRole('STAFF', 'ADMIN')) {
    links.push({ href: '#/staff', label: 'Staff desk', match: 'staff' });
    links.push({ href: '#/admin/books', label: 'Books', match: 'admin-books' });
  }
  if (hasRole('ADMIN')) {
    links.push({ href: '#/admin/users', label: 'Access', match: 'admin-users' });
  }
  links.push(
    { href: '#/security', label: 'Security', match: 'security' },
    { href: '#/help', label: 'Help', match: 'help' }
  );

  const navItems = links.map(l =>
    `<li><a class="nav-link ${currentRoute.name === l.match ? 'active' : ''}" href="${l.href}">${esc(l.label)}</a></li>`
  ).join('');

  const dotClass = state.user?.role === 'ADMIN' ? 'admin' : state.user?.role === 'STAFF' ? 'staff' : '';
  const authControls = isAuth
    ? `
      <span class="user-chip" title="${esc(state.user.email)}">
        <span class="role-dot ${dotClass}" aria-hidden="true"></span>
        ${esc(state.user.fullName.split(' ')[0])} · ${esc(state.user.role)}
      </span>
      <button type="button" class="btn btn-secondary btn-sm" data-action="logout">Log out</button>
    `
    : `<a class="btn btn-primary btn-sm" href="#/login">Log in</a>`;

  return `
    <div class="container header-inner">
      <a class="brand" href="#/">
        ${brandLogoSvg()}
        <span>Library System</span>
      </a>
      <nav class="desktop-nav" aria-label="Primary navigation">
        <ul class="nav-links">${navItems}</ul>
      </nav>
      <div class="nav-actions">
        ${authControls}
        <button type="button" class="mobile-menu-btn" data-action="toggle-mobile-nav" aria-expanded="${state.mobileNavOpen}" aria-controls="mobile-drawer">
          Menu
        </button>
      </div>
    </div>
    <div class="mobile-drawer ${state.mobileNavOpen ? 'open' : ''}" id="mobile-drawer">
      <ul class="nav-links">${navItems}</ul>
    </div>
  `;
}

export function renderFooter() {
  return `
    <div class="container">
      <div class="footer-grid">
        <div>
          <h4>University Library System</h4>
          <p>Supporting study, learning, and research with fast catalogue discovery, transparent circulation, and hardened HTTPS &amp; JWT security.</p>
        </div>
        <div>
          <h4>Explore</h4>
          <ul class="footer-links">
            <li><a href="#/catalogue">Search the catalogue</a></li>
            <li><a href="#/catalogue">New arrivals</a></li>
            <li><a href="#/security">TLS &amp; security posture</a></li>
            <li><a href="#/help">Help &amp; FAQs</a></li>
          </ul>
        </div>
        <div>
          <h4>My account</h4>
          <ul class="footer-links">
            <li><a href="#/loans">My loans</a></li>
            <li><a href="#/reservations">Reservations</a></li>
            <li><a href="#/fines">Fines &amp; payments</a></li>
            <li><a href="#/login">Sign in / Register</a></li>
          </ul>
        </div>
        <div>
          <h4>Main Campus</h4>
          <ul class="footer-links">
            <li>University Library, Main Campus</li>
            <li><a href="mailto:library@university.edu">library@university.edu</a></li>
            <li>+1 555 123 4567</li>
            <li>Accessibility: WCAG AA compliant</li>
          </ul>
        </div>
      </div>
      <div class="footer-bottom">
        <span>University Library System · Spring Boot 3.5 &amp; Maven</span>
        <span class="mono">OpenAPI 3.0 · /api-docs/openapi.yaml</span>
      </div>
    </div>
  `;
}

export async function renderHome() {
  let featured = null;
  let totalTitles = 0;
  try {
    const res = await api.listBooks();
    const books = res.data || [];
    totalTitles = books.length;
    featured = books.find(b => b.title === 'Clean Code') || books[0] || null;
  } catch {
    featured = null;
  }

  const featuredCard = featured
    ? `
      <div class="featured-plate">
        <div class="featured-plate-head">
          <span class="eyebrow m-0">Available now</span>
          ${statusBadge(featured.availableCopies > 0 ? 'AVAILABLE' : 'WAITING')}
        </div>
        <div class="featured-cover-wrap">
          ${bookCoverSvg(featured)}
        </div>
        <h3>${esc(featured.title)}</h3>
        <p class="text-sm mb-xs">${esc(featured.author)}</p>
        <div class="featured-plate-foot">
          <span class="mono text-xs-mono text-subtle">
            ${esc(featured.availableCopies)} ${featured.availableCopies === 1 ? 'copy' : 'copies'} on shelf
          </span>
          <a class="btn btn-secondary btn-sm" href="#/books/${featured.id}">View details</a>
        </div>
      </div>
    `
    : `<div class="featured-plate"><p>Catalogue loading. Visit Catalogue to browse titles.</p></div>`;

  return `
    <section class="hero view-enter">
      <div class="container hero-grid">
        <div>
          <span class="eyebrow">University Library · Circulation &amp; Archive</span>
          <h1>Find, reserve and borrow books in one place</h1>
          <p class="hero-lead">
            Students can check real-time shelf availability, reserve titles, request loans, renew active items, and settle fines online—anytime, anywhere.
          </p>
          <form class="hero-search" data-form="quick-search">
            <label for="hero-q" class="sr-only">Search by title, author or ISBN</label>
            <input id="hero-q" name="q" type="search" class="input" placeholder="Search by title, author or ISBN (e.g. Clean Code)...">
            <button type="submit" class="btn btn-primary">Search catalogue</button>
          </form>
          <div class="hero-meta-row">
            <span><strong>${esc(totalTitles || 8)}</strong> curated computer science titles</span>
            <span>·</span>
            <a href="#/catalogue">Browse all categories</a>
            <span>·</span>
            <a href="#/security">Inspect security status</a>
          </div>
        </div>
        <div class="hero-showcase">
          ${featuredCard}
        </div>
      </div>
    </section>

    <section class="steps-section">
      <div class="container">
        <div class="section-heading">
          <div>
            <span class="eyebrow">Circulation flow</span>
            <h2>How borrowing works</h2>
          </div>
          <a class="btn btn-secondary" href="#/login">Sign in to get started</a>
        </div>
        <div class="steps-grid">
          <article class="step-card">
            <div class="step-num">01 / AUTHENTICATE</div>
            <h3>Sign in with your university account</h3>
            <p>Access your loans, reservation queue positions, and fine balance protected by stateless JWT tokens and BCrypt password hashing.</p>
          </article>
          <article class="step-card">
            <div class="step-num">02 / REQUEST OR RESERVE</div>
            <h3>Search and request the items you need</h3>
            <p>Request available copies directly from the shelf or place a reservation to hold your place in the pickup queue when titles are out.</p>
          </article>
          <article class="step-card">
            <div class="step-num">03 / COLLECT &amp; RETURN</div>
            <h3>Pick up, renew, and return on time</h3>
            <p>Collect confirmed requests at the Main Library desk within 4 days. Renew active loans online when no waiting list exists.</p>
          </article>
        </div>
      </div>
    </section>

    <section class="staff-band">
      <div class="container staff-band-inner">
        <div>
          <span class="eyebrow eyebrow-gold">For library staff &amp; administrators</span>
          <h2>Confirm pickups, process returns, and manage the catalogue</h2>
          <p>Review daily operations, overdue balances, physical copy barcodes, user access states, and immutable audit logs from one secure desk.</p>
        </div>
        <div class="actions-cell">
          <a class="btn btn-brass btn-lg" href="#/staff">Open staff desk</a>
          <a class="btn btn-secondary btn-lg" href="#/login">Staff log in</a>
        </div>
      </div>
    </section>
  `;
}

export async function renderCatalogue() {
  const [booksRes, catsRes] = await Promise.all([
    api.listBooks(state.catalogueQuery, state.catalogueCategory),
    api.categories()
  ]);

  let books = [...(booksRes.data || [])];
  if (state.catalogueSort === 'available') {
    books.sort((a, b) => b.availableCopies - a.availableCopies || a.title.localeCompare(b.title));
  } else {
    books.sort((a, b) => a.title.localeCompare(b.title));
  }
  const categories = ['All', ...(catsRes.data || [])];

  const pills = categories.map(cat => `
    <button type="button" class="pill-btn ${state.catalogueCategory === cat ? 'active' : ''}" data-action="filter-category" data-category="${esc(cat)}">
      ${esc(cat === 'All' ? 'All categories' : cat)}
    </button>
  `).join('');

  const cards = books.length
    ? `<div class="books-grid">
        ${books.map(book => {
          const isAvail = book.availableCopies > 0;
          const actionBtn = isAvail
            ? `<button type="button" class="btn btn-primary btn-sm" data-action="request-loan" data-book-id="${book.id}">Request loan</button>`
            : `<button type="button" class="btn btn-secondary btn-sm" data-action="reserve-book" data-book-id="${book.id}">Reserve</button>`;
          return `
            <article class="book-card">
              <div class="book-card-media">
                <a href="#/books/${book.id}" aria-label="View details for ${esc(book.title)}">
                  ${bookCoverSvg(book, 'book-cover-thumb')}
                </a>
              </div>
              <div class="book-card-body">
                <div class="book-card-cat">${esc(book.category)}</div>
                <a href="#/books/${book.id}" class="book-card-title">${esc(book.title)}</a>
                <div class="book-card-author">${esc(book.author)}</div>
                <div class="book-card-foot">
                  <div class="flex-between-gap">
                    ${isAvail
                      ? statusBadge('AVAILABLE')
                      : `<span class="badge badge-warn">Queue: ${esc(book.reservationQueueCount)}</span>`}
                    <span class="mono text-log-time text-subtle">
                      ${esc(book.availableCopies)}/${esc(book.totalCopies)} on shelf
                    </span>
                  </div>
                  <div class="actions-cell">
                    ${actionBtn}
                    <a class="btn btn-ghost btn-sm" href="#/books/${book.id}">View details</a>
                  </div>
                </div>
              </div>
            </article>
          `;
        }).join('')}
      </div>`
    : `<div class="empty-state">
        <h3>No matching titles</h3>
        <p>Try broadening your title, author, or ISBN search, or clear the category filter.</p>
        <button type="button" class="btn btn-secondary" data-action="reset-catalogue">Reset filters</button>
      </div>`;

  return `
    <div class="container page-section view-enter">
      <div class="page-header">
        <div>
          <span class="eyebrow">Library Catalogue</span>
          <h1>Browse the collection</h1>
          <p>Search our collection of computer science, algorithms, software engineering, and systems titles.</p>
        </div>
        <div class="mono text-log-actor text-subtle">
          ${esc(books.length)} ${books.length === 1 ? 'title' : 'titles'} shown
        </div>
      </div>

      <form class="filter-bar" data-form="catalogue-search">
        <div class="search-box">
          <label for="cat-q" class="sr-only">Search by title, author or ISBN</label>
          <input id="cat-q" name="q" type="search" class="input" value="${esc(state.catalogueQuery)}" placeholder="Search by title, author or ISBN">
        </div>
        <button type="submit" class="btn btn-primary">Search</button>
        <div>
          <label for="cat-sort" class="sr-only">Sort catalogue</label>
          <select id="cat-sort" class="select" data-action="sort-catalogue">
            <option value="title" ${state.catalogueSort === 'title' ? 'selected' : ''}>Sort: Title A–Z</option>
            <option value="available" ${state.catalogueSort === 'available' ? 'selected' : ''}>Sort: Most available</option>
          </select>
        </div>
      </form>

      <div class="pill-row" role="group" aria-label="Filter by category">${pills}</div>
      ${cards}
    </div>
  `;
}

export async function renderBookDetail(bookId) {
  const res = await api.getBook(bookId);
  const b = res.data;
  const isAvail = b.availableCopies > 0;

  const copyRows = (b.copies || []).map(c => `
    <tr>
      <td class="mono cell-primary">${esc(c.barcode)}</td>
      <td>${esc(c.shelfLocation || 'Main Library')}</td>
      <td>${statusBadge(c.status)}</td>
      <td>${statusBadge(c.condition)}</td>
    </tr>
  `).join('');

  return `
    <div class="container page-section view-enter">
      <p class="mb-2xl"><a href="#/catalogue">← Back to catalogue</a></p>

      <div class="detail-grid">
        <div class="detail-cover-panel">
          ${bookCoverSvg(b)}
          <div class="text-center">
            ${isAvail ? statusBadge('AVAILABLE') : `<span class="badge badge-warn">Out on loan · ${esc(b.reservationQueueCount)} in queue</span>`}
            <div class="mono mt-sm text-log-actor text-subtle">
              ${esc(b.availableCopies)} of ${esc(b.totalCopies)} copies available
            </div>
          </div>
          <div class="stack-sm">
            <button type="button" class="btn btn-primary" ${isAvail ? '' : 'disabled'} data-action="request-loan" data-book-id="${b.id}">
              Request loan
            </button>
            <button type="button" class="btn btn-secondary" data-action="reserve-book" data-book-id="${b.id}">
              Place reservation
            </button>
          </div>
        </div>

        <div>
          <span class="eyebrow">${esc(b.category)}</span>
          <h1 class="title-tight">${esc(b.title)}</h1>
          ${b.subtitle ? `<p class="text-subtitle">${esc(b.subtitle)}</p>` : ''}
          <p class="text-author">by <strong>${esc(b.author)}</strong></p>
          ${b.foreword ? `<p class="field-hint">${esc(b.foreword)}</p>` : ''}

          ${b.pullQuote ? `<blockquote class="editorial-quote">“${esc(b.pullQuote)}”</blockquote>` : ''}

          <div class="spec-grid">
            <div class="spec-item"><div class="spec-label">ISBN</div><div class="spec-value mono">${esc(b.isbn)}</div></div>
            <div class="spec-item"><div class="spec-label">Edition</div><div class="spec-value">${esc(b.edition || 'Standard')}</div></div>
            <div class="spec-item"><div class="spec-label">Publisher</div><div class="spec-value">${esc(b.publisher || '—')}</div></div>
            <div class="spec-item"><div class="spec-label">Loan period</div><div class="spec-value tabular">${esc(b.loanPeriodDays)} days</div></div>
            <div class="spec-item"><div class="spec-label">Pickup location</div><div class="spec-value">${esc(b.pickupLocation)}</div></div>
            <div class="spec-item"><div class="spec-label">Call number</div><div class="spec-value mono">${esc(b.callNumber || '—')}</div></div>
          </div>

          <h3>About this book</h3>
          <p>${esc(b.description || 'Core university reference text held in the Main Library collection.')}</p>

          <div class="callout mt-md">
            <div>
              <strong>How availability works</strong>
              <p class="callout-copy-lg">
                Request a loan if copies are on shelf, or place a reserve to hold a spot in queue. We’ll notify you when your item is ready at the Main Library desk. Return by the due date to avoid overdue fees ($1.50/day).
              </p>
            </div>
          </div>
        </div>
      </div>

      <h3 class="mb-md">Physical copies</h3>
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th scope="col">Barcode</th>
              <th scope="col">Shelf location</th>
              <th scope="col">Status</th>
              <th scope="col">Condition</th>
            </tr>
          </thead>
          <tbody>
            ${copyRows || '<tr><td colspan="4">No physical copies registered yet.</td></tr>'}
          </tbody>
        </table>
      </div>
    </div>
  `;
}

export function renderLogin() {
  return `
    <div class="container page-section view-enter">
      <div class="auth-wrap">
        <div class="card-panel">
          <span class="eyebrow">University Account</span>
          <h2>Log in to Library System</h2>
          <p class="text-sm">Access your loans, renew items, manage reservations, or open staff operations.</p>

          <div class="tabs" role="tablist">
            <button type="button" class="tab-btn active" data-action="auth-tab" data-tab="login" role="tab" aria-selected="true">Log in</button>
            <button type="button" class="tab-btn" data-action="auth-tab" data-tab="register" role="tab" aria-selected="false">Create student account</button>
            <button type="button" class="tab-btn" data-action="auth-tab" data-tab="forgot" role="tab" aria-selected="false">Forgot password</button>
          </div>

          <div id="auth-panel-login">
            <form data-form="login" novalidate>
              <div class="field">
                <label for="login-email">University email</label>
                <input id="login-email" name="email" type="email" class="input" placeholder="you@university.edu" required autocomplete="username">
              </div>
              <div class="field">
                <label for="login-password">Password</label>
                <input id="login-password" name="password" type="password" class="input" placeholder="Enter your password" required autocomplete="current-password">
              </div>
              <div id="login-error" class="field-error mb-lg"></div>
              <button type="submit" class="btn btn-primary btn-lg w-full">Log in</button>
            </form>
          </div>

          <div id="auth-panel-register" hidden>
            <form data-form="register" novalidate>
              <div class="field">
                <label for="reg-name">Full name</label>
                <input id="reg-name" name="fullName" type="text" class="input" placeholder="Your full name" required>
              </div>
              <div class="field">
                <label for="reg-email">University email</label>
                <input id="reg-email" name="email" type="email" class="input" placeholder="you@university.edu" required>
              </div>
              <div class="field">
                <label for="reg-password">Password</label>
                <input id="reg-password" name="password" type="password" class="input" placeholder="Minimum 8 characters" required minlength="8">
                <span class="field-hint">Stored as a BCrypt (cost 12) hash. New self-registrations are assigned the STUDENT role.</span>
              </div>
              <div id="register-error" class="field-error mb-lg"></div>
              <button type="submit" class="btn btn-primary btn-lg w-full">Create account</button>
            </form>
          </div>

          <div id="auth-panel-forgot" hidden>
            <form data-form="forgot-password" novalidate>
              <div class="field">
                <label for="forgot-email">University email</label>
                <input id="forgot-email" name="email" type="email" class="input" placeholder="you@university.edu" required>
                <span class="field-hint">Returns a neutral response regardless of whether the address exists (prevents account enumeration).</span>
              </div>
              <div id="forgot-feedback" class="field-hint mb-lg"></div>
              <button type="submit" class="btn btn-primary w-full">Send reset instructions</button>
            </form>
          </div>
        </div>

        <aside class="card-panel bg-tray">
          <span class="eyebrow">Local Dev Seed Accounts</span>
          <h3 class="mb-sm">Quick-fill demo profiles</h3>
          <p class="loading-note mb-xl">Seeded only when <span class="mono">library.seed.enabled=true</span> (disabled in production).</p>
          <div class="demo-list">
            <button type="button" class="demo-btn" data-action="fill-demo" data-email="maya.patel@university.edu" data-pass="StudentPass!2026">
              <div><div class="cell-primary">Maya Patel (Student)</div><div class="cell-sub">Has $20.00 unpaid fine, active &amp; overdue loans</div></div>
              <span class="badge badge-warn">Paused</span>
            </button>
            <button type="button" class="demo-btn" data-action="fill-demo" data-email="daniel.wu@university.edu" data-pass="StudentPass!2026">
              <div><div class="cell-primary">Daniel Wu (Student)</div><div class="cell-sub">Zero fines · ready to request loans</div></div>
              <span class="badge badge-ok">Eligible</span>
            </button>
            <button type="button" class="demo-btn" data-action="fill-demo" data-email="staff@university.edu" data-pass="StaffPass!2026">
              <div><div class="cell-primary">Elena Martinez (Staff)</div><div class="cell-sub">Pickups, returns, reminders, catalogue edits</div></div>
              <span class="badge badge-neutral">Staff</span>
            </button>
            <button type="button" class="demo-btn" data-action="fill-demo" data-email="samira.khan@university.edu" data-pass="AdminPass!2026">
              <div><div class="cell-primary">Samira Khan (Admin)</div><div class="cell-sub">Full access, user management, audit logs</div></div>
              <span class="badge badge-ok">Admin</span>
            </button>
            <button type="button" class="demo-btn" data-action="fill-demo" data-email="priya.nair@university.edu" data-pass="StudentPass!2026">
              <div><div class="cell-primary">Priya Nair (Suspended)</div><div class="cell-sub">Verifies 403 block on suspended accounts</div></div>
              <span class="badge badge-err">Suspended</span>
            </button>
          </div>
        </aside>
      </div>
    </div>
  `;
}

export async function renderLoans() {
  const [loansRes, finesRes] = await Promise.all([api.myLoans(), api.myFines()]);
  const loans = loansRes.data || [];
  const fines = finesRes.data;

  const counts = {
    ACTIVE: loans.filter(l => l.status === 'ACTIVE').length,
    REQUESTED: loans.filter(l => l.status === 'REQUESTED').length,
    OVERDUE: loans.filter(l => l.status === 'OVERDUE').length,
    RETURNED: loans.filter(l => l.status === 'RETURNED').length
  };

  const pauseBanner = fines?.borrowingPaused
    ? `<div class="callout callout-warn">
        <div>
          <strong>Unpaid fines pause new loan requests and renewals.</strong>
          <p class="callout-copy">You have ${esc(fines.unpaidCount)} unpaid fine(s) totaling <strong class="tabular">${formatMoney(fines.totalUnpaidBalance)}</strong>.</p>
        </div>
        <a class="btn btn-brass btn-sm" href="#/fines">Review &amp; pay fines</a>
      </div>`
    : '';

  const rows = loans.map(l => {
    const keyDate = l.status === 'REQUESTED'
      ? `Pick up by ${formatDate(l.pickupDeadline)}`
      : l.status === 'RETURNED'
        ? `Returned ${formatDate(l.returnedDate)}`
        : formatDate(l.dueDate);
    const actions = [];
    if (l.status === 'ACTIVE' && l.canRenew && !fines?.borrowingPaused) {
      actions.push(`<button type="button" class="btn btn-primary btn-sm" data-action="renew-loan" data-loan-id="${l.id}">Renew</button>`);
    }
    if (l.status === 'REQUESTED') {
      actions.push(`<button type="button" class="btn btn-danger btn-sm" data-action="cancel-loan" data-loan-id="${l.id}">Cancel</button>`);
    }
    actions.push(`<a class="btn btn-ghost btn-sm" href="#/books/${l.bookId}">View details</a>`);
    return `
      <tr>
        <td>
          <div class="cell-primary">${esc(l.bookTitle)}</div>
          <div class="cell-sub">${esc(l.bookAuthor)}${l.copyBarcode ? ` · <span class="mono">${esc(l.copyBarcode)}</span>` : ''}</div>
        </td>
        <td>${statusBadge(l.status)}</td>
        <td class="tabular">${esc(keyDate)}</td>
        <td class="tabular">${esc(l.renewCount)}/${esc(l.maxRenewals)}</td>
        <td><div class="actions-cell">${actions.join('')}</div></td>
      </tr>
    `;
  }).join('');

  return `
    <div class="container page-section view-enter">
      <div class="page-header">
        <div>
          <span class="eyebrow">Student Workspace</span>
          <h1>My loans</h1>
          <p>View and manage the books you have borrowed, requested for pickup, or returned.</p>
        </div>
        <a class="btn btn-primary" href="#/catalogue">Browse catalogue</a>
      </div>

      ${pauseBanner}

      <div class="kpi-grid">
        <div class="kpi-card ok"><div class="kpi-label">Active loans</div><div class="kpi-value">${counts.ACTIVE}</div></div>
        <div class="kpi-card warn"><div class="kpi-label">Requested</div><div class="kpi-value">${counts.REQUESTED}</div></div>
        <div class="kpi-card err"><div class="kpi-label">Overdue</div><div class="kpi-value">${counts.OVERDUE}</div></div>
        <div class="kpi-card"><div class="kpi-label">Returned</div><div class="kpi-value">${counts.RETURNED}</div></div>
      </div>

      ${loans.length ? `
        <div class="table-wrap">
          <table class="data-table">
            <thead>
              <tr>
                <th scope="col">Book</th>
                <th scope="col">Status</th>
                <th scope="col">Due / Pickup Date</th>
                <th scope="col">Renewals</th>
                <th scope="col">Actions</th>
              </tr>
            </thead>
            <tbody>${rows}</tbody>
          </table>
        </div>
      ` : `
        <div class="empty-state">
          <h3>No loans yet</h3>
          <p>Search the catalogue to borrow your first title.</p>
          <a class="btn btn-primary" href="#/catalogue">Search catalogue</a>
        </div>
      `}
    </div>
  `;
}

export async function renderReservations() {
  const res = await api.myReservations();
  const reservations = res.data || [];

  const rows = reservations.map(r => {
    const isActive = r.status === 'WAITING' || r.status === 'READY_FOR_PICKUP';
    return `
      <tr>
        <td>
          <div class="cell-primary">${esc(r.bookTitle)}</div>
          <div class="cell-sub">${esc(r.bookAuthor)} · ${esc(r.bookCategory)}</div>
        </td>
        <td class="mono">${isActive ? `#${esc(r.queuePosition)} in queue` : '—'}</td>
        <td>${statusBadge(r.status)}</td>
        <td class="tabular">${formatDate(r.expiryDate)}</td>
        <td>
          <div class="actions-cell">
            <a class="btn btn-secondary btn-sm" href="#/books/${r.bookId}">View book</a>
            ${isActive ? `<button type="button" class="btn btn-danger btn-sm" data-action="cancel-reservation" data-reservation-id="${r.id}">Cancel reservation</button>` : ''}
          </div>
        </td>
      </tr>
    `;
  }).join('');

  return `
    <div class="container page-section view-enter">
      <div class="page-header">
        <div>
          <span class="eyebrow">Student Workspace</span>
          <h1>My reservations</h1>
          <p>Your queue position shows how many people are ahead of you. If items are not collected by the expiry date, the reservation is cancelled automatically.</p>
        </div>
        <a class="btn btn-primary" href="#/catalogue">Browse catalogue</a>
      </div>

      ${reservations.length ? `
        <div class="table-wrap">
          <table class="data-table">
            <thead>
              <tr>
                <th scope="col">Book</th>
                <th scope="col">Queue position</th>
                <th scope="col">Status</th>
                <th scope="col">Expiry date</th>
                <th scope="col">Action</th>
              </tr>
            </thead>
            <tbody>${rows}</tbody>
          </table>
        </div>
      ` : `
        <div class="empty-state">
          <h3>No active reservations</h3>
          <p>When all copies of a book are out on loan, you can reserve it to hold your place in queue.</p>
          <a class="btn btn-primary" href="#/catalogue">Explore catalogue</a>
        </div>
      `}
    </div>
  `;
}

export async function renderFines() {
  const res = await api.myFines();
  const data = res.data;
  const fines = data?.fines || [];

  const rows = fines.map(f => `
    <tr>
      <td>
        <div class="cell-primary">${esc(f.bookTitle)}</div>
        <div class="cell-sub">Issued ${formatDate(f.issuedDate)}</div>
      </td>
      <td>${esc(f.reason)}</td>
      <td class="mono tabular cell-primary">${formatMoney(f.amount)}</td>
      <td>${statusBadge(f.status)}</td>
      <td>
        ${f.status === 'UNPAID'
          ? `<button type="button" class="btn btn-primary btn-sm" data-action="pay-fine" data-fine-id="${f.id}">Pay now</button>`
          : `<span class="cell-sub">Settled</span>`}
      </td>
    </tr>
  `).join('');

  return `
    <div class="container page-section view-enter">
      <div class="page-header">
        <div>
          <span class="eyebrow">Student Workspace</span>
          <h1>My fines</h1>
          <p>Review details and settle unpaid fines tied to your library account. Payments here are simulated for local testing.</p>
        </div>
        ${data.unpaidCount > 0
          ? `<button type="button" class="btn btn-primary btn-lg" data-action="pay-all-fines">Pay all unpaid fines (${formatMoney(data.totalUnpaidBalance)})</button>`
          : ''}
      </div>

      ${data.borrowingPaused ? `
        <div class="callout callout-err">
          <div>
            <strong>Unpaid fines pause new loan requests.</strong>
            <p class="callout-copy">Please clear your unpaid fines to continue requesting and renewing loans.</p>
          </div>
        </div>
      ` : `
        <div class="callout callout-ok">
          <div><strong>Account in good standing.</strong> You have no unpaid fines pausing loan requests.</div>
        </div>
      `}

      <div class="kpi-grid">
        <div class="kpi-card ${data.borrowingPaused ? 'err' : 'ok'}">
          <div class="kpi-label">Total balance</div>
          <div class="kpi-value">${formatMoney(data.totalUnpaidBalance)}</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-label">Unpaid fines</div>
          <div class="kpi-value">${esc(data.unpaidCount)}</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-label">Borrowing status</div>
          <div class="mt-xs">${data.borrowingPaused ? '<span class="badge badge-err">Paused</span>' : '<span class="badge badge-ok">Eligible</span>'}</div>
        </div>
      </div>

      ${fines.length ? `
        <div class="table-wrap">
          <table class="data-table">
            <thead>
              <tr>
                <th scope="col">Book</th>
                <th scope="col">Reason</th>
                <th scope="col">Amount</th>
                <th scope="col">Status</th>
                <th scope="col">Action</th>
              </tr>
            </thead>
            <tbody>${rows}</tbody>
          </table>
        </div>
      ` : `<div class="empty-state"><h3>No fines recorded</h3><p>Keep returning items on time to maintain a clean record.</p></div>`}
    </div>
  `;
}

export async function renderStaff() {
  const dashRes = await api.staffDashboard();
  const dash = dashRes.data;
  const tab = state.staffTab;

  let activeRows = [];
  if (tab === 'overdue') activeRows = dash.overdueLoans || [];
  else if (tab === 'due-today') activeRows = dash.dueTodayLoans || [];
  else if (tab === 'all') {
    const allRes = await api.staffLoans();
    activeRows = allRes.data || [];
  } else {
    activeRows = dash.pendingPickups || [];
  }

  const rowsHtml = activeRows.map(l => {
    const actions = [];
    if (l.status === 'REQUESTED') {
      actions.push(`<button type="button" class="btn btn-primary btn-sm" data-action="confirm-pickup" data-loan-id="${l.id}">Confirm pickup</button>`);
    }
    if (l.status === 'ACTIVE' || l.status === 'OVERDUE') {
      actions.push(`<button type="button" class="btn btn-secondary btn-sm" data-action="process-return" data-loan-id="${l.id}">Process return</button>`);
      actions.push(`<button type="button" class="btn btn-ghost btn-sm" data-action="send-reminder" data-loan-id="${l.id}">Send reminder</button>`);
    }
    return `
      <tr>
        <td>
          <div class="cell-primary">${esc(l.studentName)}</div>
          <div class="cell-sub">${esc(l.studentEmail)}</div>
        </td>
        <td>
          <div class="cell-primary">${esc(l.bookTitle)}</div>
          <div class="cell-sub">${l.copyBarcode ? `<span class="mono">${esc(l.copyBarcode)}</span>` : 'Copy assigned at pickup'}</div>
        </td>
        <td>${statusBadge(l.status)}</td>
        <td class="tabular">${formatDate(l.status === 'REQUESTED' ? l.requestedDate : l.borrowedDate)}</td>
        <td class="tabular">${formatDate(l.status === 'REQUESTED' ? l.pickupDeadline : l.dueDate)}</td>
        <td><div class="actions-cell">${actions.join('') || '—'}</div></td>
      </tr>
    `;
  }).join('');

  return `
    <div class="container page-section view-enter">
      <div class="page-header">
        <div>
          <span class="eyebrow">Staff Workspace</span>
          <h1>Staff dashboard</h1>
          <p>Overview of daily library operations, pickup confirmations, returns processing, and overdue reminders.</p>
        </div>
        <a class="btn btn-secondary" href="#/admin/books">Manage books &amp; copies</a>
      </div>

      <div class="kpi-grid">
        <div class="kpi-card warn"><div class="kpi-label">Pending pickups</div><div class="kpi-value">${esc(dash.pendingPickupsCount)}</div></div>
        <div class="kpi-card ok"><div class="kpi-label">Returns due today</div><div class="kpi-value">${esc(dash.returnsDueTodayCount)}</div></div>
        <div class="kpi-card err"><div class="kpi-label">Overdue loans</div><div class="kpi-value">${esc(dash.overdueLoansCount)}</div></div>
        <div class="kpi-card"><div class="kpi-label">Active loans</div><div class="kpi-value">${esc(dash.activeLoansCount)}</div></div>
      </div>

      <div class="tabs" role="tablist">
        <button type="button" class="tab-btn ${tab === 'pickups' ? 'active' : ''}" data-action="staff-tab" data-tab="pickups">Requests waiting for pickup (${esc(dash.pendingPickupsCount)})</button>
        <button type="button" class="tab-btn ${tab === 'overdue' ? 'active' : ''}" data-action="staff-tab" data-tab="overdue">Overdue loans (${esc(dash.overdueLoansCount)})</button>
        <button type="button" class="tab-btn ${tab === 'due-today' ? 'active' : ''}" data-action="staff-tab" data-tab="due-today">Due today (${esc(dash.returnsDueTodayCount)})</button>
        <button type="button" class="tab-btn ${tab === 'all' ? 'active' : ''}" data-action="staff-tab" data-tab="all">All loans</button>
      </div>

      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th scope="col">Student</th>
              <th scope="col">Book</th>
              <th scope="col">Status</th>
              <th scope="col">${tab === 'pickups' ? 'Requested' : 'Borrowed'}</th>
              <th scope="col">${tab === 'pickups' ? 'Pickup deadline' : 'Due date'}</th>
              <th scope="col">Action</th>
            </tr>
          </thead>
          <tbody>
            ${rowsHtml || '<tr><td colspan="6" class="table-empty-cell">No records in this queue.</td></tr>'}
          </tbody>
        </table>
      </div>
    </div>
  `;
}

export async function renderAdminBooks() {
  const res = await api.listBooks();
  const books = res.data || [];
  const isAdmin = hasRole('ADMIN');

  const rows = books.map(b => `
    <tr>
      <td>
        <div class="cell-primary">${esc(b.title)}</div>
        <div class="cell-sub mono">${esc(b.isbn)}</div>
      </td>
      <td>${esc(b.author)}</td>
      <td>${esc(b.category)}</td>
      <td class="tabular">${esc(b.totalCopies)} copies</td>
      <td class="tabular">${b.availableCopies > 0 ? `<span class="badge badge-ok">${esc(b.availableCopies)} available</span>` : `<span class="badge badge-warn">0 available</span>`}</td>
      <td>
        <div class="actions-cell">
          <button type="button" class="btn btn-secondary btn-sm" data-action="manage-copies" data-book-id="${b.id}" data-book-title="${esc(b.title)}">Copies</button>
          <button type="button" class="btn btn-ghost btn-sm" data-action="edit-book" data-book-id="${b.id}">Edit</button>
          ${isAdmin ? `<button type="button" class="btn btn-danger btn-sm" data-action="delete-book" data-book-id="${b.id}" data-book-title="${esc(b.title)}">Delete</button>` : ''}
        </div>
      </td>
    </tr>
  `).join('');

  return `
    <div class="container page-section view-enter">
      <div class="page-header">
        <div>
          <span class="eyebrow">Catalogue Administration</span>
          <h1>Manage books and copies</h1>
          <p>Maintain the catalogue by adding new titles, updating book details, and tracking physical copy barcodes and conditions.</p>
        </div>
        <button type="button" class="btn btn-primary" data-action="open-add-book">+ Add book</button>
      </div>

      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th scope="col">Title &amp; ISBN</th>
              <th scope="col">Author</th>
              <th scope="col">Category</th>
              <th scope="col">Copies</th>
              <th scope="col">Availability</th>
              <th scope="col">Action</th>
            </tr>
          </thead>
          <tbody>${rows}</tbody>
        </table>
      </div>
    </div>
  `;
}

export async function renderAdminUsers() {
  const roleFilter = state.adminUserRole === 'ALL' ? '' : state.adminUserRole;
  const [usersRes, logsRes] = await Promise.all([api.listUsers(roleFilter), api.auditLogs()]);
  const users = usersRes.data || [];
  const logs = (logsRes.data || []).slice(0, 20);

  const filterBtns = ['ALL', 'STUDENT', 'STAFF', 'ADMIN'].map(r => `
    <button type="button" class="pill-btn ${state.adminUserRole === r ? 'active' : ''}" data-action="filter-users" data-role="${r}">
      ${r === 'ALL' ? 'All accounts' : r.charAt(0) + r.slice(1).toLowerCase()}
    </button>
  `).join('');

  const userRows = users.map(u => {
    const isSelf = state.user?.id === u.id;
    const toggleBtn = u.status === 'ACTIVE'
      ? `<button type="button" class="btn btn-danger btn-sm" ${isSelf ? 'disabled title="Cannot suspend your own account"' : ''} data-action="toggle-user-status" data-user-id="${u.id}" data-next-status="SUSPENDED">Suspend</button>`
      : `<button type="button" class="btn btn-primary btn-sm" data-action="toggle-user-status" data-user-id="${u.id}" data-next-status="ACTIVE">Reactivate</button>`;
    return `
      <tr>
        <td>
          <div class="cell-primary">${esc(u.fullName)} ${isSelf ? '<span class="field-hint">(you)</span>' : ''}</div>
          <div class="cell-sub">${esc(u.email)}</div>
        </td>
        <td><span class="badge badge-neutral">${esc(u.role)}</span></td>
        <td>${statusBadge(u.status)}</td>
        <td class="tabular">${esc(u.activeLoansCount)} active</td>
        <td class="mono tabular">${formatMoney(u.unpaidFinesBalance)}</td>
        <td>${toggleBtn}</td>
      </tr>
    `;
  }).join('');

  const logRows = logs.map(l => `
    <tr>
      <td class="mono text-log-time">${esc(String(l.createdAt || '').replace('T', ' ').slice(0, 19))}</td>
      <td class="mono text-log-action">${esc(l.action)}</td>
      <td class="text-log-actor">${esc(l.actorEmail)}</td>
      <td>${statusBadge(l.outcome)}</td>
      <td class="text-log-detail">${esc(l.details)}</td>
    </tr>
  `).join('');

  return `
    <div class="container page-section view-enter">
      <div class="page-header">
        <div>
          <span class="eyebrow">Administrator Workspace</span>
          <h1>Access &amp; permissions</h1>
          <p>Manage staff accounts and student access. Suspend or reactivate accounts and review the immutable audit trail.</p>
        </div>
        <button type="button" class="btn btn-primary" data-action="open-add-user">+ Add account</button>
      </div>

      <div class="pill-row">${filterBtns}</div>

      <div class="table-wrap mb-3xl">
        <table class="data-table">
          <thead>
            <tr>
              <th scope="col">Account</th>
              <th scope="col">Role</th>
              <th scope="col">Account status</th>
              <th scope="col">Loans</th>
              <th scope="col">Unpaid fines</th>
              <th scope="col">Action</th>
            </tr>
          </thead>
          <tbody>${userRows}</tbody>
        </table>
      </div>

      <h3 class="mb-md">Recent security &amp; circulation audit logs</h3>
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th scope="col">UTC Time</th>
              <th scope="col">Action</th>
              <th scope="col">Actor</th>
              <th scope="col">Outcome</th>
              <th scope="col">Details</th>
            </tr>
          </thead>
          <tbody>${logRows || '<tr><td colspan="5">No audit events recorded.</td></tr>'}</tbody>
        </table>
      </div>
    </div>
  `;
}

export async function renderSecurity() {
  const res = await api.securityStatus();
  const s = res.data;

  const headersHtml = (s.activeHeaders || []).map(h =>
    `<li><span>${esc(h)}</span><span class="badge badge-ok">Enforced</span></li>`
  ).join('');

  return `
    <div class="container page-section view-enter">
      <div class="page-header">
        <div>
          <span class="eyebrow">Transport &amp; API Hardening</span>
          <h1>Security &amp; HTTPS posture</h1>
          <p>Live security telemetry reported directly from the Spring Security 6 filter chain and servlet container.</p>
        </div>
        ${s.requestIsSecure
          ? '<span class="badge badge-ok">TLS Encrypted (HTTPS)</span>'
          : '<span class="badge badge-warn">Local HTTP Dev Profile</span>'}
      </div>

      <div class="two-col">
        <div class="card-panel">
          <h3>Runtime transport &amp; auth</h3>
          <div class="spec-grid spec-grid-2">
            <div class="spec-item"><div class="spec-label">Scheme</div><div class="spec-value mono">${esc(s.requestScheme.toUpperCase())}</div></div>
            <div class="spec-item"><div class="spec-label">Protocol</div><div class="spec-value mono">${esc(s.serverProtocol)}</div></div>
            <div class="spec-item"><div class="spec-label">SSL Keystore</div><div class="spec-value">${s.sslConfigured ? 'Enabled (PKCS12)' : 'Off (dev profile)'}</div></div>
            <div class="spec-item"><div class="spec-label">HTTP → HTTPS Redirect</div><div class="spec-value">${s.httpsRedirectEnabled ? 'Active (:8080 → :8443)' : 'Standby'}</div></div>
            <div class="spec-item"><div class="spec-label">JWT Algorithm</div><div class="spec-value mono">${esc(s.jwtAlgorithm)}</div></div>
            <div class="spec-item"><div class="spec-label">Token TTL</div><div class="spec-value tabular">${esc(s.jwtExpirationSeconds / 60)} min</div></div>
          </div>
          <p class="text-sm mb-md">${esc(s.note)}</p>
          <div class="callout m-0">
            <div>
              <strong class="strong-sm">Enable HTTPS locally (TLSv1.3 / TLSv1.2)</strong>
              <p class="mono code-note">./scripts/run-https.sh  # or .\scripts\run-https.ps1 on Windows</p>
            </div>
          </div>
        </div>

        <div class="card-panel">
          <h3>Active HTTP security headers</h3>
          <ul class="header-checklist">${headersHtml}</ul>
        </div>
      </div>
    </div>
  `;
}

export function renderHelp() {
  return `
    <div class="container page-section view-enter">
      <div class="page-header">
        <div>
          <span class="eyebrow">Support &amp; Policy</span>
          <h1>Help, FAQs &amp; accessibility</h1>
          <p>Loan periods, reservation queues, overdue fees, and how to contact the Main Library circulation desk.</p>
        </div>
      </div>

      <div class="two-col">
        <div class="card-panel">
          <h3>Borrowing &amp; fines</h3>
          <p><strong>Standard loan period:</strong> 14 days from pickup confirmation, renewable up to 2 times if no one else is waiting.</p>
          <p><strong>Pickup window:</strong> Approved requests are held at the Main Library desk for 4 days.</p>
          <p><strong>Overdue fees:</strong> $1.50 per day past due date. Any unpaid fine temporarily pauses new loan requests and renewals until settled.</p>
          <p><strong>Reservations:</strong> Queue positions advance automatically when copies are returned and checked in by staff.</p>
        </div>
        <div class="card-panel">
          <h3>Accessibility &amp; contact</h3>
          <p>This interface provides keyboard navigation, a skip-to-content link, visible focus rings, WCAG AA contrast across archival surfaces, semantic table headers, and reduced-motion support.</p>
          <p><strong>Email:</strong> <a href="mailto:library@university.edu">library@university.edu</a><br>
             <strong>Phone:</strong> +1 555 123 4567<br>
             <strong>Location:</strong> University Library, Main Campus</p>
          <p class="mono text-xs-mono m-0">API Spec: <a href="/api-docs/openapi.yaml" target="_blank" rel="noopener noreferrer">/api-docs/openapi.yaml</a></p>
        </div>
      </div>
    </div>
  `;
}

export function renderAccessDenied(requiredLabel) {
  return `
    <div class="container page-section view-enter">
      <div class="empty-state">
        <span class="eyebrow">Access Restricted</span>
        <h3>${isAuthenticated() ? 'Insufficient permissions' : 'Sign in required'}</h3>
        <p>${isAuthenticated()
          ? `This page requires ${esc(requiredLabel)} access.`
          : `Please log in with a ${esc(requiredLabel)} account to continue.`}</p>
        <div class="actions-cell center-actions">
          <a class="btn btn-primary" href="#/login">Go to login</a>
          <a class="btn btn-secondary" href="#/catalogue">Browse catalogue</a>
        </div>
      </div>
    </div>
  `;
}
