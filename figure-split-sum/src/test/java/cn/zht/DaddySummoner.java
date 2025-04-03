package cn.zht;

public class DaddySummoner {
    public static void main(String[] args) {
        summonFather("代码写不动了");
        summonFather("工资花光了");
        summonFather("人生迷茫了");
    }

    public static void summonFather(String reason) {
        System.out.println("爹！" + reason + "，快来救我！");

        if ("代码写不动了".equals(reason)) {
            System.out.println("父亲：来，我教你写递归。");
        } else if ("工资花光了".equals(reason)) {
            System.out.println("父亲：这月生活费没了？自己想办法！");
        } else if ("人生迷茫了".equals(reason)) {
            System.out.println("父亲：先别管这些，买房了吗？");
        } else {
            System.out.println("父亲：爹也救不了你了……");
        }
    }
}
