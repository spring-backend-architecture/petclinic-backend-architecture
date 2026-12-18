INSERT INTO pets (name, birth_date, type, owner_id)
SELECT :name, :birthDate, :type, o.id
FROM owners o
WHERE o.id = :ownerId