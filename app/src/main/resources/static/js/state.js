const TOKEN_KEY = 'library_jwt';
const USER_KEY = 'library_user';

export const state = {
  token: sessionStorage.getItem(TOKEN_KEY) || null,
  user: (() => {
    try {
      const raw = sessionStorage.getItem(USER_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  })(),
  mobileNavOpen: false,
  catalogueQuery: '',
  catalogueCategory: 'All',
  catalogueSort: 'title',
  staffTab: 'pickups',
  adminUserRole: 'ALL'
};

export function setAuth(token, user) {
  state.token = token;
  state.user = user;
  if (token) {
    sessionStorage.setItem(TOKEN_KEY, token);
  } else {
    sessionStorage.removeItem(TOKEN_KEY);
  }
  if (user) {
    sessionStorage.setItem(USER_KEY, JSON.stringify(user));
  } else {
    sessionStorage.removeItem(USER_KEY);
  }
}

export function clearAuth() {
  setAuth(null, null);
}

export function isAuthenticated() {
  return Boolean(state.token && state.user);
}

export function hasRole(...roles) {
  return Boolean(state.user && roles.includes(state.user.role));
}

export function parseRoute() {
  const raw = window.location.hash.replace(/^#/, '') || '/';
  const [pathPart] = raw.split('?');
  const path = pathPart.startsWith('/') ? pathPart : '/' + pathPart;
  const bookMatch = path.match(/^\/books\/(\d+)$/);
  if (bookMatch) {
    return { name: 'book-detail', id: Number(bookMatch[1]), path };
  }
  switch (path) {
    case '/': return { name: 'home', path };
    case '/catalogue': return { name: 'catalogue', path };
    case '/login': return { name: 'login', path };
    case '/loans': return { name: 'loans', path };
    case '/reservations': return { name: 'reservations', path };
    case '/fines': return { name: 'fines', path };
    case '/staff': return { name: 'staff', path };
    case '/admin/books': return { name: 'admin-books', path };
    case '/admin/users': return { name: 'admin-users', path };
    case '/security': return { name: 'security', path };
    case '/help': return { name: 'help', path };
    default: return { name: 'home', path: '/' };
  }
}
