import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;


public class DB2Test {

    private Connection connection;
    private Statement statement;
    private ResultSet resultSet;


    public void openConnection(){

// Step 1: Load IBM DB2 JDBC driver

        try {

            DriverManager.registerDriver(new com.ibm.db2.jcc.DB2Driver());

        }

        catch(Exception cnfex) {

            System.out.println("Problem in loading or registering IBM DB2 JDBC driver");

            cnfex.printStackTrace();
        }

// Step 2: Opening database connection


        try {

            connection = DriverManager.getConnection("jdbc:db2://YOUR_HOST:50000/SAMPLE:currentSchema=YOUR_SCHEMA;", "YOUR_USERNAME", "YOUR_PASSWORD");

            statement = connection.createStatement();

        }

        catch(SQLException s){

            s.printStackTrace();

        }

    }

    public void closeConnection(){

        try {

            if(null != connection) {

                // cleanup resources, once after processing

                resultSet.close();

                statement.close();


                // and then finally close connection

                connection.close();

            }

        }

        catch (SQLException s) {

            s.printStackTrace();

        }

    }

    public void select(String stmnt, int column) {

        try{

            resultSet = statement.executeQuery(stmnt);

            String result = "";

            while(resultSet.next()) {

                for (int i = 1; i <= column; i++) {

                    result += resultSet.getString(i);

                    if (i == column) result += " \n";
                    else             result += ", ";
                }
            }

            System.out.println("Executing query: " + stmnt + "\n");
            System.out.println("Result output \n");
            System.out.println("---------------------------------- \n");
            System.out.println(result);

        }
        catch (SQLException s)
        {
            s.printStackTrace();
        }

    }

    public void insert(String stmnt) {

        try{

            statement.executeUpdate(stmnt);

        }

        catch (SQLException s){

            s.printStackTrace();

        }

        System.out.println("Successfully inserted!");

    }


    public void delete(String stmnt) {

        try{

            statement.executeUpdate(stmnt);

        }

        catch (SQLException s){

            s.printStackTrace();

        }

        System.out.println("Successfully deleted!");

    }

    public boolean recordExists(String query) {
        try (ResultSet rs = statement.executeQuery(query)) {
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {

        DB2Test db2Obj = new DB2Test();
        Scanner scanner = new Scanner(System.in);
        db2Obj.openConnection();

        while (true) {
            System.out.println("\n--- МЕНЮ ---");
            System.out.println("1. Добави нова обява");
            System.out.println("2. Изтрий обява");
            System.out.println("3. Търсене на обяви по марка");
            System.out.println("0. Изход");
            System.out.print("Избери опция: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // clear buffer

            if (choice == 1) {
                System.out.print("Въведи код на обявата: ");
                String code = scanner.nextLine();

                System.out.print("Въведи максимална цена: ");
                int price = scanner.nextInt(); scanner.nextLine();

                System.out.print("Въведи година: ");
                int year = scanner.nextInt(); scanner.nextLine();

                System.out.print("Тип двигател: ");
                String engine = scanner.nextLine();

                System.out.print("Скоростна кутия: ");
                String gearbox = scanner.nextLine();

                System.out.print("Локация: ");
                String location = scanner.nextLine();

                System.out.print("Марка: ");
                String brand = scanner.nextLine();
                if (!db2Obj.recordExists("SELECT TYPE FROM BRANDS WHERE TYPE = '" + brand.toUpperCase() + "'")) {
                    System.out.print("Такава марка не съществуваше, но беше добавена.");
                    db2Obj.insert("INSERT INTO BRANDS (TYPE) VALUES ('" + brand.toUpperCase() + "')");
                }

                System.out.print("Продавач: ");
                String seller = scanner.nextLine();
                if (!db2Obj.recordExists("SELECT NAME FROM SELLERS WHERE NAME = '" + seller + "'")) {
                    System.out.print("Такъв продавач не съществува. Моля добавете го!");
                    System.out.print("Телефон (+359...): ");
                    String phone = scanner.nextLine();
                    System.out.print("Тип (Частно лице / Автокъща): ");
                    String sellerType = scanner.nextLine();
                    db2Obj.insert("INSERT INTO SELLERS (NAME, PHONE, TYPE) VALUES ('" + seller + "', '" + phone + "', '" + sellerType + "')");
                }

                System.out.print("Модел: ");
                String model = scanner.nextLine();
                if (!db2Obj.recordExists("SELECT TYPE FROM MODELS WHERE TYPE = '" + model + "'")) {
                    System.out.print("Такъв модел не съществува. Моля добавете го!");
                    System.out.print("Година на производство: ");
                    int modelYear = scanner.nextInt(); scanner.nextLine();
                    db2Obj.insert("INSERT INTO MODELS (TYPE, PRODYEAR, BRAND_TYPE) VALUES ('" + model.toUpperCase() + "', " + modelYear + ", '" + brand.toUpperCase() + "')");
                }

                System.out.print("Категория: ");
                String cat = scanner.nextLine();
                if (!db2Obj.recordExists("SELECT CODE FROM CATEGORIES WHERE CODE = '" + cat.toUpperCase() + "'")) {
                    System.out.print("Такъв категория не съществува. Моля добавете я!");
                    System.out.print("Име на категорията: ");
                    String catName = scanner.nextLine();
                    db2Obj.insert("INSERT INTO CATEGORIES (CODE, NAME) VALUES ('" + cat.toUpperCase() + "', '" + catName + "')");
                }

                System.out.print("Подкатегория: ");
                String subcat = scanner.nextLine();
                if (!db2Obj.recordExists("SELECT CODE FROM SUBCATEGORIES WHERE CODE = '" + subcat.toUpperCase() + "'")) {
                    System.out.print("Такава подкатегория не съществува. Моля добавете я!");
                    System.out.print("Име на подкатегорията: ");
                    String subcatName = scanner.nextLine();
                    db2Obj.insert("INSERT INTO SUBCATEGORIES (CODE, NAME) VALUES ('" + subcat.toUpperCase() + "', '" + subcatName + "')");
                    db2Obj.insert("INSERT INTO BELONGSTO (CATEGORIE_CODE, SUBCATEGORIE_CODE) VALUES ('" + cat.toUpperCase() + "', '" + subcat.toUpperCase() + "')");
                }

                String adStmt = "INSERT INTO ADS (CODE, MAXPRICE, YEAR, ENGINE, GEARBOX, LOCATION, " +
                        "BRAND_TYPE, SELLER_NAME, MODEL_TYPE, CATEGORIE_CODE, SUBCATEGORIE_CODE) VALUES ('" +
                        code + "'," + price + "," + year + ",'" + engine + "','" + gearbox + "','" +
                        location + "','" + brand.toUpperCase() + "','" + seller + "','" + model.toUpperCase() + "','" + cat.toUpperCase() + "','" + subcat.toUpperCase() + "')";

                db2Obj.insert(adStmt);

            } else if (choice == 2) {
                System.out.print("Въведи код на обявата за изтриване: ");
                String code = scanner.nextLine();
                String stmnt = "DELETE FROM ADS WHERE CODE = '" + code + "'";
                db2Obj.delete(stmnt);

            } else if (choice == 3) {
                System.out.print("Въведи име на марка за търсене: ");
                String brandSearch = scanner.nextLine();
                String query = "SELECT * FROM ADS WHERE BRAND_TYPE = '" + brandSearch + "'";
                db2Obj.select(query, 11);

            } else if (choice == 0) {
                break;

            } else {
                System.out.println("Невалиден избор. Опитай пак.");
            }
        }

        db2Obj.closeConnection();
        scanner.close();
    }

}