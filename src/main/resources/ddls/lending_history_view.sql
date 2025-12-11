CREATE OR REPLACE VIEW lending_history_view AS 
  SELECT lending_history.*, books.book_name, books.book_author_name, 
  books.book_category, books.book_related_technology, books.book_expertise_level, books.book_release_year, 
  (SELECT AVG(reader_rating) FROM lending_history t1 WHERE lending_history.book_id = t1.book_id) AS average_reader_rating 
  FROM lending_history, books
  WHERE lending_history.book_id = books.book_id;