package com.nextbyte.bank;

import com.nextbyte.bank.dao.CustomerDAO;
import java.sql.Connection;

public class CustomerTest {

    public static void main(String[] args) {

        CustomerDAO customerDAO = new CustomerDAO();

        try (Connection con = DBConnection.getConnection()) {

            int customerId = customerDAO.addCustomer(
                    con,
                    "Rahul Kumar",
                    "rahul.kumar@test.com",
                    "$2a$10$X7H5mJzG9vK8YqL3nP2wRu8V4zQ1wE6rT5yU7iO9pA3sD2fG4hJ6kL",
                    "9876543215",
                    "2002-05-15"
            );

            System.out.println("Customer created. ID: " + customerId);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
