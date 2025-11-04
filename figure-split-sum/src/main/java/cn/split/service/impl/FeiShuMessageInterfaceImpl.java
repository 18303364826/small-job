//package cn.split.service.impl;
//
//import cn.split.service.FeiShuMessageInterface;
//import com.sw.feishu.service.FeishuMessageModel;
//import com.sw.message.feishu.client.FeishuMessageClient;
//import com.sw.saas.checkcommunication.unit.ResultBean;
//import com.sw.saas.support.GetSqlResultData;
//import com.sw.saas.unit.JsonUtil;
//import com.sw.saas.unit.ResultObject;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import javax.sql.DataSource;
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.InputStream;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
///**
// * 飞书消息接口实现类
// */
//@Service("com.sw.dev.util.service.FeiShuMessageInterfaceImpl")
//public class FeiShuMessageInterfaceImpl implements FeiShuMessageInterface {
//
//    Logger logger = LoggerFactory.getLogger(this.getClass());
//
//    @Autowired
//    DataSource ds;
//    @Autowired
//    GetSqlResultData getSqlResultData;
//    @Autowired(required = false)
//    FeishuMessageClient feishuMessageClient;
//
//    /**
//     * 发送飞书文本消息
//     *
//     * @return 结果
//     * @throws Exception 抛出异常
//     */
//    @Override
//    public Object sendTextMessage() throws Exception {
//        Util.loginfo(logger, "发送飞书文本消息");
//        try {
//            FeishuMessageModel model = new FeishuMessageModel();
//            List<String> mobiles = new ArrayList<>();
//            mobiles.add("18303364826");
//            model.setMobiles(mobiles);
//
//            //文本消息
//            FeishuMessageModel.TextModel textModel = new FeishuMessageModel.TextModel();
//            textModel.setText("这是一个文本消息！");
//            model.setText(textModel);
//            ResultBean sendMessage = feishuMessageClient.sendTextMessage(model);
//            System.out.println("sendMessage = " + sendMessage);
//            return sendMessage;
//        } catch (Exception e) {
//            Util.loginfo(logger, e);
//        }
//        return ResultObject.wrapData("发送消息失败");
//    }
//
//    /**
//     * 发送卡片消息（json卡片）
//     *
//     * @return 结果
//     * @throws Exception 抛出异常
//     */
//    @Override
//    public Object sendJsonCardMessage() throws Exception {
//        Util.loginfo(logger, "发送卡片消息（json卡片）");
//        try {
//            FeishuMessageModel model = new FeishuMessageModel();
//            List<String> mobiles = new ArrayList<>();
//            mobiles.add("18303364826");
//            model.setMobiles(mobiles);
//            model.setInteractive_type("2");
//            File file = new File("F:\\3.png");
//            File file2 = new File("F:\\4.png");
//            FileInputStream fileInputStream = new FileInputStream(file);
//            FileInputStream fileInputStream2 = new FileInputStream(file2);
//            Map<String, InputStream> filemap = new HashMap<>();
//            filemap.put(file.getName(), fileInputStream);
//            filemap.put(file2.getName(), fileInputStream2);
//            model.setInteractivejson("{\"schema\":\"2.0\",\"config\":{\"enable_forward\":false,\"width_mode\":\"compact\",\"style\":{\"text_size\":{\"cus-0\":{\"default\":\"medium\",\"pc\":\"medium\",\"mobile\":\"large\"}},\"color\":{\"cus-0\":{\"light_mode\":\"rgba(5,157,178,0.52)\",\"dark_mode\":\"rgba(78,23,108,0.49)\"}}}},\"card_link\":{\"url\":\"http://sherp.spxsgs.com/saas/sam/login/feishu/?app_id=cli_a74c1164bac0100d&lk_jump_to_browser=true&openfuncid=saldatascreen\",\"android_url\":\"https://mini-pou.spxsgs.com/mini/POU000001/feishu/?app_id=cli_a74c1164bac0100d&lk_jump_to_browser=false&openfuncid=saldatascreen\",\"ios_url\":\"https://mini-pou.spxsgs.com/mini/POU000001/feishu/?app_id=cli_a74c1164bac0100d&lk_jump_to_browser=false&openfuncid=saldatascreen\",\"pc_url\":\"http://sherp.spxsgs.com/saas/sam/login/feishu/?app_id=cli_a74c1164bac0100d&lk_jump_to_browser=true&openfuncid=saldatascreen\"},\"header\":{\"title\":{\"tag\":\"plain_text\",\"content\":\"肉制品供应链可视化\"},\"template\":\"blue\",\"padding\":\"12px 8px 12px 8px\"},"
//                    + "\"body\":{\"elements\":[{\"tag\": \"img\",\"img_key\": \"3.png\",\"scale_type\":\"crop_top\",\"size\":\"282px 560px\"},{\"tag\": \"img\",\"img_key\": \"4.png\",\"scale_type\":\"crop_top\",\"size\":\"282px 560px\"}]}}");
//
//            Util.loginfo(logger, JsonUtil.toJson(model));
//            ResultBean sendMessage = feishuMessageClient.sendInteractiveMessage(model, filemap);
//            return sendMessage;
//        } catch (Exception e) {
//            Util.loginfo(logger, e);
//        }
//        return ResultObject.wrapData("发送消息失败");
//    }
//
//    /**
//     * 发送卡片消息（模板卡片）
//     *
//     * @return 结果
//     * @throws Exception 抛出异常
//     */
//    @Override
//    public Object sendTempCardMessage() throws Exception {
//        Util.loginfo(logger, "发送卡片消息（模板卡片）");
//        try {
//            FeishuMessageModel model = new FeishuMessageModel();
//            List<String> mobiles = new ArrayList<>();
//            mobiles.add("18303364826");
//            model.setMobiles(mobiles);
//
//            model.setInteractive_type("1");
//            FeishuMessageModel.InteractiveModel interactiveModel = new FeishuMessageModel.InteractiveModel();
//            FeishuMessageModel.InteractiveModel.DataModel dataModel = new FeishuMessageModel.InteractiveModel.DataModel();
//            interactiveModel.setType("template");
//            dataModel.setTemplate_id("AAqRpBwlorM4n");
//            Map<String, Object> template_variable = new HashMap<>();
//            Map<String, Object> imagemap = new HashMap<>();
//            imagemap.put("img_key", "img_v3_02lo_50a9c362-4141-48a8-99f0-9bd1522cf0cg");
//            Map<String, Object> keymap2 = new HashMap<>();
//            keymap2.put("zh_cn", "img_v3_02lo_50a9c362-4141-48a8-99f0-9bd1522cf0cg");
//            imagemap.put("i18n_img_key", keymap2);
//            template_variable.put("image1", imagemap);
//
//            dataModel.setTemplate_variable(template_variable);
//            interactiveModel.setData(dataModel);
//            model.setInteractive(interactiveModel);
//            ResultBean sendMessage = feishuMessageClient.sendInteractiveMessage(model, null);
//            return sendMessage;
//        } catch (Exception e) {
//            Util.loginfo(logger, e);
//        }
//        return ResultObject.wrapData("发送消息失败");
//    }
//
//    /**
//     * 发送富文本消息
//     *
//     * @return 结果
//     * @throws Exception 抛出异常
//     */
//    @Override
//    public Object sendRichMessage() throws Exception {
//        Util.loginfo(logger, "发送富文本消息");
//        try {
//            FeishuMessageModel model = new FeishuMessageModel();
//            List<String> mobiles = new ArrayList<>();
//            mobiles.add("18303364826");
//            model.setMobiles(mobiles);
//
//            FeishuMessageModel.PostModel postModel = new FeishuMessageModel.PostModel();
//            FeishuMessageModel.PostModel.Zh_cnModel zh_cnModel = new FeishuMessageModel.PostModel.Zh_cnModel();
//            zh_cnModel.setTitle("DEV需求管理消息提醒-（新开发任务已提交，需要分配开发人员）");
//            List<List<FeishuMessageModel.PostModel.Zh_cnModel.ContentModel>> contentModelsList = new ArrayList<>();
//            List<FeishuMessageModel.PostModel.Zh_cnModel.ContentModel> contentModels = new ArrayList<>();
//            FeishuMessageModel.PostModel.Zh_cnModel.ContentModel contentModel = new FeishuMessageModel.PostModel.Zh_cnModel.ContentModel();
//            contentModel.setTag("text");
//            contentModel.setText("项目名称：erp助手系统\n");
//            FeishuMessageModel.PostModel.Zh_cnModel.ContentModel contentModel2 = new FeishuMessageModel.PostModel.Zh_cnModel.ContentModel();
//            contentModel2.setTag("text");
//            contentModel2.setText("任务概要：erp助手系统erp助手系统erp助手系统erp助手系统erp助手系统erp助手系统erp助手系统erp助手系统");
//
//            contentModels.add(contentModel);
//            contentModels.add(contentModel2);
//            contentModelsList.add(contentModels);
//            zh_cnModel.setContent(contentModelsList);
//            postModel.setZh_cn(zh_cnModel);
//            model.setPost(postModel);
//
//            ResultBean sendMessage = feishuMessageClient.sendPostMessage(model, null);
//            return sendMessage;
//        } catch (Exception e) {
//            Util.loginfo(logger, e);
//        }
//        return ResultObject.wrapData("发送消息失败");
//    }
//}
