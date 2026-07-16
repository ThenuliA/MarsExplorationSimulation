package edu.curtin.oose.assignment2;

public class ProbeHandlingException extends Exception{
    public ProbeHandlingException(String msg)
    {
        super(msg);
    }

    public ProbeHandlingException(String msg, Throwable cause)
    {
        super(msg, cause);
    }
}
