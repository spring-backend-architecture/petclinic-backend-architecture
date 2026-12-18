@param String submitLabel
@param String cancelUrl
@param org.springframework.security.web.csrf.CsrfToken csrf

<input type="hidden" name="${csrf.getParameterName()}" value="${csrf.getToken()}"/>

<div class="form-group">
    <div class="col-sm-offset-2 col-sm-10 d-flex gap-2">
        <button class="btn btn-primary text-decoration-underline"
                type="submit">${submitLabel}</button>
        <a class="btn btn-primary" href="${cancelUrl}">Cancel</a>
    </div>
</div>