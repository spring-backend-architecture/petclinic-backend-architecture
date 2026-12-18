SELECT COALESCE(
               jsonb_agg(
                       jsonb_build_object(
                               'id',         id,
                               'firstName',  first_name,
                               'lastName',   last_name,
                               'specialty',  specialty
                       )
                           ORDER BY last_name, first_name
               ),
               '[]'::jsonb
       )::text AS vets_json

FROM vets