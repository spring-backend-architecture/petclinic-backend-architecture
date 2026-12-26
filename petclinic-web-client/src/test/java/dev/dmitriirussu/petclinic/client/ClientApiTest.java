package dev.dmitriirussu.petclinic.client;

import dev.dmitriirussu.petclinic.client.infrastructure.OwnerClient;
import dev.dmitriirussu.petclinic.client.infrastructure.PetClient;
import dev.dmitriirussu.petclinic.client.infrastructure.VetClient;
import dev.dmitriirussu.petclinic.client.infrastructure.VisitClient;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.vet.VetReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.OwnerWriteModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.PetWriteModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.VisitWriteModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.springframework.http.HttpMethod.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

// The contract with the resource server: method, URL and JSON
class ClientApiTest {

    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final String OWNERS = "/api/1/owners";
    private static final String OWNER = OWNERS + "/" + ID;

    @ParameterizedTest(name = "{0} {1}")
    @MethodSource("calls")
    void callsExpectedEndpoint(HttpMethod httpMethod, String path, Consumer<RestClient> call) {
        var builder = RestClient.builder().baseUrl("http://rs");
        var server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://rs" + path))
                .andExpect(method(httpMethod))
                .andRespond(withSuccess());

        call.accept(builder.build());

        server.verify();
    }

    static Stream<Arguments> calls() {
        var owner = new OwnerWriteModel("John", "Doe", "Main St. 1", "Madison", "0000000099");
        var pet = new PetWriteModel("Rex", LocalDate.of(2020, 1, 1), "dog");
        var visit = new VisitWriteModel(1, LocalDateTime.of(2030, 1, 1, 10, 0), "checkup");
        var date = LocalDate.of(2030, 1, 1);

        return Stream.of(
                call(GET, OWNER, r -> new OwnerClient(r).find(ID)),
                call(GET, OWNER + "/edit", r -> new OwnerClient(r).findEditModel(ID)),
                call(GET, OWNERS + "/search?lastNamePrefix=dav&page=2", r -> new OwnerClient(r).search("dav", 2)),
                call(GET, OWNERS + "/search?page=1", r -> new OwnerClient(r).search("", 1)),
                call(POST, OWNERS, r -> new OwnerClient(r).create(owner)),
                call(PUT, OWNER, r -> new OwnerClient(r).update(ID, owner)),

                call(GET, OWNER + "/pets/new", r -> new PetClient(r).findCreateModel(ID)),
                call(GET, OWNER + "/pets/1/edit", r -> new PetClient(r).findEditModel(ID, 1)),
                call(POST, OWNER + "/pets", r -> new PetClient(r).create(ID, pet)),
                call(PUT, OWNER + "/pets/1", r -> new PetClient(r).update(ID, 1, pet)),

                call(GET, OWNER + "/pets/1/visits/new", r -> new VisitClient(r).findCreateModel(ID, 1)),
                call(POST, OWNER + "/pets/1/visits", r -> new VisitClient(r).create(ID, 1, visit)),

                call(GET, "/api/1/vets", r -> new VetClient(r).findAll()),
                call(GET, "/api/1/vets/1", r -> new VetClient(r).findById(1)),
                call(GET, "/api/1/vets/1/slots?date=2030-01-01", r -> new VetClient(r).findSlots(1, date))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("bodies")
    void sendsExpectedJson(String path, String json, Consumer<RestClient> call) {
        var builder = RestClient.builder().baseUrl("http://rs");
        var server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://rs" + path))
                .andExpect(content().json(json))
                .andRespond(withSuccess());

        call.accept(builder.build());

        server.verify();
    }

    static Stream<Arguments> bodies() {
        var owner = new OwnerWriteModel("John", "Doe", "Main St. 1", "Madison", "0000000099");
        var pet = new PetWriteModel("Rex", LocalDate.of(2020, 1, 1), "dog");
        var visit = new VisitWriteModel(1, LocalDateTime.of(2030, 1, 1, 10, 0), "checkup");

        var ownerJson = """
                {"firstName": "John", "lastName": "Doe", "street": "Main St. 1",
                 "city": "Madison", "telephone": "0000000099"}
                """;
        var petJson = """
                {"name": "Rex", "birthDate": "2020-01-01", "type": "dog"}
                """;
        var visitJson = """
                {"vetId": 1, "startsAt": "2030-01-01T10:00:00", "description": "checkup"}
                """;

        return Stream.of(
                body(OWNERS, ownerJson, r -> new OwnerClient(r).create(owner)),
                body(OWNER, ownerJson, r -> new OwnerClient(r).update(ID, owner)),
                body(OWNER + "/pets", petJson, r -> new PetClient(r).create(ID, pet)),
                body(OWNER + "/pets/1", petJson, r -> new PetClient(r).update(ID, 1, pet)),
                body(OWNER + "/pets/1/visits", visitJson, r -> new VisitClient(r).create(ID, 1, visit))
        );
    }

    @Test
    void readsNestedOwner() {
        var owner = new OwnerClient(respondingWith("""
                {"id": "00000000-0000-0000-0000-000000000001", "firstName": "George",
                 "lastName": "Franklin", "street": "Main St. 1", "city": "Madison",
                 "telephone": "6085551023",
                 "pets": [{"id": 1, "name": "Leo", "birthDate": "2020-01-01", "type": "cat",
                           "visits": [{"id": 1, "startsAt": "2030-01-01T10:00:00", "description": "checkup",
                                       "vetFirstName": "James", "vetLastName": "Carter"}]}]}
                """)).find(ID);

        assertThat(owner.id()).isEqualTo(ID);
        assertThat(owner.pets().getFirst().visits().getFirst().startsAt())
                .isEqualTo(LocalDateTime.of(2030, 1, 1, 10, 0));
    }

    @Test
    void readsPageOfOwners() {
        var page = new OwnerClient(respondingWith("""
                {"content": [{"id": "00000000-0000-0000-0000-000000000001", "firstName": "George",
                              "lastName": "Franklin", "street": "Main St. 1", "city": "Madison",
                              "telephone": "6085551023", "petNames": ["Leo"]}],
                 "page": {"size": 5, "number": 0, "totalElements": 6, "totalPages": 2}}
                """)).search("", 1);

        assertThat(page.content().getFirst().petNames()).containsExactly("Leo");
        assertThat(page.totalPages()).isEqualTo(2);
    }

    @Test
    void readsVisitForm() {
        var createModel = new VisitClient(respondingWith("""
                {"petId": 1, "petName": "Leo", "birthDate": "2020-01-01", "type": "cat",
                 "ownerId": "00000000-0000-0000-0000-000000000001",
                 "ownerFirstName": "George", "ownerLastName": "Franklin", "visits": []}
                """)).findCreateModel(ID, 1); // CHANGED: method name

        assertThat(createModel.petName()).isEqualTo("Leo");
        assertThat(createModel.birthDate()).isEqualTo(LocalDate.of(2020, 1, 1));
    }

    @Test
    void readsListOfVets() {
        var vets = new VetClient(respondingWith("""
                [{"id": 1, "firstName": "James", "lastName": "Carter", "specialty": "radiology"}]
                """)).findAll();

        assertThat(vets).containsExactly(new VetReadModel(1, "James", "Carter", "radiology"));
    }

    @Test
    void readsSlots() {
        var slots = new VetClient(respondingWith("""
                [{"startsAt": "2030-01-01T10:00:00", "free": true}]
                """)).findSlots(1, LocalDate.of(2030, 1, 1));

        assertThat(slots).extracting("startsAt", "free")
                .containsExactly(tuple(LocalDateTime.of(2030, 1, 1, 10, 0), true));
    }

    private static RestClient respondingWith(String json) {
        var builder = RestClient.builder().baseUrl("http://rs");
        MockRestServiceServer.bindTo(builder).build()
                .expect(method(GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
        return builder.build();
    }

    private static Arguments body(String path, String json, Consumer<RestClient> call) {
        return arguments(path, json, call);
    }

    private static Arguments call(HttpMethod method, String path, Consumer<RestClient> call) {
        return arguments(method, path, call);
    }
}