
const params = new URLSearchParams(window.location.search);
const error = params.get("error");

const message = document.getElementById("message");

if (error === "empty") {
    message.textContent = "Please enter your username and password.";
} else if (error === "invalid") {
    message.textContent = "Invalid username or password.";
}

