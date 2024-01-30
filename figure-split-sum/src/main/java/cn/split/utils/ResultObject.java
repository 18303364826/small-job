package cn.split.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author zht
 */
public class ResultObject {
    public static final String STATUS = "STATUS";
    public static final String STATUS_OK = "OK";
    public static final String STATUS_ERROR = "ERR";
    public static final String STATUS_ERROR_CODE = "ERRCODE";
    public static final String STATUS_MSG_CODE = "MSGCODE";
    public static final String STATUS_ERROR_MSG = "MSG";
    public static final String STATUS_ERROR_OBJ = "OBJ";
    public static final String DATA = "DATA";
    public static final String TOTAL = "total";
    public static final String VERSION = "SWVERSION";
    public static final String VERSION_STATUS = "SWVERSIONSTATUS";

    public ResultObject() {
    }

    public static Object wrapError() {
        return wrapError(null);
    }

    public static Object wrapError(String msg) {
        Map<String, Object> wrapped = new HashMap<>(16);
        wrapped.put(STATUS, STATUS_ERROR);
        if (null != msg) {
            wrapped.put(STATUS_ERROR_MSG, msg);
        }

        return wrapped;
    }

    public static Object wrapErrorObj(Object obj) {
        Map<String, Object> wrapped = new HashMap<>(16);
        wrapped.put(STATUS, STATUS_ERROR);
        if (null != obj) {
            wrapped.put(STATUS_ERROR_OBJ, obj);
        }

        return wrapped;
    }

    public static Object wrapOk() {
        Map<String, Object> wrapped = new HashMap<>(16);
        wrapped.put(STATUS, STATUS_OK);
        return wrapped;
    }

    public static Object wrapData(Object data) {
        Map<String, Object> wrapped = new HashMap<>(16);
        wrapped.put(STATUS, STATUS_OK);
        wrapped.put(DATA, data);
        return wrapped;
    }

    public static Object wrapError(String msg, String errorcode) {
        Map<String, Object> wrapped = new HashMap<>(16);
        wrapped.put(STATUS, STATUS_ERROR);
        wrapped.put(STATUS_ERROR_CODE, errorcode);
        if (null != msg) {
            wrapped.put(STATUS_ERROR_MSG, msg);
        }

        return wrapped;
    }

    public static Object wrapErrorObj(Object obj, String errorcode) {
        Map<String, Object> wrapped = new HashMap<>(16);
        wrapped.put(STATUS, STATUS_ERROR);
        wrapped.put(STATUS_ERROR_CODE, errorcode);
        if (null != obj) {
            wrapped.put(STATUS_ERROR_MSG, obj);
        }

        return wrapped;
    }

    public static Object wrapTotalData(Object data, long total) {
        Map<String, Object> wrapped = new HashMap<>(16);
        wrapped.put(STATUS, STATUS_OK);
        wrapped.put(DATA, data);
        wrapped.put(TOTAL, total);
        return wrapped;
    }

    public static Object wrapOkMsg(Object msg, String msgcode) {
        Map<String, Object> wrapped = new HashMap<>(16);
        wrapped.put(STATUS, STATUS_OK);
        wrapped.put(STATUS_ERROR_MSG, msg);
        if (msgcode != null) {
            wrapped.put(STATUS_MSG_CODE, msgcode);
        }

        return wrapped;
    }

    public static Object wrapDataMsg(Object data, Object msg, String msgcode) {
        Map<String, Object> wrapped = new HashMap<>(16);
        wrapped.put(STATUS, STATUS_OK);
        wrapped.put(DATA, data);
        wrapped.put(STATUS_ERROR_MSG, msg);
        if (msgcode != null) {
            wrapped.put(STATUS_MSG_CODE, msgcode);
        }

        return wrapped;
    }

    public static Object addversion(String version, Object wrap) {
        Map<String, Object> wrapped = (Map) wrap;
        wrapped.put(VERSION, version);
        return wrapped;
    }
}
