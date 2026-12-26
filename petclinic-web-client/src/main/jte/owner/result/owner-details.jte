@import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph.OwnerReadModel

@param OwnerReadModel owner
@param String message = ""
@param String ownerPath
@param String petPath
@param boolean admin = false
@param org.springframework.security.web.csrf.CsrfToken csrf

@template.layout.main(title = "Owner Information", admin = admin, csrf = csrf, content = @`

    @if(admin)
        <a class="btn btn-link ps-0" href="/owners/find">← Back to owners</a>
    @endif

    <h2>Owner Information</h2>

    @if(!message.isEmpty())
        <div class="alert alert-success" id="success-message">
            <span>${message}</span>
        </div>
    @endif

    <table class="table table-striped">
        <tr>
            <th>Name</th>
            <td><b>${owner.firstName()} ${owner.lastName()}</b></td>
        </tr>
        <tr>
            <th>Address</th>
            <td>${owner.street()}</td>
        </tr>
        <tr>
            <th>City</th>
            <td>${owner.city()}</td>
        </tr>
        <tr>
            <th>Telephone</th>
            <td>${owner.telephone()}</td>
        </tr>
    </table>

    <a href="${ownerPath}/edit" class="btn btn-primary">
        Edit Owner
    </a>

    <a href="${petPath}/new" class="btn btn-primary">
        Add New Pet
    </a>

    <br/><br/><br/>

    <h2>Pets and Visits</h2>

    <table class="table table-striped" style="width: 100%; table-layout: fixed;">
        <colgroup>
            <col style="width: 35%">
            <col style="width: 65%">
        </colgroup>

        @for(var pet : owner.pets())
            <tr>
                <td valign="top" style="padding-right: 25px;">
                    <dl class="dl-horizontal">
                        <dt>Name</dt>
                        <dd>${pet.name()}</dd>

                        <dt>Birth Date</dt>
                        <dd>${pet.birthDate().toString()}</dd>

                        <dt>Type</dt>
                        <dd>${pet.type()}</dd>
                    </dl>
                </td>

                <td valign="top" style="padding-left: 20px;">

                    <table class="table-condensed"
                           style="width: 100%; table-layout: fixed;">

                        <colgroup>
                            <col style="width: 25%">
                            <col style="width: 27%">
                            <col style="width: 48%">
                        </colgroup>

                        <thead>
                        <tr>
                            <th>Time</th>
                            <th>Vet</th>
                            <th>Description</th>
                        </tr>
                        </thead>

                        <tbody>
                        @for(var visit : pet.visits())
                            <tr>
                                <td style="white-space: nowrap; padding-left: 0;">
                                    <span style="margin-right: 8px;">
                                        ${visit.startsAt().toLocalDate().toString()}
                                    </span>
                                    ${visit.startsAt().toLocalTime().toString()}
                                </td>

                                <td>
                                    ${visit.vetFirstName()}
                                    ${visit.vetLastName()}
                                </td>

                                <td style="white-space: normal;">
                                    ${visit.description()}
                                </td>
                            </tr>
                        @endfor

                        <tr>
                            <td>
                                <a href="${petPath}/${pet.id().toString()}/edit">
                                    Edit Pet
                                </a>
                            </td>
                            <td></td>
                            <td>
                                <a href="${ownerPath}/pets/${pet.id().toString()}/visits/vets">
                                    Add Visit
                                </a>
                            </td>
                        </tr>
                        </tbody>

                    </table>
                </td>
            </tr>
        @endfor
    </table>

    <script>
        function hideMessages() {
            setTimeout(function () {
                var msg = document.getElementById("success-message");
                if (msg) msg.style.display = "none";
            }, 3000);
        }
        hideMessages();
    </script>

`)

