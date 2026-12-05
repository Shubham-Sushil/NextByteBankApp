
package com.nextbyte.bank;

import com.nextbyte.bank.dao.CustomerDAO;

public class CustomerTest {

    public static void main(String[] args) {

        CustomerDAO customerDAO = new CustomerDAO();

        customerDAO.addCustomer(
                "Rahul Kumar",
                "rahul.kumar@test.com,",
                "$2a$10$X7H5mJzG9vK8YqL3nP2wRu8V4zQ1wE6rT5yU7iO9pA3sD2fG4hJ6kL",
                "9876543215",
                "2002-05-15"
        );
    }
}
