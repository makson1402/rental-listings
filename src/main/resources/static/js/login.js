// Login page: obtains a JWT token and saves the session in the browser.

const loginForm = document.getElementById('login-form');
const messageBox = document.getElementById('message');

loginForm.addEventListener('submit', async event => {
    event.preventDefault();
    clearSession(); // never send an old token with a login request

    try {
        const session = await apiRequest('/auth/login', {
            method: 'POST',
            body: JSON.stringify({
                email: loginForm.elements.email.value.trim(),
                password: loginForm.elements.password.value
            })
        });
        saveSession(session);
        window.location.href = getPageAfterLogin();
    } catch (error) {
        showMessage(messageBox, error.message, 'error');
    }
});

/** Returns the page to open after logging in, e.g. ?next=listing-form.html. Only local pages are allowed. */
function getPageAfterLogin() {
    const nextPage = getQueryParam('next');
    return nextPage && /^[a-z-]+\.html$/.test(nextPage) ? nextPage : 'index.html';
}