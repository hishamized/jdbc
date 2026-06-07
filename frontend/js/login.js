document
    .getElementById("loginForm")
    .addEventListener("submit", async function(e) {

        e.preventDefault();

        const formData =
            new URLSearchParams(
                new FormData(this)
            );

        const response =
            await fetch(
                "http://localhost:8080/login",
                {
                    method: "POST",
                    body: formData
                }
            );

        const result =
            await response.json();

        if (result.success) {

            window.location.href =
                "dashboard.html";

        } else {

            alert("Invalid username or password");
        }
    });