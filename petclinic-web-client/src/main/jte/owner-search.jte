@param String error = ""
@param String lastName = ""
@param boolean admin = false
@param org.springframework.security.web.csrf.CsrfToken csrf

@template.layout.main(title = "Find Owners", admin = admin, csrf = csrf, content = @`

    <h2>Find Owners</h2>

    <form action="/owners/search" method="get" class="form-horizontal" id="search-owner-form">
        <div class="form-group">
            <div class="control-group">
                <label class="col-sm-2 control-label">Last name</label>
                <div class="col-sm-10">
                    <input class="form-control" type="text" name="lastName" size="30" maxlength="80" value="${lastName}"/>
                    @if(!error.isEmpty())
                        <p class="text-danger">${error}</p>
                    @endif
                </div>
            </div>
        </div>
        <div class="form-group">
            <div class="col-sm-offset-2 col-sm-10 d-flex gap-2">
                <button type="submit" class="btn btn-primary text-decoration-underline">Find Owner</button>
            </div>
        </div>
    </form>

`)