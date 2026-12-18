SELECT jsonb_build_object(
               'id',          o.id,
               'firstName',   o.first_name,
               'lastName',    o.last_name,
               'street',      o.street,
               'city',        o.city,
               'telephone',   o.telephone,
               'pets',        COALESCE(pets.data, '[]'::jsonb)
       ) AS owner_json

FROM owners o

         LEFT JOIN LATERAL (
    SELECT jsonb_agg(
                   jsonb_build_object(
                           'id',        p.id,
                           'name',      p.name,
                           'birthDate', p.birth_date,
                           'type',      p.type,
                           'visits',    COALESCE(visits.data, '[]'::jsonb)
                   )
                       ORDER BY p.id
           ) AS data

    FROM pets p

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

    WHERE p.owner_id = o.id
        ) pets ON true

WHERE o.id = ?