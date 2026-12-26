@param java.util.List<dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.vet.VetReadModel> vets
@param boolean admin = false
@param org.springframework.security.web.csrf.CsrfToken csrf

@template.layout.main(title = "Veterinarians", admin = admin, csrf = csrf, content = @`

    <h2>Veterinarians</h2>

    <table class="table table-striped">
        <thead>
        <tr>
            <th>Name</th>
            <th>Specialty</th>
        </tr>
        </thead>
        @for(var vet : vets)
            <tr>
                <td>${vet.firstName()} ${vet.lastName()}</td>
                <td>${vet.specialty()}</td>
            </tr>
        @endfor
    </table>

`)