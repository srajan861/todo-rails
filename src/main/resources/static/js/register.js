document.getElementById('registerForm').addEventListener('submit', function(e) {
    const password = document.getElementById('password').value;
    const confirm = document.getElementById('confirmPassword').value;
    const error = document.getElementById('pwError');

    if (password.length < 6) {
        e.preventDefault();
        error.textContent = 'Password must be at least 6 characters.';
        return;
    }
    if (password !== confirm) {
        e.preventDefault();
        error.textContent = 'Passwords do not match.';
        return;
    }
    error.textContent = '';
});