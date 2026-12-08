package velopoint.model;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

public class RentalException extends Exception {
    public RentalException(String message) {
        super(message);
    }
}
