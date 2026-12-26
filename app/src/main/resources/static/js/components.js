export function esc(value) {
  return String(value ?? '')
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

export function formatMoney(amount) {
  const num = Number(amount ?? 0);
  return `$${num.toFixed(2)}`;
}

export function formatDate(isoDate) {
  if (!isoDate) return '—';
  const parts = String(isoDate).slice(0, 10).split('-');
  if (parts.length !== 3) return esc(isoDate);
  const months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
  const m = Number(parts[1]) - 1;
  return `${parts[2]} ${months[m] || parts[1]} ${parts[0]}`;
}

export function statusBadge(status) {
  const map = {
    ON_SHELF: ['ok', 'On shelf'],
    AVAILABLE: ['ok', 'Available'],
    ACTIVE: ['ok', 'Active'],
    PAID: ['ok', 'Paid'],
    READY_FOR_PICKUP: ['ok', 'Ready for pickup'],
    EXCELLENT: ['ok', 'Excellent'],
    REQUESTED: ['warn', 'Requested'],
    RESERVED: ['warn', 'Reserved'],
    WAITING: ['warn', 'Waiting'],
    GOOD: ['neutral', 'Good'],
    FAIR: ['warn', 'Fair'],
    OVERDUE: ['err', 'Overdue'],
    UNPAID: ['err', 'Unpaid'],
    SUSPENDED: ['err', 'Suspended'],
    DAMAGED: ['err', 'Damaged'],
    LOST: ['err', 'Lost'],
    MAINTENANCE: ['warn', 'Maintenance'],
    RETURNED: ['neutral', 'Returned'],
    CANCELLED: ['neutral', 'Cancelled'],
    EXPIRED: ['neutral', 'Expired'],
    FULFILLED: ['ok', 'Fulfilled'],
    WAIVED: ['neutral', 'Waived'],
    SUCCESS: ['ok', 'Success'],
    ACCEPTED: ['neutral', 'Accepted'],
    FAILURE: ['err', 'Failure']
  };
  const [tone, label] = map[status] || ['neutral', String(status || '').replaceAll('_', ' ')];
  return `<span class="badge badge-${tone}">${esc(label)}</span>`;
}

function wrapLines(text, maxChars = 15, maxLines = 3) {
  const words = String(text || '').split(/\s+/).filter(Boolean);
  const lines = [];
  let current = '';
  for (const w of words) {
    if ((current + ' ' + w).trim().length <= maxChars) {
      current = (current + ' ' + w).trim();
    } else {
      if (current) lines.push(current);
      current = w;
      if (lines.length === maxLines - 1) break;
    }
  }
  if (current && lines.length < maxLines) lines.push(current);
  return lines;
}

export function bookCoverSvg(book, className = '') {
  const bg = /^#[0-9a-fA-F]{6}$/.test(book.coverAccent || '') ? book.coverAccent : '#1E4D3B';
  const lines = wrapLines(book.title, 15, 3);
  const firstAuthor = String(book.author || '').split(',')[0].replace(/\s+and\s+.*/i, '');
  const titleSvg = lines.map((line, idx) =>
    `<text x="108" y="${96 + idx * 24}" text-anchor="middle" fill="#F7F4EE" font-family="Newsreader, Georgia, serif" font-size="19" font-weight="500">${esc(line)}</text>`
  ).join('');
  const callNum = esc(book.callNumber || book.isbn || 'MONOGRAPH');

  return `
    <svg class="${esc(className)}" viewBox="0 0 200 280" role="img" aria-label="Book cover for ${esc(book.title)}">
      <rect x="0" y="0" width="200" height="280" rx="3" fill="${esc(bg)}"/>
      <rect x="0" y="0" width="16" height="280" fill="rgba(0,0,0,0.22)"/>
      <line x1="16" y1="0" x2="16" y2="280" stroke="rgba(255,255,255,0.16)" stroke-width="1"/>
      <rect x="28" y="20" width="154" height="240" fill="none" stroke="rgba(210,179,120,0.58)" stroke-width="1"/>
      <line x1="56" y1="54" x2="160" y2="54" stroke="rgba(210,179,120,0.55)" stroke-width="0.9"/>
      <text x="108" y="42" text-anchor="middle" fill="#D2B378" font-family="JetBrains Mono, monospace" font-size="8.2" letter-spacing="1.4">${esc((book.edition || 'ARCHIVE EDITION').toUpperCase())}</text>
      ${titleSvg}
      <text x="108" y="198" text-anchor="middle" fill="rgba(247,244,238,0.82)" font-family="Plus Jakarta Sans, sans-serif" font-size="10.5">${esc(firstAuthor)}</text>
      <line x1="72" y1="224" x2="144" y2="224" stroke="rgba(210,179,120,0.45)" stroke-width="0.8"/>
      <text x="108" y="242" text-anchor="middle" fill="#D2B378" font-family="JetBrains Mono, monospace" font-size="7.5" letter-spacing="0.8">${callNum}</text>
    </svg>
  `;
}

export function toast(message, tone = 'ok') {
  const root = document.getElementById('toast-root');
  if (!root) return;
  const el = document.createElement('div');
  el.className = `toast toast-${tone}`;
  el.textContent = message;
  root.appendChild(el);
  setTimeout(() => {
    el.remove();
  }, 4200);
}

export function openModal({ title, bodyHtml, wide = false, onMount = null }) {
  const root = document.getElementById('modal-root');
  if (!root) return;
  root.innerHTML = `
    <div class="modal-backdrop" data-modal-close="backdrop" role="dialog" aria-modal="true" aria-labelledby="modal-title">
      <div class="modal-panel ${wide ? 'modal-wide' : ''}">
        <div class="modal-header">
          <h3 id="modal-title">${esc(title)}</h3>
          <button type="button" class="btn btn-ghost btn-sm" data-modal-close="button" aria-label="Close dialog">Close</button>
        </div>
        <div class="modal-body">${bodyHtml}</div>
      </div>
    </div>
  `;
  const panel = root.querySelector('.modal-panel');
  const firstInput = panel?.querySelector('input, select, textarea, button.btn-primary');
  if (firstInput) firstInput.focus();
  if (onMount) onMount(root);
}

export function closeModal() {
  const root = document.getElementById('modal-root');
  if (root) root.innerHTML = '';
}

export function brandLogoSvg(cls = 'brand-mark') {
  return `
    <svg class="${esc(cls)}" viewBox="0 0 32 32" aria-hidden="true">
      <rect width="32" height="32" rx="6" fill="#17221E"/>
      <path d="M8 8.5C8 7.67 8.67 7 9.5 7H15v18H9.5C8.67 25 8 24.33 8 23.5v-15Z" fill="#EFEAE0"/>
      <path d="M24 8.5C24 7.67 23.33 7 22.5 7H17v18h5.5c.83 0 1.5-.67 1.5-1.5v-15Z" fill="#A67C37"/>
      <rect x="15.25" y="7" width="1.5" height="18" fill="#17221E"/>
    </svg>
  `;
}
