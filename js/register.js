const form = document.getElementById("registerForm");
const message = document.getElementById("message");

form.addEventListener("submit", function (event) {
const password = document.getElementById("password").value;
const confirmPassword =
document.getElementById("confirmPassword").value;

if (password !== confirmPassword) {
    event.preventDefault();
    message.textContent = "Passwords do not match.";
    return;
}

message.textContent = "";


});
