USE Auth_db;

INSERT INTO users_auth(user_id, username, password_hash, role)
VALUES (003,'admin1', '$2y$10$IHv4U2zchusG7.y3j4c.du80.FoHVTA2i9yrgd2aKqdg0u0og/IiC', 'Admin');

INSERT INTO users_auth(user_id, username, password_hash, role)
VALUES (0524, 'instructor1', '$2y$10$IHv4U2zchusG7.y3j4c.du80.FoHVTA2i9yrgd2aKqdg0u0og/IiC', 'Instructor');

INSERT INTO users_auth (user_id, username, password_hash, role)
VALUES (2024557,'student1', '$2y$10$IHv4U2zchusG7.y3j4c.du80.FoHVTA2i9yrgd2aKqdg0u0og/IiC', 'Student');

select * from users_auth


