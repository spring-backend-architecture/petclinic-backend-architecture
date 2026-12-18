
@import dev.dmitriirussu.petclinic.auth.server.infrastructure.form.RegistrationForm
@import org.springframework.security.web.csrf.CsrfToken
@import java.util.Map
@param RegistrationForm form
@param CsrfToken csrf
@param String error = null
@param java.util.Map<String, String> errors = java.util.Map.of()
<!DOCTYPE html>
<html lang="en" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sign up</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-body-tertiary">
<main class="d-flex min-vh-100 align-items-center justify-content-center">
    <div class="card shadow-sm" style="width: 22rem;">
        <div class="card-body p-4">
            <h1 class="h4 mb-3 text-center">Sign up</h1>
            @if(error != null)
                <div class="alert alert-danger">${error}</div>
            @endif
            <form action="/register" method="post">
                <input type="hidden" name="${csrf.getParameterName()}" value="${csrf.getToken()}"/>
                <div class="mb-3">
                    <label class="form-label" for="phone">Phone</label>
                    <input class="form-control ${errors.containsKey("phone") ? "is-invalid" : ""}"
                           id="phone" type="text" name="phone"
                           autocomplete="username" autofocus value="${form.phone()}"/>
                    <div class="invalid-feedback">${errors.get("phone")}</div> <%-- CHANGED --%>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="password">Password</label>
                    <input class="form-control ${errors.containsKey("password") ? "is-invalid" : ""}"
                           id="password" type="password" name="password" autocomplete="new-password"/>
                    <div class="invalid-feedback">${errors.get("password")}</div> <%-- CHANGED --%>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="confirmPassword">Repeat password</label>
                    <input class="form-control ${errors.containsKey("confirmPassword") ? "is-invalid" : ""}"
                           id="confirmPassword" type="password" name="confirmPassword" autocomplete="new-password"/>
                    <div class="invalid-feedback">${errors.get("confirmPassword")}</div> <%-- CHANGED --%>
                </div>
                <button class="btn btn-primary w-100" type="submit">Sign up</button>
            </form>
            <a class="btn btn-link w-100 mt-2" href="/login">Already have an account? Sign in</a>
        </div>
    </div>
</main>
</body>
</html>