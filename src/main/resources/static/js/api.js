// Shared helpers used by every page: API requests, login session and navigation.

const API_URL = '/api';
const SESSION_KEY = 'rentalListingsSession';

// ===== Session of the logged-in user =====

/** Returns the saved session {token, userId, email, firstName, role}, or null for guests. */
function getSession() {
    const savedSession = localStorage.getItem(SESSION_KEY);
    return savedSession ? JSON.parse(savedSession) : null;
}

function saveSession(authResponse) {
    localStorage.setItem(SESSION_KEY, JSON.stringify(authResponse));
}

function clearSession() {
    localStorage.removeItem(SESSION_KEY);
}

function isLoggedIn() {
    return getSession() !== null;
}

function hasRole(role) {
    const session = getSession();
    return session !== null && session.role === role;
}

function logout() {
    clearSession();
    window.location.href = 'index.html';
}

// ===== API requests =====

/**
 * Sends a request to the REST API and returns the parsed JSON response.
 * Adds the JWT token when the user is logged in.
 * Throws an Error with a readable message when the server responds with an error.
 */
async function apiRequest(path, options = {}) {
    const headers = { 'Content-Type': 'application/json' };
    const session = getSession();
    if (session) {
        headers.Authorization = `Bearer ${session.token}`;
    }

    const response = await fetch(API_URL + path, { ...options, headers });

    if (response.status === 401 && session) {
        // The token has expired or is no longer valid
        clearSession();
        throw new Error('Your session has expired. Please log in again.');
    }
    if (!response.ok) {
        throw new Error(await readErrorMessage(response));
    }

    // 204 No Content (e.g. after DELETE) has no body
    return response.status === 204 ? null : response.json();
}

/** Builds a readable error message from a Spring Boot error response. */
async function readErrorMessage(response) {
    try {
        const body = await response.json();
        if (body.errors && body.errors.length > 0) {
            return body.errors
                .map(error => `${error.field}: ${error.defaultMessage}`)
                .join('\n');
        }
        return body.message || `Request failed (${response.status})`;
    } catch {
        return `Request failed (${response.status})`;
    }
}

// ===== Page helpers =====

/** Escapes text before inserting it into HTML, so user input cannot inject markup. */
function escapeHtml(text) {
    const element = document.createElement('div');
    element.textContent = text ?? '';
    return element.innerHTML;
}

/** Reads a parameter from the page address, e.g. ?id=5 */
function getQueryParam(name) {
    return new URLSearchParams(window.location.search).get(name);
}

/** Shows a success or error message in the given element. */
function showMessage(element, text, type) {
    element.textContent = text;
    element.className = `message ${type}`;
    element.hidden = false;
}

/** Fills the menu (<nav id="main-nav">) depending on who is logged in. */
function renderNavigation() {
    const nav = document.getElementById('main-nav');
    if (!nav) {
        return;
    }

    const session = getSession();
    const links = ['<a href="index.html">Listings</a>'];

    if (session === null) {
        links.push('<a href="login.html">Log in</a>');
        links.push('<a href="register.html">Register</a>');
    } else {
        if (session.role === 'LANDLORD') {
            links.push('<a href="index.html?mine=1">My listings</a>');
            links.push('<a href="listing-form.html">Add listing</a>');
        }
        links.push(`<span class="nav-user">${escapeHtml(session.firstName)} (${session.role})</span>`);
        links.push('<button type="button" id="logout-button" class="link-button">Log out</button>');
    }

    nav.innerHTML = links.join('');
    document.getElementById('logout-button')?.addEventListener('click', logout);
}

renderNavigation();