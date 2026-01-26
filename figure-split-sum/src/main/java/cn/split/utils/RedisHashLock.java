//package cn.split.utils;
//
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.data.redis.core.ValueOperations;
//
//import java.util.UUID;
//
//public class RedisHashLock {
//    private static final String LOCK_FIELD = "lock";
//    private final ThreadLocal<String> lockHolder = new ThreadLocal<>();
//
//    /**
//     * 加锁
//     */
//    public boolean lock(String key, int minutes) throws Exception {
//        RedisTemplate<Object, Object> redisTemplate = (RedisTemplate<Object, Object>) GetRedisAndContext.gethashredisJson().getOperations();
//
//        String lockValue = UUID.randomUUID().toString();
//
//        ValueOperations<Object, Object> valueOps = redisTemplate.opsForValue();
//        Boolean success = valueOps.setIfAbsent(key, lockValue,
//                java.time.Duration.ofMinutes(minutes));
//
//        if (Boolean.TRUE.equals(success)) {
//            lockHolder.set(lockValue);
//            return true;
//        }
//        return false;
//    }
//
//    /**
//     * 释放锁（安全版本）
//     */
//    public boolean unlock(String key) throws Exception {
//        String lockValue = lockHolder.get();
//        if (lockValue == null) {
//            return false; // 没有持有锁
//        }
//
//        RedisTemplate<Object, Object> redisTemplate =
//                (RedisTemplate<Object, Object>) GetRedisAndContext.gethashredisJson().getOperations();
//
//        String luaScript =
//                "if redis.call('GET', KEYS[1]) == ARGV[1] then " +
//                        "   return redis.call('DEL', KEYS[1]) " +
//                        "else " +
//                        "   return 0 " +
//                        "end";
//
//        org.springframework.data.redis.core.script.DefaultRedisScript<Long> script =
//                new org.springframework.data.redis.core.script.DefaultRedisScript<>(
//                        luaScript, Long.class);
//
//        Long result = redisTemplate.execute(script, java.util.Collections.singletonList(key), lockValue);
//
//        if (result != null && result == 1) {
//            lockHolder.remove();
//            return true;
//        }
//        return false;
//    }
//
//    /**
//     * 尝试加锁，带重试机制
//     */
//    public boolean tryLock(String redisKey, int minutes, int maxRetry, long retryInterval)
//            throws Exception {
//        for (int i = 0; i < maxRetry; i++) {
//            if (lock(redisKey, minutes)) {
//                return true;
//            }
//            if (i < maxRetry - 1) {
//                Thread.sleep(retryInterval);
//            }
//        }
//        return false;
//    }
//}