
@param dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.VisitCreateReadModel createModel
@param dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.vet.VetReadModel vet
@param dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.VisitWriteModel writeModel
@param String ownerPath
@param Integer petId
@param java.time.LocalDate date = null
@param java.util.List<dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.SlotCreateReadModel> slots = java.util.List.of()
@param boolean hasFree = false
@param java.util.Map<String, String> errors = java.util.Map.of()
@param String error = ""
@param boolean admin = false
@param org.springframework.security.web.csrf.CsrfToken csrf

!{var visitsPath = ownerPath + "/pets/" + petId + "/visits";}

@template.layout.main(title = "New Visit", admin = admin, csrf = csrf, content = @`

    <h2>New Visit</h2>

    @if(!error.isEmpty())
        <div class="alert alert-danger">${error}</div>
    @endif

    <b>Pet</b>
    <table class="table table-striped">
        <thead>
        <tr>
            <th>Name</th>
            <th>Birth Date</th>
            <th>Type</th>
            <th>Owner</th>
        </tr>
        </thead>
        <tr>
            <td>${createModel.petName()}</td>
            <td>${createModel.birthDate().toString()}</td>
            <td>${createModel.type()}</td>
            <td>${createModel.ownerFirstName()} ${createModel.ownerLastName()}</td>
        </tr>
    </table>

    <p>
        <b>Veterinarian:</b> ${vet.firstName()} ${vet.lastName()} (${vet.specialty()})
        <a href="${visitsPath}/vets">change</a>
    </p>

    <form method="get"
          action="${visitsPath}/new"
          class="row g-2 mb-3 align-items-center">
        <input type="hidden" name="vetId" value="${vet.id().toString()}"/>
        <div class="col-auto">
            <input class="form-control" type="date" name="date" required
                   min="${java.time.LocalDate.now().toString()}"
                   value="${date == null ? "" : date.toString()}"
                   style="position: relative; top: 6px;"/>
        </div>
        <div class="col-auto">
            <button class="btn btn-primary" type="submit">Show time</button>
        </div>
    </form>

    @if(date != null)
        @if(!hasFree)
            <div class="alert alert-warning">No free time on this date</div>
        @else
            <form action="${visitsPath}" class="form-horizontal" method="post">

                <input type="hidden" name="vetId" value="${vet.id().toString()}"/>

                <div class="form-group">
                    <label class="col-sm-2 control-label">Time</label>
                    <div class="col-sm-10">
                        <select class="form-select" name="startsAt" required>
                            @for(var s : slots)
                                <option value="${s.startsAt().toString()}" disabled="${!s.free()}">${s.startsAt().toLocalTime().toString()}${s.free() ? "" : " (busy)"}</option>
                            @endfor
                        </select>
                        @if(errors.containsKey("startsAt"))
                            <span class="text-danger">${errors.get("startsAt")}</span>
                        @endif
                    </div>
                </div>

                <div class="form-group">
                    <label class="col-sm-2 control-label">Description</label>
                    <div class="col-sm-10">
                        <input class="form-control" type="text" name="description"
                               value="${writeModel.description()}"/>
                        @if(errors.containsKey("description"))
                            <span class="text-danger">${errors.get("description")}</span>
                        @endif
                    </div>
                </div>

                @template.form-buttons(
                submitLabel = "Add Visit",
                cancelUrl = ownerPath,
                csrf = csrf
                )
            </form>
        @endif
    @endif

    <br/>

    <b>Previous Visits</b>
    <table class="table table-striped">
        <tr>
            <th>Time</th>
            <th>Vet</th>
            <th>Description</th>
        </tr>
        @for(var visit : createModel.visits())
            <tr>
                <td>${visit.startsAt().toLocalDate().toString()} ${visit.startsAt().toLocalTime().toString()}</td>
                <td>${visit.vetFirstName()} ${visit.vetLastName()}</td>
                <td>${visit.description()}</td>
            </tr>
        @endfor
    </table>

`)