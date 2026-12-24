package dragonshoard.api.core;

import java.io.IOException;

public class InvalidInputDataException extends IOException {

    public InvalidInputDataException() {
        super();
    }

    public InvalidInputDataException(String message) {
        super(message);
    }

    public InvalidInputDataException(Throwable cause) {
        super(cause);
    }

    public InvalidInputDataException(String message, Throwable cause) {
        super(message, cause);
    }
}