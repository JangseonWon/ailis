CREATE USER ailis_user with createdb PASSWORD 'ailis!2025';

CREATE DATABASE ailis OWNER='ailis_user' LC_COLLATE='C.utf8' LC_CTYPE='C.utf8' TEMPLATE=template0;
