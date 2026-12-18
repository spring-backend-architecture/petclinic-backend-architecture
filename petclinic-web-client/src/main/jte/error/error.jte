@param int status = 500
@param String message = "Service error"
@param boolean admin = false
@param org.springframework.security.web.csrf.CsrfToken csrf = null

@template.layout.main(title = "Error", admin = admin, csrf = csrf, content = @`
    <h2>${status}</h2>
    <p>${message}</p>
`)