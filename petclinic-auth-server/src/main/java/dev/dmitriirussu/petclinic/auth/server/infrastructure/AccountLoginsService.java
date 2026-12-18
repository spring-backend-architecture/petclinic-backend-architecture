package dev.dmitriirussu.petclinic.auth.server.infrastructure;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.result.AddLoginResult;
import dev.dmitriirussu.petclinic.auth.server.infrastructure.result.RemoveLoginResult;
import dev.dmitriirussu.petclinic.auth.server.infrastructure.support.Logins;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountLoginsService {

    private final JdbcClient jdbc;

    public List<String> logins(String userId) {
        return jdbc.sql("select login from logins where user_id = :userId order by login")
                .param("userId", userId)
                .query(String.class)
                .list();
    }

    public AddLoginResult add(String userId, String login) {
        try {
            jdbc.sql("insert into logins (login, user_id) values (:login, :userId)")
                    .param("login", Logins.normalize(login))
                    .param("userId", userId)
                    .update();
            return AddLoginResult.OK;
        } catch (DuplicateKeyException e) {
            return AddLoginResult.TAKEN;
        }
    }

    /*The last login cannot be removed, otherwise the account becomes unreachable.
    The account row is locked first, so concurrent removals for the same account run one
    after another and the second one sees the updated count. A single statement is not
    enough: under READ COMMITTED two transactions could both see two logins
    and each delete a different one, leaving the account without logins.
    userId comes from the session, never from the form.*/
    @Transactional
    public RemoveLoginResult remove(String userId, String login) {
        // Lock only: the result is not needed. The row is held until the transaction ends.
        jdbc.sql("select username from users where username = :userId for update")
                .param("userId", userId)
                .query(String.class)
                .optional();

        String normalized = Logins.normalize(login);
        int deleted = jdbc.sql("""
                        delete from logins
                        where login = :login and user_id = :userId
                          and (select count(*) from logins where user_id = :userId) > 1
                        """)
                .param("login", normalized)
                .param("userId", userId)
                .update();
        if (deleted > 0) {
            return RemoveLoginResult.OK;
        }
        Integer exists = jdbc.sql("select count(*) from logins where login = :login and user_id = :userId")
                .param("login", normalized)
                .param("userId", userId)
                .query(Integer.class)
                .single();
        return exists == 0 ? RemoveLoginResult.NOT_FOUND : RemoveLoginResult.LAST_LOGIN;
    }
}