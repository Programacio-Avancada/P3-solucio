package domini;

public class MyException extends Exception {
    private MyException(){}
    public MyException(String s) {
        super(s);
    }
}
