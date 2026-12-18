
@import dev.dmitriirussu.petclinic.client.presentation.request.PetRequest
@import dev.dmitriirussu.petclinic.client.infrastructure.view.pet.PetEditView

@param String ownerPath
@param String petPath
@param Integer petId
@param PetEditView petEditView
@param PetRequest petRequest
@param java.util.Map<String, String> errors
@param String error = ""
@param boolean admin = false
@param org.springframework.security.web.csrf.CsrfToken csrf

@template.layout.main(title = "Edit Pet", admin = admin, csrf = csrf, content = @`

    <h2>Edit Pet</h2>

    @if(!error.isEmpty())
        <div class="alert alert-danger">${error}</div>
    @endif

    <form action="${petPath}/${petId.toString()}/edit"
          class="form-horizontal"
          method="post">

        @template.pet.pet-fields(
        ownerFirstName = petEditView.firstName(),
        ownerLastName = petEditView.lastName(),
        petTypes = petEditView.types(),
        petRequest = petRequest,
        errors = errors
        )

        @template.form-buttons(
        submitLabel = "Update Pet",
        cancelUrl = ownerPath,
        csrf = csrf
        )

    </form>

`)