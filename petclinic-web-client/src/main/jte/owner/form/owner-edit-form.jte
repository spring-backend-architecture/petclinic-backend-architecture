@import java.util.Map
@import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.OwnerWriteModel

@param OwnerWriteModel writeModel
@param String ownerPath
@param Map<String, String> errors
@param boolean admin = false
@param org.springframework.security.web.csrf.CsrfToken csrf

@template.layout.main(title = "Edit Owner", admin = admin, csrf = csrf, content = @`

    <h2>Edit Owner</h2>

    <form action="${ownerPath}/edit" class="form-horizontal" id="add-owner-form" method="post">

        @template.owner.form.owner-fields(writeModel = writeModel, errors = errors)

        @template.form-buttons(
        submitLabel = "Update Owner",
        cancelUrl = ownerPath,
        csrf = csrf
        )

    </form>

`)