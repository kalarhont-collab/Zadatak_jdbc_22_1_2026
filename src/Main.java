import com.microsoft.sqlserver.jdbc.SQLServerDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {

    private static DataSource dataSource;

    public static void main(String[] args) {

        dataSource = createDataSource();
        Scanner sc = new Scanner(System.in);


        try (Connection connection = dataSource.getConnection()) {
            System.out.println("Uspješno ste spojeni na bazu!");

            Statement stmt = connection.createStatement();
            int odabir;

            do {
                System.out.println("\n--- IZBORNIK ---");
                System.out.println("1 - nova država");
                System.out.println("2 - izmjena postojeće države");
                System.out.println("3 - brisanje postojeće države");
                System.out.println("4 - prikaz svih država sortiranih po nazivu");
                System.out.println("5 - kraj");
                System.out.print("Odabir: ");

                odabir = sc.nextInt();
                sc.nextLine();

                switch(odabir) {
                    case 1 -> dodajNovuDrzavu(stmt, sc);
                    case 2 -> izmijeniPostojecuDrzavu(stmt, sc);
                    case 3 -> brisiPostojecuDrzavu(stmt, sc);
                    case 4 -> prikaziDrzave(stmt);
                    case 5 -> System.out.println("Izlaz iz programa.");
                    default -> System.out.println("Neispravan odabir.");
                }

            } while (odabir != 5);

            stmt.close();

        } catch (SQLException e) {
            System.err.println("Greška pri spajanju na bazu!");
            e.printStackTrace();
        }

    }

    public static void dodajNovuDrzavu(Statement stmt, Scanner sc) throws SQLException {
        prikaziDrzave(stmt);
        System.out.println("\nUnesite novu državu: ");
        String nazivDrzave = sc.nextLine();
        String sql = "INSERT INTO Drzava (Naziv) VALUES ('" + nazivDrzave + "')";
        stmt.executeUpdate(sql);
        System.out.println("Država uspješno dodana.");
    }

    public static void izmijeniPostojecuDrzavu(Statement stmt, Scanner sc) throws SQLException {
        System.out.println("Unesite ID države koju želite izmijeniti: ");
        int ID = sc.nextInt();
        sc.nextLine();

        System.out.println("Unesite novu državu: ");
        String nazivDrzave = sc.nextLine();
        String sql = "UPDATE Drzava SET Naziv = '" + nazivDrzave + "' WHERE IDDrzava =" + ID;

        int rowsAffected = stmt.executeUpdate(sql);
        if (rowsAffected > 0) {
            System.out.println("Država uspješno izmijenjena!");
        } else {
            System.out.println("Pogreška u izmjeni države.");
        }

    }

    public static void brisiPostojecuDrzavu(Statement stmt, Scanner sc) throws SQLException {
        System.out.println("Unesite ID države koju želite izbrisati: ");
        int ID = sc.nextInt();
        sc.nextLine();

        String sql = "DELETE FROM Drzava WHERE IDDrzava =" + ID;
        int rowsAffected = stmt.executeUpdate(sql);
        if (rowsAffected > 0){
            System.out.println("Država uspješno izbrisana!");
        } else {
            System.out.println("Pogreška pri brisanju države.");
        }

    }

    public static void prikaziDrzave(Statement stmt) throws SQLException {
        ResultSet resultSet = stmt.executeQuery("SELECT IDDrzava, Naziv FROM Drzava ORDER BY Naziv");
        System.out.println("\n --- POPIS TRENUTNIH DRŽAVA ---");
        while(resultSet.next()){
            System.out.printf("%d - %s%n", resultSet.getInt("IDDrzava"), resultSet.getString("Naziv"));
        }
        resultSet.close();

    }


    private static DataSource createDataSource(){
        SQLServerDataSource ds = new SQLServerDataSource();
        ds.setServerName("localhost");
        ds.setDatabaseName("AdventureWorksOBP");
        ds.setUser("sa");
        ds.setPassword("SQL");
        ds.setEncrypt(false);
        return ds;
    }



}