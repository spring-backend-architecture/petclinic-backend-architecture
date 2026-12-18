SELECT jsonb_build_object(
               'ownerId',   o.id,
               'firstName', o.first_name,
               'lastName',  o.last_name,
               'types',  COALESCE(
                       (SELECT jsonb_agg(pt.name ORDER BY pt.name)
                        FROM pet_types pt),
                       '[]'::jsonb
                            )
       ) AS form_json

FROM owners o
WHERE o.id = ?