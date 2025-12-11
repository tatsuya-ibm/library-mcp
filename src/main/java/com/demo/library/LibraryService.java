package com.demo.library;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Service class for managing library operations such as retrieving rules, users, books, histories,
 * and performing lending and returning operations.
 */
@ApplicationScoped
public class LibraryService {

    private static final Logger logger = LoggerFactory.getLogger(LibraryService.class);
    private Connection conn = null;

    public void createConn() {

        logger.debug("--------> createConn.start: ");
        try {
            conn = DriverManager.getConnection(System.getenv("DB_CONN_STR"));
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    /**
     * Retrieves the database connection string from the environment variable.
     *
     * @return The database connection string.
     */
    // private String getDbConnStr() {
    //     if (dbConnStr == null) {
    //         dbConnStr = System.getenv("DB_CONN_STR");
    //     }
    //     return dbConnStr;
    // }

    /**
     * Retrieves all library rules from the database.
     *
     * @return A list of maps containing rule details, or null if an error occurs.
     */
    public List<Map<String, Object>> getRules() {

        logger.debug("--------> getRules.start: ");

        List<Map<String, Object>> resultList = null;

        String sql = "SELECT * FROM rules ";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            resultList = LibraryUtils.convertResultSetToList(rs);

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        return resultList;
    }

    /**
     * Retrieves user information based on the provided user ID.
     *
     * @param userId The ID of the user to retrieve.
     * @return A list of maps containing user details, or null if an error occurs.
     */
    public List<Map<String, Object>> getUser(String userId) {

        logger.debug("--------> getUser.start: " + userId);

        List<Map<String, Object>> resultList = null;

        String sql = "SELECT * FROM users where user_id = '" + userId + "' ";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            resultList = LibraryUtils.convertResultSetToList(rs);

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        return resultList;
    }

    /**
     * Retrieves books based on the provided name and category.
     *
     * @param name The name of the book to search for (use "all" to ignore this filter).
     * @param category The category of the book to search for.
     * @return A list of maps containing book details, or null if an error occurs.
     */
    public List<Map<String, Object>> getBooks(String name, String category) {

        logger.debug("--------> getBooks.start: "  + name + ", " + category);

        List<Map<String, Object>> resultList = null;
        List<String> whereClause = new ArrayList<>();

        String sql = "SELECT * FROM books_view ";
        if (!LibraryUtils.isDefactoEmpty(name)) {
            if (!name.equals("all")) {
                whereClause.add("book_name like '%" + name + "%'");
            }
        }
        if (!LibraryUtils.isDefactoEmpty(category)) {
            if (category.contains(",")) {
                whereClause.add("book_category IN (" + LibraryUtils.quoteSplittedString(category) + ")");    
            } else {
                whereClause.add("book_category = '" + category + "'");    
            }
        }

        if (whereClause.size() > 0) {
            sql += " WHERE " + String.join(" AND ", whereClause);
        }

        logger.debug("--------> getBooks.called: "  + sql);

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            resultList = LibraryUtils.convertResultSetToList(rs);

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        return resultList;
    }

    /**
     * Retrieves lending history based on user ID, book ID, and loan status.
     *
     * @param userId The ID of the user to filter by.
     * @param bookId The ID of the book to filter by.
     * @param onloan The loan status to filter by ("1" for on loan, empty for all).
     * @return A list of maps containing lending history details, or null if an error occurs.
     */
    public List<Map<String, Object>> getHistories(String userId, String bookId, String onloan) {

        logger.debug("--------> getHistories.start: "  + userId + ", " + bookId + ", " + onloan);

        List<Map<String, Object>> resultList = null;
        List<String> whereClause = new ArrayList<>();

        String sql = "SELECT * FROM lending_history_view ";
        if (!LibraryUtils.isDefactoEmpty(userId)) {
            whereClause.add("user_id = '" + userId + "'");
        }
        if (!LibraryUtils.isDefactoEmpty(bookId)) {
            whereClause.add("book_id = '" + bookId + "'");
        }
        if (!LibraryUtils.isDefactoEmpty(onloan)) {
            if (onloan.equals("1")) {
                whereClause.add("IFNULL(return_date, '') = ''");            
            }
        }

        if (whereClause.size() > 0) {
            sql += " WHERE " + String.join(" AND ", whereClause);
        }

        logger.debug("--------> getHistories.called: "  + sql);

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            resultList = LibraryUtils.convertResultSetToList(rs);

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        return resultList;
    }

    /**
     * Processes the lending of a book to a user.
     *
     * @param userId The ID of the user borrowing the book.
     * @param bookId The ID of the book to be borrowed.
     * @return A success message, or null if an error occurs.
     */
    public String lendBook(String userId, String bookId) {

        logger.debug("--------> lendBook.start: "  + userId + ", " + bookId);

        String sql = "INSERT INTO lending_history " +
        "(lending_history_id,book_id,user_id,checkout_date,expected_return_date,return_date,reader_rating) " +
        "VALUES (" +
        "'" + LibraryUtils.getDateYYYYMMDDHHMMSS() + "', " +
        "'" + bookId + "', " +
        "'" + userId + "', " +
        "'" + LibraryUtils.getDateYYYYMMDD(0) + "', " +
        "'" + LibraryUtils.getDateYYYYMMDD(14) + "', " +
        "null, null);";

        logger.debug("--------> lendBook.called: " + sql);

        try (Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(sql);

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        return "Lending has been successfully processed.";
    }

    /**
     * Processes the return of a book by a user.
     *
     * @param userId The ID of the user returning the book.
     * @param bookId The ID of the book to be returned.
     * @param rating The rating given by the user for the book (optional).
     * @return A success message, or null if an error occurs.
     */
    public String returnBook(String userId, String bookId, String rating) {

        logger.debug("--------> returnBook.start: "  + userId + ", " + bookId);

        String sqlRating = "";
        if (!LibraryUtils.isNullOrEmpty(rating)) {
            sqlRating = ", reader_rating = '" + rating + "'";
        }

        String sql = "UPDATE lending_history " +
        "SET return_date = '" + LibraryUtils.getDateYYYYMMDD(0) + "' " +
        sqlRating +
        " WHERE book_id = '" + bookId + "' " +
        "AND user_id = '" + userId + "'; ";

        logger.debug("--------> returnBook.called: " + sql);

        try (Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(sql);

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        return "Your return has been successfully processed.";
    }

    /**
     * Adds a new user to the library system.
     *
     * @param userName The name of the new user.
     * @param userRole The role of the new user (e.g., "admin" or "user").
     * @return A success message, or null if an error occurs.
     */
    public String addUser(String userName, String userRole) {

        logger.debug("--------> addUser.start: "  + userName + ", " + userRole);

        String sql = "INSERT INTO users " +
        "(user_id,user_name,user_role) " +
        "VALUES (" +
        "(SELECT MAX(user_id) + 1 FROM users u1), " +
        "'" + userName + "', " +
        "'" + userRole + "');";

        logger.debug("--------> addUser.called: " + sql);

        try (Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(sql);

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        return "adding user has been successfully processed.";
    }

    /**
     * dbinits the database by creating tables, views, and inserting initial data.
     *
     * This method reads SQL scripts and CSV files to set up the database schema and populate it with data.
     * It logs the progress of each operation.
     */
    public void dbinit() {

       try (Statement stmt = conn.createStatement()) {

            // users
            stmt.execute(LibraryUtils.readTextFile("ddls/users.sql"));
            LibraryUtils.CsvToTableInserter(conn, "users", "records/users.csv");
            logger.info("--------> Table users created.");

            // books
            stmt.execute(LibraryUtils.readTextFile("ddls/books.sql"));
            // LibraryUtils.CsvToTableInserter(conn, "books", "records/books_ja.csv");
            LibraryUtils.CsvToTableInserter(conn, "books", "records/books.csv");
            logger.info("--------> Table books created.");

            // lending_history
            stmt.execute(LibraryUtils.readTextFile("ddls/lending_history.sql"));
            LibraryUtils.CsvToTableInserter(conn, "lending_history", "records/lending_history.csv");
            logger.info("--------> Table lending_history created.");

            // rules
            stmt.execute(LibraryUtils.readTextFile("ddls/rules.sql"));
            // LibraryUtils.CsvToTableInserter(conn, "rules", "records/rules_ja.csv");
            LibraryUtils.CsvToTableInserter(conn, "rules", "records/rules.csv");
            logger.info("--------> Table rules created.");

            // books_view
            stmt.execute(LibraryUtils.readTextFile("ddls/books_view.sql"));
            logger.info("--------> View books_view created.");

            // lending_history_view
            stmt.execute(LibraryUtils.readTextFile("ddls/lending_history_view.sql"));
            logger.info("--------> View lending_history_view created.");

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

}
