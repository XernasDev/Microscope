package dev.xernas.microscope;

public class MicroscopeException extends Exception {

    public MicroscopeException(String message) {
        super(message);
    }

    public MicroscopeException(String message, Throwable e) {
        super(message, e);
    }

    public MicroscopeException(Throwable e) {
        super(e);
    }
}
