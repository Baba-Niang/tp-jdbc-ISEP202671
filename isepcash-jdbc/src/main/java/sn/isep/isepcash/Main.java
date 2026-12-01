package sn.isep.isepcash;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws IOException, SQLException {
        System.out.println("Bonjour IsepCash");

       
        ConnexionBD bd = ConnexionBD.depuisFichier("db.properties");
        try (Connection cx = bd.ouvrir()) {
            DatabaseMetaData meta = cx.getMetaData();
            System.out.println("Connecte a " + meta.getDatabaseProductName()
                               + " " + meta.getDatabaseProductVersion());
        }

        
        GestionComptes gestion = new GestionComptes(bd);
        gestion.creerTable();
        for (String col : gestion.colonnes()) {
            System.out.println(col);
        }

       
        System.out.println(gestion.ajouter(new Compte("771234567", "Awa Diop", "STD", 200000)));
        System.out.println(gestion.ajouter(new Compte("781112233", "Moussa Fall", "PRM", 300000)));
        System.out.println(gestion.ajouter(new Compte("701234500", "Fatou Sarr", "MAR", 15000)));
        System.out.println(gestion.ajouter(new Compte("761010101", "Ibrahima Ndiaye", "STD", 0)));
        System.out.println(gestion.ajouter(new Compte("751112222", "Khady Ba", "PRM", 0)));
        System.out.println(gestion.ajouter(new Compte("771234567", "Doublon", "STD", 0)));
    }
}