package cn.zht;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

public class JsonTestController {

    Logger logger = LoggerFactory.getLogger(TestController.class);

    /*
    * TODO 
    *   呼和浩特市,包头市,乌海市,赤峰市,通辽市,鄂尔多斯市,呼伦贝尔市,巴彦淖尔市,乌兰察布市,兴安盟,锡林郭勒盟,阿拉善盟,乌鲁木齐市,克拉玛依市,吐鲁番市,哈密市,昌吉回族自治州,博尔塔拉蒙古自治州,巴音郭楞蒙古自治州,
    *   阿克苏地区,克孜勒苏柯尔克孜自治州,喀什地区,和田地区,伊犁哈萨克自治州,塔城地区,阿勒泰地区,石河子市,阿拉尔市,图木舒克市,五家渠市,北屯市,铁门关市,双河市,可克达拉市,昆玉市,哈尔滨市,齐齐哈尔市,鸡西市,鹤岗市,
    *   双鸭山市,大庆市,伊春市,佳木斯市,七台河市,牡丹江市,黑河市,绥化市,大兴安岭地区,长春市,吉林市,四平市,辽源市,通化市,白山市,松原市,白城市,延边朝鲜族自治州,沈阳市,大连市,鞍山市,抚顺市,本溪市,丹东市,锦州市,
    *   营口市,阜新市,辽阳市,盘锦市,铁岭市,朝阳市,葫芦岛市,石家庄市,唐山市,秦皇岛市,邯郸市,邢台市,保定市,张家口市,承德市,沧州市,廊坊市,衡水市,北京市,天津市,太原市,大同市,阳泉市,长治市,晋城市,朔州市,晋中市,运城市,
    *   忻州市,临汾市,吕梁市,新疆维吾尔自治区,西安市,铜川市,宝鸡市,咸阳市,渭南市,延安市,汉中市,榆林市,安康市,商洛市,宁夏回族自治区,兰州市,嘉峪关市,金昌市,白银市,天水市,武威市,张掖市,平凉市,酒泉市,庆阳市,定西市,陇南市,
    *   临夏回族自治州,甘南藏族自治州,西宁市,海东市,海北藏族自治州,黄南藏族自治州,海南藏族自治州,果洛藏族自治州,玉树藏族自治州,海西蒙古族藏族自治州,四川省,重庆市,拉萨市,日喀则市,昌都市,林芝市,山南市,那曲市,阿里地区,昆明市,
    *   曲靖市,玉溪市,保山市,昭通市,丽江市,普洱市,临沧市,楚雄彝族自治州,红河哈尼族彝族自治州,文山壮族苗族自治州,西双版纳傣族自治州,大理白族自治州,德宏傣族景颇族自治州,怒江傈僳族自治州,迪庆藏族自治州,贵州省,湖南省,济南市,
    *   青岛市,淄博市,枣庄市,东营市,烟台市,潍坊市,济宁市,泰安市,威海市,日照市,临沂市,德州市,聊城市,滨州市,菏泽市,郑州市,开封市,洛阳市,平顶山市,安阳市,鹤壁市,新乡市,焦作市,濮阳市,许昌市,漯河市,三门峡市,南阳市,商丘市,
    *   信阳市,周口市,驻马店市,济源市,武汉市,黄石市,十堰市,宜昌市,襄阳市,鄂州市,荆门市,孝感市,荆州市,黄冈市,咸宁市,随州市,恩施土家族苗族自治州,仙桃市,潜江市,天门市,神农架林区,长沙市,株洲市,湘潭市,衡阳市,邵阳市,岳阳市,
    *   常德市,张家界市,益阳市,郴州市,永州市,怀化市,娄底市,湘西土家族苗族自治州,南京市,无锡市,徐州市,常州市,苏州市,南通市,连云港市,淮安市,盐城市,扬州市,镇江市,泰州市,宿迁市,上海市,合肥市,芜湖市,蚌埠市,淮南市,马鞍山市,
    *   淮北市,铜陵市,安庆市,黄山市,滁州市,阜阳市,宿州市,六安市,亳州市,池州市,宣城市,杭州市,宁波市,温州市,嘉兴市,湖州市,绍兴市,金华市,衢州市,舟山市,台州市,丽水市,福建省,广东省,广西壮族自治区,江西省,海口市,三沙市,
    *   台湾省,香港特别行政区,
    * */
    public static void main(String[] args) {
        //读取本地的json文件
        String path = "F:\\zht\\code_zht\\small-job\\figure-split-sum\\src\\main\\resources\\chinaarea.json";
        String content = FileUtil.readString(path, "UTF-8");
        Map<String, Object> map = JSONUtil.toBean(content, Map.class);
        String objList = map.get("features").toString();
        List<Map> list = JSONUtil.toList(objList, Map.class);
        StringBuilder sb = new StringBuilder();
        for (Map map1 : list) {
            String string = map1.get("properties").toString();
            Map map2 = JSONUtil.toBean(string, Map.class);
            Object name = map2.get("name");
            Object center = map2.get("center");
//            System.out.println(name + "  " + center);
            sb.append(name).append(",");
        }
        System.out.println(sb);
    }
}
