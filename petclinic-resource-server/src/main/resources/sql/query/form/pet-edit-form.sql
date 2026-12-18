SELECT jsonb_build_object(
               'id',        p.id,
               'name',      p.name,
               'birthDate', p.birth_date,
               'type',      p.type,
               'ownerId',   o.id,
               'firstName', o.first_name,
               'lastName',  o.last_name,
               'types',  COALESCE(
                       (SELECT jsonb_agg(pt.name ORDER BY pt.name)
                        FROM pet_types pt),
                       '[]'::jsonb
                            )
       ) AS form_json

FROM pets p
         JOIN owners o ON o.id = p.owner_id

WHERE p.id = ?
  AND p.owner_id = ?