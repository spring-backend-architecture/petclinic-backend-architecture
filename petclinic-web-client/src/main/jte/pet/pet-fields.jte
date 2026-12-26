@import java.util.Map
@import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.PetWriteModel

@param String ownerFirstName
@param String ownerLastName
@param java.util.List<String> petTypes
@param PetWriteModel writeModel
@param Map<String, String> errors

<div class="form-group has-feedback">

    <div class="form-group">
        <label class="col-sm-2 control-label">Owner</label>
        <div class="col-sm-10">
            <span>${ownerFirstName} ${ownerLastName}</span>
        </div>
    </div>

    <div class="form-group">
        <label class="col-sm-2 control-label">Name</label>
        <div class="col-sm-10">
            <input class="form-control" type="text" name="name" value="${writeModel.name()}"/>
            @if(errors.containsKey("name"))
                <span class="text-danger">${errors.get("name")}</span>
            @endif
        </div>
    </div>

    <div class="form-group">
        <label class="col-sm-2 control-label">Birth Date</label>
        <div class="col-sm-10">
            <input class="form-control" type="date" name="birthDate"
                   max="${java.time.LocalDate.now().toString()}"
                   value="${writeModel.birthDate() == null ? ""
                    : writeModel.birthDate().toString()}"/>
            @if(errors.containsKey("birthDate"))
                <span class="text-danger">${errors.get("birthDate")}</span>
            @endif
        </div>
    </div>

    <div class="form-group">
        <label class="col-sm-2 control-label">Type</label>
        <div class="col-sm-10">
            <select class="form-control" name="type">
                @for(var t : petTypes)
                    @if(t.equals(writeModel.type()))
                        <option value="${t}" selected>${t}</option>
                    @else
                        <option value="${t}">${t}</option>
                    @endif
                @endfor
            </select>
            @if(errors.containsKey("type"))
                <span class="text-danger">${errors.get("type")}</span>
            @endif
        </div>
    </div>

</div>