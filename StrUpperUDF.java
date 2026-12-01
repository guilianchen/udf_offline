import org.apache.hadoop.hive.ql.exec.UDF;

import org.apache.hadoop.io.Text;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class JsonArrayFieldUDF extends UDF{
    private static final Gson gson = new Gson();

    public Text evaluate(Text jsonStrText, Text fieldText) {
        if (jsonStrText == null || fieldText == null) {
            return null;
        }
        String jsonStr = jsonStrText.toString().trim();
        String field = fieldText.toString().trim();
        if (jsonStr.isEmpty() || "[]".equals(jsonStr) || field.isEmpty()) {
            return null;
        }

        List<String> valueList = new ArrayList<>();
        try {
            JsonArray jsonArr = gson.fromJson(jsonStr, JsonArray.class);
            for (int i = 0; i < jsonArr.size(); i++) {
                JsonObject itemObj = jsonArr.get(i).getAsJsonObject();
                if (itemObj.has(field) && !itemObj.get(field).isJsonNull()) {
                    valueList.add(itemObj.get(field).getAsString());
                }
            }
        } catch (Exception e) {
            return null;
        }
        if (valueList.isEmpty()) {
            return null;
        }
        return new Text(String.join(",", valueList));
    }


    // 本地测试入口main函数
    public static void main(String[] args) {
        JsonArrayFieldUDF udf = new JsonArrayFieldUDF();

        // 用例1：标准 JSON，分别取 Value 和 Path
        String testJson1 = "[{\"attr\":\"1\",\"match_type\":0,\"match_value\":\"\",\"context\":\"metadata.json\",\"match_times\":0,\"match_pos\":0,\"match_len\":0,\"match_info\":\"[{\\\"match_type\\\":1,\\\"match_value\\\":\\\"data:any_string\\\",\\\"match_times\\\":14}]\",\"match_pos_v1\":\"[0,0,0,0,0,0,0,0,0,0,0,0,0,0]\",\"match_len_v1\":\"[0,1,2,3,4,5,6,7,8,9,10,11,12,13]\",\"match_file_path\":\"\"}]";
        System.out.println("用例1-取context：" + udf.evaluate(new Text(testJson1), new Text("context")));

        // 用例2：空数组
        String testJson2 = "[]";
        System.out.println("用例2-空数组：" + udf.evaluate(new Text(testJson2), new Text("Value")));

        // 用例3：空字符串
        String testJson3 = "";
        System.out.println("用例3-空字符串：" + udf.evaluate(new Text(testJson3), new Text("Value")));

        // 用例4：缺失 Value 字段
        String testJson4 = "[{\"Path\":\"test\",\"Param\":\"test\"}]";
        System.out.println("用例4-无Value字段：" + udf.evaluate(new Text(testJson4), new Text("Value")));

        // 用例5：脏 JSON
        String testJson5 = "[{\"Path\":\"abc\",Value:\"123\",}";
        System.out.println("用例5-脏JSON：" + udf.evaluate(new Text(testJson5), new Text("Value")));

        // 用例6：多条同字段
        String testJson6 = "[{\"Path\":\"PageContext.IMPageContext.Uid\",\"Param\":\"\",\"Value\":\"67225083231\"},"
                + "{\"Path\":\"PageContext.PhonePageContxt.Uid\",\"Param\":\"\",\"Value\":\"67225083231\"},"
                + "{\"Path\":\"PageContext.IMPageContext.MsgUid\",\"Param\":\"\",\"Value\":\"7122014364982345767\"},"
                + "{\"Path\":\"PageContext.ERSPageContext.Uid\",\"Param\":\"\",\"Value\":\"67225083231\"},"
                + "{\"Path\":\"PageContext.IMPageContext.BizUid\",\"Param\":\"\",\"Value\":\"67225083231\"}]";
        System.out.println("用例6-取Value：" + udf.evaluate(new Text(testJson6), new Text("Value")));

        // 用例7：NULL字符串
        String testJson7 = "NULL";
        System.out.println("用例7-NULL字符串：" + udf.evaluate(new Text(testJson3), new Text("Value")));

    }
}