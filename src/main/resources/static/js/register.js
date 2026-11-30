// Registration page: creates a USER or LANDLORD account and logs the new user in.

const registerForm = document.getElementById('register-form');
const messageBox = document.getElementById('message');

registerForm.addEventListener('submit', async event => {
    event.preventDefault();
    clearSession(); // never send an old token with a registration request

    const newUser = {
        firstName: registerForm.elements.firstName.value.trim(),
        lastName: registerForm.elements.lastName.value.trim(),
        email: registerForm.elements.email.value.trim(),
        phone: registerForm.elements.phone.value.trim(),
        password: registerForm.elements.password.value,
        role: registerForm.elements.role.value
    };

    try {
        const session = await apiRequest('/auth/register', {
            method: 'POST',
            body: JSON.stringify(newUser)
        });
        saveSession(session);
        window.location.href = 'index.html';
    } catch (error) {
        showMessage(messageBox, error.message, 'error');
    }
});