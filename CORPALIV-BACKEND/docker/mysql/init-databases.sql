CREATE DATABASE IF NOT EXISTS corpaliv_vinculacion
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS corpaliv_contenidos
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS corpaliv_admin
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON corpaliv_vinculacion.* TO 'corpaliv'@'%';
GRANT ALL PRIVILEGES ON corpaliv_contenidos.* TO 'corpaliv'@'%';
GRANT ALL PRIVILEGES ON corpaliv_admin.* TO 'corpaliv'@'%';
FLUSH PRIVILEGES;
