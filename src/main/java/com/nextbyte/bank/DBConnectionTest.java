
package com.nextbyte.bank;

import java.sql.Connection;

public class DBConnectionTest {

    public static void main(String[] args) {

        Connection con = DBConnection.getConnection();

        if (con != null) {
            System.out.println("JDBC Test Successful!");

            try {
                con.close();
                System.out.println("Connection Closed Successfully!");
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("JDBC Test Failed!");
        }
    }
}
