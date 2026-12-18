SELECT jsonb_build_object(
               'id',         id,
               'firstName',  first_name,
               'lastName',   last_name,
               'specialty',  specialty
       ) AS vet_json

FROM vets
WHERE id = ?