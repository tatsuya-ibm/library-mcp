CREATE OR REPLACE VIEW books_view AS 
  SELECT books.*,
  (SELECT AVG(reader_rating) FROM lending_history t1 WHERE books.book_id = t1.book_id and reader_rating <> '') AS average_reader_rating 
  FROM books;