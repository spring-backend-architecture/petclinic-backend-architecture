SELECT jsonb_build_object(
               'petId',          p.id,
               'petName',        p.name,
               'birthDate',      p.birth_date,
               'type',           p.type,
               'ownerId',        o.id,
               'ownerFirstName', o.first_name,
               'ownerLastName',  o.last_name,
               'visits',         COALESCE(visits.data, '[]'::jsonb)
       ) AS form_json

FROM pets p

         JOIN owners o ON o.id = p.owner_id

         LEFT JOIN LATERAL (
    SELECT jsonb_agg(
                   jsonb_build_object(
                           'id',           v.id,
                           'startsAt',     v.starts_at,
                           'description',  v.description,
                           'vetFirstName', vt.first_name,
                           'vetLastName',  vt.last_name
                   )
                       ORDER BY v.starts_at
           ) AS data

    FROM visits v
             JOIN vets vt ON vt.id = v.vet_id
    WHERE v.pet_id = p.id
        ) visits ON true

WHERE p.id = ?
  AND p.owner_id = ?