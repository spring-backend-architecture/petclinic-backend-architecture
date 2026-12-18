
@import dev.dmitriirussu.petclinic.client.presentation.request.PetRequest
@import dev.dmitriirussu.petclinic.client.infrastructure.view.pet.PetCreateView

@param String ownerPath
@param String petPath
@param PetCreateView petCreateView
@param PetRequest petRequest
@param java.util.Map<String, String> errors
@param String error = ""
@param boolean admin = false
@param org.springframework.security.web.csrf.CsrfToken csrf

@template.layout.main(title = "New Pet", admin = admin, csrf = csrf, content = @`

    <h2>New Pet</h2>

    @if(!error.isEmpty())
        <div class="alert alert-danger">${error}</div>
    @endif

    <form action="${petPath}" class="form-horizontal" method="post">

        @template.pet.pet-fields(
        ownerFirstName = petCreateView.firstName(),
        ownerLastName = petCreateView.lastName(),
        petTypes = petCreateView.types(),
        petRequest = petRequest,
        errors = errors
        )

        @template.form-buttons(
        submitLabel = "Add Pet",
        cancelUrl = ownerPath,
        csrf = csrf
        )

    </form>

`)