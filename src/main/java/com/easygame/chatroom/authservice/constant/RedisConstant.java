package com.easygame.chatroom.authservice.constant;

public class RedisConstant {

    public final static String REDIS_KEY_ACCESS_TOKEN = "auth:access:%s";

    public final static String REDIS_KEY_REFRESH_TOKEN = "auth:refresh:%s";

    public final static String REDIS_KEY_BLACKLIST_TOKEN = "auth:token:blacklist:%s";

    /** auth:access:<租户号>:<平台token> */
    public final static String REID_KEY_CHAR_ACCESS_TOKEN = "auth:access:%s:%s";
}
