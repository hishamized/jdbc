document
    .getElementById("signupForm")
    .addEventListener("submit", async function(e) {

        e.preventDefault();

        const formData =
            new URLSearchParams(
                new FormData(this)
            );

        const response =
            await fetch(
                "http://localhost:8080/signup",
                {
                    method: "POST",
                    body: formData
                }
            );

        const result =
            await response.json();

        if (result.success) {

            alert("Registration successful");

            window.location.href =
                "login.html";

        } else {

            alert("Registration failed");
        }
    });