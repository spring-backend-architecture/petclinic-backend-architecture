package dev.dmitriirussu.petclinic.resource;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PetclinicResourceApplication {
	public static void main(String[] args) {
		SpringApplication.run(PetclinicResourceApplication.class, args);
	}
}

/*## Design decisions

A small CRUD service: one database, no data processing in Java.

		- No service layer or DAO interfaces: there is nothing to orchestrate and only one implementation.
- Read models are built as JSON in PostgreSQL: one query, no mapping. The trade-off is no static types for responses.
- PostgreSQL only: switching databases is out of scope.

Revisit these if business logic appears in Java or a second data source is added.
*/
//Constraint violations are classified by SQLState and constraint name; tests fail if the schema and the policy drift apart.

/*Нет, достаточно. Набор закрывает доступ, бизнес-правила, форму JSON, ошибки и неутечку деталей. Дальше пошли бы тесты на каждое поле валидации и геттеры, а это шум.

Класс	Что доказывает
SecurityTest	401, 403, роли из claim
ResourceApiTest	чужой питомец, двойная запись, сохранение, форма ответов
IntegrityHandlingTest	политика совпадает со схемой, 409 и 422 понятны пользователю
DbFailureTest	500 без деталей
VisitRequestTest	сетка слотов*/

/* «Приложение пишет логи в stdout с traceId.
Сбор и хранение решаются на уровне инфраструктуры, без изменения кода».
Для JSON-логов (ECS) запустите приложение с профилем prod.
*/
