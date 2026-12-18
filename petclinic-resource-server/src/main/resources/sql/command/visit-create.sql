INSERT INTO visits (starts_at, description, vet_id, pet_id)
SELECT :startsAt, :description, :vetId, p.id
FROM pets p
WHERE p.id = :petId
  AND p.owner_id = :ownerId