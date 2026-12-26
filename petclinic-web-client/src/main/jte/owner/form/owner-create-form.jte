@import java.util.Map
@import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.OwnerWriteModel

@param OwnerWriteModel writeModel
@param Map<String, String> errors
@param String error = ""
@param boolean admin = false
@param org.springframework.security.web.csrf.CsrfToken csrf

@template.layout.main(title = "Create Owner Profile", admin = admin, csrf = csrf, content = @`

    <h2>Create Owner Profile</h2>

    @if(!error.isEmpty())
        <div class="alert alert-danger">${error}</div>
    @endif

    <form action="/owners/new" class="form-horizontal" id="add-owner-form" method="post">
        @template.owner.form.owner-fields(writeModel =  writeModel, errors = errors)

        @template.form-buttons(
        submitLabel = "Add Owner",
        cancelUrl = "/auth",
        csrf = csrf
        )
    </form>

`)