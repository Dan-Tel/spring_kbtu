INSERT INTO category (name)
VALUES
    ('University'),
    ('Work'),
    ('Personal');

INSERT INTO todo (title, completed, category_id)
SELECT 'Learn Spring Data JPA', false, id
FROM category
WHERE name = 'University';

INSERT INTO todo (title, completed, category_id)
SELECT 'Finish Practice 4', false, id
FROM category
WHERE name = 'University';

INSERT INTO todo (title, completed, category_id)
SELECT 'Review project', true, id
FROM category
WHERE name = 'Work';