const TOKEN_KEY = 'tongue_admin_token'
const ROLE_KEY = 'tongue_admin_role'
const USERNAME_KEY = 'tongue_admin_username'


export function saveAuth(payload) {
  localStorage.setItem(TOKEN_KEY, payload.token)
  localStorage.setItem(ROLE_KEY, payload.role || 'user')
  localStorage.setItem(USERNAME_KEY, payload.username || '')
}

export function clearAuth() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(ROLE_KEY)
  localStorage.removeItem(USERNAME_KEY)
}

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function getRole() {
  return localStorage.getItem(ROLE_KEY) || 'user'
}

export function getUsername() {
  return localStorage.getItem(USERNAME_KEY) || ''
}

export function isLoggedIn() {
  return Boolean(getToken())
}
