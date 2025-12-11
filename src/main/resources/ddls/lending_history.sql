CREATE OR REPLACE TABLE lending_history (
  lending_history_id VARCHAR(14),
  book_id VARCHAR(6),
  user_id VARCHAR(30),
  checkout_date VARCHAR(8),
  expected_return_date VARCHAR(8),
  return_date VARCHAR(8),
  reader_rating VARCHAR(1));