@param java.util.List<dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.vet.VetReadModel> vets
@param String ownerPath
@param Integer petId
@param boolean admin = false
@param org.springframework.security.web.csrf.CsrfToken csrf

@template.layout.main(title = "Choose Vet", admin = admin, csrf = csrf, content = @`

    <h2>Choose a Veterinarian</h2>

    <table class="table table-striped">
        <thead>
        <tr>
            <th>Name</th>
            <th>Specialty</th>
            <th></th>
        </tr>
        </thead>
        @for(var vet : vets)
            <tr>
                <td>${vet.firstName()} ${vet.lastName()}</td>
                <td>${vet.specialty()}</td>
                <td>
                    <a class="btn btn-primary btn-sm"
                       href="${ownerPath}/pets/${petId.toString()}/visits/new?vetId=${vet.id().toString()}">Select</a>
                </td>
            </tr>
        @endfor
    </table>

    <a class="btn btn-link ps-0" href="${ownerPath}">Cancel</a>

`)