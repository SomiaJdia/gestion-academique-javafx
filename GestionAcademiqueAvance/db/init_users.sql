-- Script SQL pour créer la table users (exécutez dans votre base)

CREATE TABLE IF NOT EXISTS users (
  id SERIAL PRIMARY KEY,
  email VARCHAR(255) NOT NULL UNIQUE,
  username VARCHAR(100),
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(50) DEFAULT 'ADMIN',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Remarque : le compte admin sera automatiquement créé par l'application à la première exécution
-- si aucun utilisateur avec l'email 'admin@local' n'existe. Le mot de passe par défaut est 'admin123' (changez-le après connexion).

