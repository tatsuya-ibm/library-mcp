package com.demo.library;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// import com.fasterxml.jackson.core.JsonProcessingException;
// import com.fasterxml.jackson.databind.JsonNode;
// import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Utility class for common library operations such as string manipulation, 
 * database result set conversion, and file handling.
 */
public class LibraryUtils {

    private static final Logger logger = LoggerFactory.getLogger(LibraryUtils.class);

    /**
     * Checks if a string is null or empty.
     *
     * @param str The string to check.
     * @return True if the string is null or empty, false otherwise.
     */
    public static boolean isNullOrEmpty(String str) {
        if (str == null) {
            return true;
        } else {
            return str.isEmpty();
        }
    }

        /**
     * Checks if a string is null or empty.
     *
     * @param str The string to check.
     * @return True if the string is null or empty, false otherwise.
     */
    public static boolean isDefactoEmpty(String str) {

        if ("*".equals(str)) {
            return true;
        } else {
            return isNullOrEmpty(str);
        }
    }

    /**
     * Converts a ResultSet to a list of maps for easier processing.
     *
     * @param rs The ResultSet to convert.
     * @return A list of maps representing the rows in the ResultSet.
     */
    public static List<Map<String, Object>> convertResultSetToList(ResultSet rs) {

        List<Map<String, Object>> list = new ArrayList<>();

        try {
            ResultSetMetaData md = rs.getMetaData();
            int columns = md.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>(columns);
                for (int i = 1; i <= columns; i++) {
                    logger.debug("----- ★★ rs.object: " + rs.getObject(i));
                    row.put(md.getColumnLabel(i), rs.getObject(i));
                }
                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }   
        return list;

    }

    /**
     * Inserts data from a CSV file into a database table.
     *
     * @param conn The database connection.
     * @param tableName The name of the table to insert data into.
     * @param csvFilePath The path to the CSV file.
     */
    public static void CsvToTableInserter (Connection conn, String tableName, String csvFilePath) {

        // read CSV file including data.
        List<String[]> records = new ArrayList<>();
        ClassLoader classLoader = LibraryUtils.class.getClassLoader();

        try (InputStream inputStream = classLoader.getResourceAsStream(csvFilePath);
             InputStreamReader streamReader = new InputStreamReader(inputStream);
             BufferedReader br = new BufferedReader(streamReader)) {
            if (inputStream == null) {
                System.err.println("path not found: " + csvFilePath);
                return;
            }
            String line;
            while ((line = br.readLine()) != null) {
                String[] fields = line.split(",", -1);
                records.add(fields);
            }
        } catch (IOException e) {
            logger.error("CSV file read error: " + e.getMessage(), e);
            e.printStackTrace();
        }

        // INSERT clause declaration.
        String insSql = "INSERT INTO " + tableName + "(";
        for (int i = 0; i < records.get(0).length; i++) {
            insSql += records.get(0)[i].trim() + ",";
        }
        insSql = insSql.substring(0, insSql.length() - 1) + ") VALUES (";
        for (int i = 0; i < records.get(0).length; i++) {
            insSql += "?, ";
        }
        insSql = insSql.substring(0, insSql.length() - 2) + ");";

        // Insert all record.
        try {
            for (int i = 1; i < records.size(); i++) {
                try (PreparedStatement pstmt = conn.prepareStatement(insSql)) {
                    for (int j = 0; j < records.get(i).length; j++) {
                        pstmt.setString(j + 1, records.get(i)[j].trim());
                    }
                    pstmt.executeUpdate();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return;
    }

    /**
     * Reads a JSON file and returns its content as a JsonNode.
     *
     * @param path The path to the JSON file.
     * @return A JsonNode representing the content of the file, or null if an error occurs.
     */

    // public static JsonNode readJsonFile(String path) {

    //     ObjectMapper objectMapper = new ObjectMapper();
    //     ClassLoader classLoader = LibraryUtils.class.getClassLoader();

    //     try (InputStream inputStream = classLoader.getResourceAsStream(path)) {
    //         if (inputStream == null) {
    //             throw new IOException("File not found: " + path);
    //         }
    //         JsonNode rootNode = objectMapper.readTree(inputStream);
    //         return rootNode;
    //     } catch (IOException e) {
    //         e.printStackTrace();
    //         return null;
    //     }
    // }

    /**
     * Reads a text file and returns its content as a string.
     *
     * @param path The path to the text file.
     * @return The content of the file as a string, or null if an error occurs.
     */
    public static String readTextFile(String path) {

        String result = "";
        ClassLoader classLoader = LibraryUtils.class.getClassLoader();

        try (InputStream inputStream = classLoader.getResourceAsStream(path)) {
            if (inputStream == null) {
                throw new IOException("File not found: " + path);
            }

            InputStreamReader streamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
            BufferedReader reader = new BufferedReader(streamReader);

            String line;
            while ((line = reader.readLine()) != null) {
                result = result + line;
            }
            return result;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Extracts a string value from a JsonNode.
     *
     * @param node The JsonNode to extract the value from.
     * @param element The key of the element to extract.
     * @return The string value of the element, or null if an error occurs.
     */
    // public static String getStringFromJsonNode(JsonNode node, String element) {

    //     String result = null;
    //     ObjectMapper objectMapper = new ObjectMapper();

    //     try{
    //         result = objectMapper.writeValueAsString(node.get(element));
    //     } catch (JsonProcessingException e) {
    //         result = null;
    //     }
    //     return result;
    // }

    /**
     * Converts an object to its JSON string representation.
     *
     * @param obj The object to convert.
     * @return The JSON string representation of the object, or an empty string if an error occurs.
     */
    // public static String getJsonStringFromObject(Object obj) {

    //     ObjectMapper objectMapper = new ObjectMapper();
    //     String result;
    //     try{
    //         result = objectMapper.writeValueAsString(obj);
    //     } catch (Exception e) {
    //         result = "";
    //         e.printStackTrace();
    //     }
    //     return result;
    // }

    /**
     * Gets the current date in YYYYMMDD format with an optional offset.
     *
     * @param offset The number of days to offset from the current date.
     * @return The formatted date as a string.
     */
    public static String getDateYYYYMMDD(int offset) {
        java.time.LocalDate targetDate = java.time.LocalDate.now().plusDays(offset);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        return targetDate.format(formatter);
    }

    /**
     * Gets the current date and time in YYMMDDHHMMSS format.
     *
     * @return The formatted date and time as a string.
     */
    public static String getDateYYYYMMDDHHMMSS() {
        java.time.LocalDateTime targetDateTime = java.time.LocalDateTime.now();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyMMddHHmmss");
        return targetDateTime.format(formatter);
    }

    /**
     * Converts an object to a string representation.
     *
     * @param obj The object to convert.
     * @return The string representation of the object, or null if the object is null.
     */
    public static String toString(Object obj) {
        if (obj == null) {
            return null;
        } else if (obj instanceof String) {
            return (String) obj;
        } else {
            return obj.toString();
        }
    }

    /**
     * Quotes and splits a comma-separated string.
     *
     * @param str The string to process.
     * @return A quoted and comma-separated string, or the original string if no commas are present.
     */
    public static String quoteSplittedString(String str) {
        if (isNullOrEmpty(str)) {
            return str;
        } else if (!str.contains(",")) {
            return str;
        } else {
            String[] items = str.split(",");
            StringBuilder quotedString = new StringBuilder();
    
            for (int i = 0; i < items.length; i++) {
                String item = items[i].trim();
                quotedString.append("'").append(item).append("'");
                if (i < items.length - 1) {
                    quotedString.append(",");
                }
            }
            return quotedString.toString();
        }

    }
}
