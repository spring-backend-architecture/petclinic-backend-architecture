WITH slots AS (
    SELECT generate_series(
                   d + TIME '09:00',
                   d + TIME '16:30',
                   INTERVAL '30 minutes'
           ) AS starts_at
    FROM (SELECT CAST(? AS date) AS d) day
    )

SELECT COALESCE(
               jsonb_agg(
                       jsonb_build_object(
                               'startsAt', s.starts_at,
                               'free',
                               s.starts_at > ?
                                   AND NOT EXISTS (
                                   SELECT 1
                                   FROM visits v
                                   WHERE v.vet_id = ?
                                     AND v.starts_at = s.starts_at
                               )
                       )
                           ORDER BY s.starts_at
               ),
               '[]'::jsonb
       )::text AS slots_json

FROM slots s