package velopoint.model;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

public class Customer extends User {
    public Customer(String login, String password) {
        super(login, password);
    }

    @Override
    public String getRole() {
        return "Клиент";
    }
}
