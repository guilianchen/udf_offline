import org.apache.hadoop.hive.ql.exec.UDF;

public class StrLowerUDF extends UDF{
    public String evaluate(String input) {
        if (input == null) {
            return null;
        }
        return input.toLowerCase();
    }

    public static void main(String[] args) {
        StrLowerUDF udf = new StrLowerUDF();
        String str = "ABC";
        System.out.println(udf.evaluate(str));
    }

}