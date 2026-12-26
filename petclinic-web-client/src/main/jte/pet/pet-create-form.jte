@import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.PetWriteModel
@import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.PetCreateReadModel

@param String ownerPath
@param String petPath
@param PetCreateReadModel createModel
@param PetWriteModel writeModel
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
        ownerFirstName = createModel.firstName(),
        ownerLastName = createModel.lastName(),
        petTypes = createModel.types(),
        writeModel = writeModel,
        errors = errors
        )

        @template.form-buttons(
        submitLabel = "Add Pet",
        cancelUrl = ownerPath,
        csrf = csrf
        )

    </form>

`)