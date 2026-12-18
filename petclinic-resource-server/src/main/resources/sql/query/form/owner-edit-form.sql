SELECT jsonb_build_object(
               'id',        id,
               'firstName', first_name,
               'lastName',  last_name,
               'street',    street,
               'city',      city,
               'telephone', telephone
       )::text AS form_json
FROM owners
WHERE id = ?