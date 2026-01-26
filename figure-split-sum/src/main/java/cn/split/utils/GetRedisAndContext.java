////
//// Source code recreated from a .class file by IntelliJ IDEA
//// (powered by FernFlower decompiler)
////
//
//package cn.split.utils;
//
//import com.fasterxml.jackson.annotation.PropertyAccessor;
//import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;
//import com.fasterxml.jackson.databind.DeserializationFeature;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.ObjectMapper.DefaultTyping;
//import org.springframework.beans.BeansException;
//import org.springframework.beans.factory.InitializingBean;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.config.BeanPostProcessor;
//import org.springframework.context.ApplicationContext;
//import org.springframework.context.ApplicationContextAware;
//import org.springframework.data.redis.connection.RedisConnectionFactory;
//import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
//import org.springframework.data.redis.core.HashOperations;
//import org.springframework.data.redis.core.ListOperations;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.data.redis.core.SetOperations;
//import org.springframework.data.redis.core.ValueOperations;
//import org.springframework.data.redis.core.ZSetOperations;
//import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
//import org.springframework.data.redis.serializer.StringRedisSerializer;
//import org.springframework.stereotype.Component;
//
//@Component("com.sw.saas.unit.GetRedisAndContext")
//public class GetRedisAndContext implements InitializingBean, ApplicationContextAware, BeanPostProcessor {
//    @Autowired(
//            required = false
//    )
//    RedisConnectionFactory redisConnectionFactory;
//    static RedisTemplate<Object, Object> redisTemplate = null;
//    static RedisTemplate<String, Object> redisTemplateStringkey = null;
//    static RedisTemplate<Object, Object> redisTemplateDefault = null;
//    static ApplicationContext context;
//
//    public void afterPropertiesSet() throws Exception {
//        if (this.redisConnectionFactory != null && this.redisConnectionFactory instanceof LettuceConnectionFactory) {
//            LettuceConnectionFactory c = (LettuceConnectionFactory) this.redisConnectionFactory;
//            c.setValidateConnection(true);
//        }
//
//        this.initredis();
//    }
//
//    private void initredis() {
//        if (redisTemplate == null) {
//            redisTemplate = new RedisTemplate();
//        }
//
//        redisTemplate.setConnectionFactory(this.redisConnectionFactory);
//        redisTemplate.setKeySerializer(new StringRedisSerializer());
//        redisTemplate.afterPropertiesSet();
//        if (redisTemplateStringkey == null) {
//            redisTemplateStringkey = new RedisTemplate();
//        }
//
//        redisTemplateStringkey.setConnectionFactory(this.redisConnectionFactory);
//        redisTemplateStringkey.setKeySerializer(new StringRedisSerializer());
//        redisTemplateStringkey.afterPropertiesSet();
//        if (redisTemplateDefault == null) {
//            redisTemplateDefault = new RedisTemplate();
//        }
//
//        redisTemplateDefault.setConnectionFactory(this.redisConnectionFactory);
//        redisTemplateDefault.setKeySerializer(new StringRedisSerializer());
//        redisTemplateDefault.afterPropertiesSet();
//    }
//
//    public static RedisTemplate<Object, Object> redisTemplateDefault() {
//        return redisTemplateDefault;
//    }
//
//    public static RedisTemplate<String, Object> redisTemplateStringkeyJson() {
//        Jackson2JsonRedisSerializer jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer(Object.class);
//        ObjectMapper objectMapper = new ObjectMapper();
//        objectMapper.setVisibility(PropertyAccessor.ALL, Visibility.ANY);
//        objectMapper.enableDefaultTyping(DefaultTyping.NON_FINAL);
//        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//        jackson2JsonRedisSerializer.setObjectMapper(objectMapper);
//        redisTemplateStringkey.setValueSerializer(jackson2JsonRedisSerializer);
//        return redisTemplateStringkey;
//    }
//
//    public static RedisTemplate<Object, Object> redisTemplateJson() {
//        Jackson2JsonRedisSerializer jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer(Object.class);
//        ObjectMapper objectMapper = new ObjectMapper();
//        objectMapper.setVisibility(PropertyAccessor.ALL, Visibility.ANY);
//        objectMapper.enableDefaultTyping(DefaultTyping.NON_FINAL);
//        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//        jackson2JsonRedisSerializer.setObjectMapper(objectMapper);
//        redisTemplate.setValueSerializer(jackson2JsonRedisSerializer);
//        return redisTemplate;
//    }
//
//    public static ListOperations<Object, Object> getlistredisJson() {
//        return redisTemplateJson().opsForList();
//    }
//
//    public static HashOperations<Object, Object, Object> gethashredisJson() {
//        return redisTemplateJson().opsForHash();
//    }
//
//    public static SetOperations<Object, Object> getsetredisJson() {
//        return redisTemplateJson().opsForSet();
//    }
//
//    public static ZSetOperations<Object, Object> getzsetredisJson() {
//        return redisTemplateJson().opsForZSet();
//    }
//
//    public static ValueOperations<Object, Object> getvalueredisJson() {
//        return redisTemplateJson().opsForValue();
//    }
//
//    public static ListOperations<String, Object> getsklistredisJson() {
//        return redisTemplateStringkeyJson().opsForList();
//    }
//
//    public static HashOperations<String, Object, Object> getskhashredisJson() {
//        return redisTemplateStringkeyJson().opsForHash();
//    }
//
//    public static SetOperations<String, Object> getsksetredisJson() {
//        return redisTemplateStringkeyJson().opsForSet();
//    }
//
//    public static ZSetOperations<String, Object> getskzsetredisJson() {
//        return redisTemplateStringkeyJson().opsForZSet();
//    }
//
//    public static ValueOperations<String, Object> getskvalueredisJson() {
//        return redisTemplateStringkeyJson().opsForValue();
//    }
//
//    public static RedisTemplate<String, Object> redisTemplateStringkey() {
//        StringRedisSerializer stringserializer = new StringRedisSerializer();
//        redisTemplateStringkey.setValueSerializer(stringserializer);
//        return redisTemplateStringkey;
//    }
//
//    public static RedisTemplate<Object, Object> redisTemplate() {
//        StringRedisSerializer stringserializer = new StringRedisSerializer();
//        redisTemplate.setValueSerializer(stringserializer);
//        return redisTemplate;
//    }
//
//    public static ListOperations<Object, Object> getlistredis() {
//        return redisTemplate().opsForList();
//    }
//
//    public static HashOperations<Object, Object, Object> gethashredis() {
//        return redisTemplate().opsForHash();
//    }
//
//    public static SetOperations<Object, Object> getsetredis() {
//        return redisTemplate().opsForSet();
//    }
//
//    public static ZSetOperations<Object, Object> getzsetredis() {
//        return redisTemplate().opsForZSet();
//    }
//
//    public static ValueOperations<Object, Object> getvalueredis() {
//        return redisTemplate().opsForValue();
//    }
//
//    public static ListOperations<String, Object> getsklistredis() {
//        return redisTemplateStringkey().opsForList();
//    }
//
//    public static HashOperations<String, Object, Object> getskhashredis() {
//        return redisTemplateStringkey().opsForHash();
//    }
//
//    public static SetOperations<String, Object> getsksetredis() {
//        return redisTemplateStringkey().opsForSet();
//    }
//
//    public static ZSetOperations<String, Object> getskzsetredis() {
//        return redisTemplateStringkey().opsForZSet();
//    }
//
//    public static ValueOperations<String, Object> getskvalueredis() {
//        return redisTemplateStringkey().opsForValue();
//    }
//
//    public static ApplicationContext getContext() {
//        return context;
//    }
//
//    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
//        context = applicationContext;
//    }
//}
