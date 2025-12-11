package com.demo.library;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.openliberty.mcp.annotations.Tool;
import io.openliberty.mcp.annotations.ToolArg;

@ApplicationScoped
public class LibraryTools {

    private static final Logger logger = LoggerFactory.getLogger(LibraryTools.class);

    @Inject
    private LibraryService service;

    /**
     * 図書館ルールのリストを取得します。
     * 図書館の事務サポートに関する利用規約を記載したテキストを提供します。
     *
     * @param checkdate ルールを確認する日付（フォーマット：YYYYMMDD）
     * @return ツール実行結果（図書館ルールのテキスト）
     */
    @Tool(
        name = "list-rule", 
    //    title = "図書館ルールのリスト取得",
    //    description = "図書館の事務サポートに関する利用規約を記載したテキストを提供します。図書館業務を行う際は、まずこの内容を確認してください。")
        title = "Get a list of library rules.",
        description = "I will provide text containing the terms of use for library administrative support. When performing library tasks, please review this content first.")
    public String listRule(
        @ToolArg(
            name = "checkdate",
            // description = "ルールを確認する日付。フォーマットはYYYYMMDDです。"
            description = "The date for checking the rules. The format is YYYYMMDD."
        ) String checkdate) {

                String result = service.getRules().toString();
                logger.debug("----- listRule result: " + result);
                return result;
    } 

    /**
     * ユーザー情報を取得します。
     * 指定されたユーザーIDの名前とロールを取得します。
     *
     * @param userId 対象ユーザーのユーザーID
     * @return ツール実行結果（ユーザー情報）
     */
    @Tool(
        name = "get-user", 
//        title = "ユーザー情報取得",
//        description = "指定されたユーザー ID の名前とロールを取得します。")
        title = "Get user information.",
        description = "Retrieve the name and role for a specified User ID.")
    public String getUser(
        @ToolArg(
            name = "userid",
            // description = "対象ユーザーのユーザーID。"
            description = "The User ID of the target user."
        ) String userId) {

                String result = service.getUser(userId).toString();
                logger.debug("----- getUser result: " + result);
                return result;
    } 

    /**
     * 蔵書検索を実行します。
     * 図書館の蔵書検索を実行し、指定された条件に一致する書籍情報を返します。
     *
     * @param name 検索する書籍の名前の一部
     * @param category 検索する書籍のカテゴリ（複数指定する場合はカンマ区切り）
     * @return ツール実行結果（書籍情報のリスト）
     */
    @Tool(
        name = "book-search", 
        // title = "蔵書検索",
        // description = "図書館の蔵書検索を実行し、指定された条件に一致する書籍情報を返します。")
        title = "Library Catalog Search",
        description = "Executes a library catalog search and returns book information that matches the specified criteria.")
    public String searchBook(
        @ToolArg(
            name = "name",
            // description = "検索する書籍の名前の一部。指定しない場合は*を設定します。"
            description = "A part of the book's name to search for. If not specified, set *."
        ) String name,
        @ToolArg(
            name = "category",
            // description = "検索する書籍のカテゴリ。複数指定する場合は、カンマで区切ってください。指定しない場合は*を設定します。"
            description = "The category of the book(s) to search for. If specifying multiple categories, please separate them with a comma. If not specified, set *."
        ) String category) {

                String result = service.getBooks(name, category).toString();
                logger.debug("----- searchBook result: " + result);
                return result;
    } 

    /**
     * 貸し出し履歴を検索します。
     * 指定された条件に一致する貸し出し履歴と貸し出し状況を返します。
     *
     * @param userId 検索対象のユーザーID
     * @param boodId 検索対象の書籍ID
     * @param onLoan 未返却図書を抽出条件とする場合は1を設定
     * @return ツール実行結果（貸し出し履歴情報）
     */
    @Tool(
        name = "history-search", 
        // title = "貸し出し履歴検索",
        // description = "指定された条件に一致する貸し出し履歴と貸し出し状況を返します。")
        title = "Lending History Search",
        description = "Returns the lending history and loan status that match the specified criteria.")
    public String searchHistory(
        @ToolArg(
            name = "userid",
            // description = "検索対象のユーザーID。指定しない場合は*を設定します。"
            description = "The User ID for the search target. If not specified, set *."
        ) String userId,
        @ToolArg(
            name = "bookid",
            // description = "検索対象の書籍ID。指定しない場合は*を設定します。"
            description = "The Book ID for the search target. If not specified, set *."
        ) String boodId,
        @ToolArg(
            name = "onloan",
            // description = "未返却図書を抽出条件とする場合は1を設定します。指定しない場合は*を設定します。"
            description = "Set 1 if the condition for extraction is unreturned books. If not specified, set *."
        ) String onLoan) {

                String result = service.getHistories(userId, boodId, onLoan).toString();
                logger.debug("----- searchHistory result: " + result);
                return result;
    } 

    /**
     * 書籍の貸し出し手続きを実行します。
     * 指定した書籍を指定したユーザーに貸し出します。
     *
     * @param userId 貸し出すユーザーのユーザーID
     * @param boodId 貸し出し対象の書籍ID
     * @return ツール実行結果（貸し出し処理の結果）
     */
    @Tool(
        name = "lend-book", 
        // title = "貸し出し手続き",
        // description = "指定した本を貸し出します。")
        title = "Lending Procedure",
        description = "Lend out the specified book.")
    public String lendBook(
        @ToolArg(
            name = "userid",
            // description = "貸し出すユーザーのユーザーID。"
            description = "The User ID of the user who is lending."
        ) String userId,
        @ToolArg(
            name = "bookid",
            // description = "貸し出し対象の書籍ID。")
            description = "The Book ID to be lent out."
        ) String bookId) {

                String result = service.lendBook(userId, bookId).toString();
                logger.debug("----- lendBook result: " + result);
                return result;
    } 

    /**
     * 書籍の返却手続きを実行します。
     * 図書館に書籍を返却し、評価を記録します。
     *
     * @param userId 書籍を返却するユーザーのユーザーID
     * @param boodId 返却対象の書籍ID
     * @param rating 書籍の評価（1から5までの5段階、1が最低、5が最高）
     * @return ツール実行結果（返却処理の結果）
     */
    @Tool(
        name = "return-book", 
        // title = "返却手続き",
        // description = "図書館に本を返却します。")
        title = "Return Procedure",
        description = "Return the book to the library.")
    public String retunrBook(
        @ToolArg(
            name = "userid",
            // description = "書籍を返却するユーザーのユーザーID。"
            description = "The User ID of the user who is returning the book."
        ) String userId,
        @ToolArg(
            name = "bookid",
            // description = "返却対象の書籍ID。"
            description = "he Book ID to be returned."
        ) String boodId,
        @ToolArg(
            name = "rating",
            // description = "書籍の評価を1から5までの5段階で指定します。1が最低、5が最高です。評価はユーザーが入力する必要があります。"
            description = "Specify the book rating on a 5-point scale from 1 to 5. 1 is the lowest, and 5 is the highest. The rating must be input by the user."
        ) String rating) {

                String result = service.returnBook(userId, boodId, rating).toString();
                logger.debug("----- returnBook result: " + result);
                return result;
    } 

    /**
     * 新規ユーザーを追加します。
     * 図書館システムに新しいユーザーを追加します。
     *
     * @param userId 追加するユーザーの名前
     * @param boodId 追加するユーザーの役割（「user」または「admin」）
     * @return ツール実行結果（ユーザー追加処理の結果）
     */
    @Tool(
        name = "add-user", 
        // title = "新規ユーザー追加",
        // description = "図書館システムのユーザーを追加します。")
        title = "Add New User",
        description = "Adds a user to the library system.")
    public String addUser(
        @ToolArg(
            name = "username",
            // description = "追加するユーザーの名前。"
            description = "The name of the user to be added."
        ) String userId,
        @ToolArg(
            name = "userrole",
            // description = "追加するユーザーの役割を「user」または「admin」のいずれかで指定します。"
            description = "Specify the role of the user to be added as either \"user\" or \"admin\"."
        ) String boodId) {

                String result = service.addUser(userId, boodId).toString();
                logger.debug("----- addUser result: " + result);
                return result;
    } 

    /**
     * データベースを初期化します。
     * データベースのデータと定義を初期状態に復元します。
     * この機能は、adminロールを持つユーザーのみが利用できます。
     *
     * @param password この機能を使用するためのパスワード
     * @return ツール実行結果（初期化処理の結果）
     */
    @Tool(
        name = "reset-db", 
        // title = "データベース初期化",
        // description = "データベースのデータと定義を初期状態に復元します。この機能は、adminロールを持つユーザーのみが利用できます。")
        title = "Database Initialization",
        description = "Restores the database data and definitions to their initial state. This function is only available to users with the admin role.")
    public String resetDb(
        @ToolArg(
            name = "password",
            // description = "この機能を使用するためのパスワード。"
            description = "The password for using this feature."
        ) String password) {

                if (!password.equals(LibraryUtils.getDateYYYYMMDD(0))) {
                    return "Error: invalid password.";
                } else {
                    service.dbinit();
                    return "reset has been successfully processed.";
                }
    } 
}
