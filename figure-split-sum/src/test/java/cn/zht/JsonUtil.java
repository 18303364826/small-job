//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package cn.zht;

import cn.split.pojo.Student;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class JsonUtil {
    private static ObjectMapper mapper = new ObjectMapper();

    public JsonUtil() {
    }

    public static <T> String toJson(T bean) throws Exception {
        return mapper.writeValueAsString(bean);
    }

    public static <T> T fromJson(String json, Class<T> clzz) throws Exception {
        return mapper.readValue(json, clzz);
    }

    public static void main(String[] args) throws Exception {
        Map<String, String> b1 = new LinkedHashMap();
        b1.put("hhh", "开心1");
        b1.put("zzz", "开心zzz");
        String jsonStr = toJson(b1);
        System.out.println(jsonStr);
        System.out.println(fromJson(jsonStr, Map.class));
        JsonNode node = JsonUtil.mapper.readTree(jsonStr);
        System.out.println("从Json字符串中取出的zzz的值>>>" + node.get("zzz").toString());
        ObjectMapper mapper = new ObjectMapper();
        String jsonString = "{\"name\":\"Mahesh\", \"age\":21}";

        try {
            Student student = (Student) mapper.readValue(jsonString, Student.class);
            System.out.println(student);
            jsonString = mapper.writeValueAsString(student);
            System.out.println(jsonString);
        } catch (JsonParseException var7) {
            var7.printStackTrace();
        } catch (JsonMappingException var8) {
            var8.printStackTrace();
        } catch (IOException var9) {
            var9.printStackTrace();
        }

    }
}
