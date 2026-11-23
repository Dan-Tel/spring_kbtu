INSERT INTO app_user (username, password_hash)
VALUES (
        'student',
        '{bcrypt}$2y$10$7sgNojnoB59iJMcTbwvDEu7nLxlBy7VxaqsVx4GAn7uuN76pgyu7y'
       );

INSERT INTO app_user (username, password_hash)
VALUES (
        'admin',
        '{bcrypt}$2y$10$umnPbNQXMXbFg8k1Cm99B.pW/f0LU8xv3VVgJWrCR.NBpW.wcPwqq'
       );

INSERT INTO user_role (user_id, role)
SELECT id, 'STUDENT'
FROM app_user
WHERE username = 'student';

INSERT INTO user_role (user_id, role)
SELECT id, 'ADMIN'
FROM app_user
WHERE username = 'admin';
