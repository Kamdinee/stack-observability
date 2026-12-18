-- Données d'exemple, insérées seulement si la table est vide
-- (le script est rejoué à chaque démarrage du service)
INSERT INTO livre (titre, auteur, prix, categorie, stock)
SELECT titre, auteur, prix, categorie, stock
FROM (VALUES
('Les Misérables', 'Victor Hugo', 12.90, 'Roman classique', 15),
('Le Petit Prince', 'Antoine de Saint-Exupéry', 8.50, 'Conte', 25),
('L Étranger', 'Albert Camus', 9.90, 'Roman', 12),
('Madame Bovary', 'Gustave Flaubert', 11.50, 'Roman classique', 8),
('Germinal', 'Émile Zola', 10.90, 'Roman classique', 6),
('L Alchimiste', 'Paulo Coelho', 9.50, 'Développement personnel', 20),
('1984', 'George Orwell', 10.00, 'Science-fiction', 18),
('La Ferme des animaux', 'George Orwell', 7.90, 'Satire', 14),
('Harry Potter à l école des sorciers', 'J.K. Rowling', 15.90, 'Fantasy', 30),
('Le Seigneur des anneaux', 'J.R.R. Tolkien', 22.00, 'Fantasy', 10),
('Dune', 'Frank Herbert', 18.50, 'Science-fiction', 9),
('Fondation', 'Isaac Asimov', 12.00, 'Science-fiction', 11),
('Le Nom de la rose', 'Umberto Eco', 14.90, 'Policier', 7),
('Da Vinci Code', 'Dan Brown', 13.50, 'Thriller', 16),
('Sherlock Holmes', 'Arthur Conan Doyle', 11.90, 'Policier', 13),
('L Art de la guerre', 'Sun Tzu', 6.90, 'Philosophie', 22),
('Le Prince', 'Nicolas Machiavel', 7.50, 'Philosophie', 10),
('Sapiens', 'Yuval Noah Harari', 19.90, 'Histoire', 17),
('Une brève histoire du temps', 'Stephen Hawking', 14.00, 'Sciences', 8),
('Le Monde de Sophie', 'Jostein Gaarder', 12.50, 'Philosophie', 5),
('Clean Code', 'Robert C. Martin', 35.00, 'Informatique', 12),
('Introduction à Java', 'Herbert Schildt', 29.90, 'Informatique', 9),
('Algorithmes', 'Thomas H. Cormen', 55.00, 'Informatique', 4),
('Design Patterns', 'Erich Gamma', 42.00, 'Informatique', 7),
('L essentiel de SQL', 'Christian Soutou', 28.50, 'Informatique', 14),
('Le Comte de Monte-Cristo', 'Alexandre Dumas', 16.90, 'Roman classique', 11),
('Notre-Dame de Paris', 'Victor Hugo', 13.90, 'Roman classique', 6),
('Candide', 'Voltaire', 6.50, 'Philosophie', 19),
('La Peste', 'Albert Camus', 9.90, 'Roman', 13),
('Les Fleurs du mal', 'Charles Baudelaire', 8.90, 'Poésie', 10)
) AS v(titre, auteur, prix, categorie, stock)
WHERE NOT EXISTS (SELECT 1 FROM livre);
