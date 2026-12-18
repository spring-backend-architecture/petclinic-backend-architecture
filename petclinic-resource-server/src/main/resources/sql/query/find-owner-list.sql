WITH filtered AS (
    SELECT o.*
    FROM owners o
    WHERE (
              CAST(:lastNamePrefix AS text) IS NULL
                  OR LOWER(o.last_name) LIKE LOWER(:lastNamePrefix) || '%' ESCAPE '\'
              )
),
     page AS (
         SELECT *
         FROM filtered
         ORDER BY id
    LIMIT :size
OFFSET :offset
    ),
    content AS (
SELECT COALESCE(
    jsonb_agg(
    jsonb_build_object(
    'id',          p.id,
    'firstName',   p.first_name,
    'lastName',    p.last_name,
    'street',      p.street,
    'city',        p.city,
    'telephone',   p.telephone,
    'petNames',    COALESCE(pets.names, '[]'::jsonb)
    )
    ORDER BY p.id
    ),
    '[]'::jsonb
    ) AS data
FROM page p
    LEFT JOIN LATERAL (
    SELECT jsonb_agg(pt.name ORDER BY pt.name) AS names
    FROM pets pt
    WHERE pt.owner_id = p.id
    ) pets ON true
    ),
    totals AS (
SELECT COUNT(*) AS total_elements
FROM filtered
    )
SELECT jsonb_build_object(
               'content', content.data,
               'page', jsonb_build_object(
                       'number',            :pageNumber,
                       'size',              :size,
                       'totalElements',     totals.total_elements,
                       'totalPages',        (
                                                totals.total_elements + :size - 1
                                                ) / :size,
                       'numberOfElements',  jsonb_array_length(content.data),
                       'first',             :pageNumber = 0,
                       'last',              (
                                                (CAST(:pageNumber AS bigint) + 1) * :size
                                                ) >= totals.total_elements,
                       'empty',             jsonb_array_length(content.data) = 0
                       )
       )::text AS page_json

FROM content
         CROSS JOIN totals