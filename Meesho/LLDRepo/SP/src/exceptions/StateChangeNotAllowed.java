package exceptions;

import java.security.spec.ECFieldF2m;

public class StateChangeNotAllowed extends Exception {
    public StateChangeNotAllowed(){
        super("State change not allowed");
    }
}
