package com.gaokao.cache;

/**
 * Redis Key 统一常量，避免业务代码散落硬编码字符串。
 */
public final class RedisKeyConstants {

    public static final String PREFIX = "gaokao:";

    /** 院校详情缓存：gaokao:university:detail:{id} */
    public static final String UNIVERSITY_DETAIL = PREFIX + "university:detail:";
    /** 院校空值缓存（防穿透）：gaokao:university:null:{id} */
    public static final String UNIVERSITY_NULL = PREFIX + "university:null:";
    /** 院校互斥锁（防击穿）：gaokao:lock:university:{id} */
    public static final String UNIVERSITY_LOCK = PREFIX + "lock:university:";

    private RedisKeyConstants() {
    }

    public static String universityDetail(Long id) {
        return UNIVERSITY_DETAIL + id;
    }

    public static String universityNull(Long id) {
        return UNIVERSITY_NULL + id;
    }

    public static String universityLock(Long id) {
        return UNIVERSITY_LOCK + id;
    }
}
