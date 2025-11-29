package com.project.management.cache;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 通用缓存服务
 * 使用Hutool工具封装Redis缓存操作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 默认过期时间（秒）- 2小时
     */
    private static final long DEFAULT_EXPIRE_TIME = 2 * 60 * 60;

    /**
     * 缓存对象
     *
     * @param key   缓存键
     * @param value 缓存值
     */
    public void set(String key, Object value) {
        set(key, value, DEFAULT_EXPIRE_TIME);
    }

    /**
     * 缓存对象，并设置过期时间
     *
     * @param key        缓存键
     * @param value      缓存值
     * @param expireTime 过期时间（秒）
     */
    public void set(String key, Object value, long expireTime) {
        if (StrUtil.isBlank(key) || value == null) {
            log.warn("缓存键或值为空，跳过缓存");
            return;
        }
        
        try {
            redisTemplate.opsForValue().set(key, value, expireTime, TimeUnit.SECONDS);
            log.debug("缓存成功: key={}, expireTime={}s", key, expireTime);
        } catch (Exception e) {
            log.error("缓存失败: key={}", key, e);
        }
    }

    /**
     * 获取缓存对象
     *
     * @param key 缓存键
     * @return 缓存值
     */
    public Object get(String key) {
        if (StrUtil.isBlank(key)) {
            return null;
        }
        
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("获取缓存失败: key={}", key, e);
            return null;
        }
    }

    /**
     * 获取缓存对象并转换为指定类型
     *
     * @param key   缓存键
     * @param clazz 目标类型
     * @return 缓存值
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        Object value = get(key);
        if (value == null) {
            return null;
        }
        
        try {
            if (clazz.isInstance(value)) {
                return (T) value;
            }
            // 使用Hutool进行类型转换
            String jsonStr = JSONUtil.toJsonStr(value);
            return JSONUtil.toBean(jsonStr, clazz);
        } catch (Exception e) {
            log.error("缓存对象类型转换失败: key={}, targetClass={}", key, clazz.getName(), e);
            return null;
        }
    }

    /**
     * 删除缓存
     *
     * @param key 缓存键
     */
    public void delete(String key) {
        if (StrUtil.isBlank(key)) {
            return;
        }
        
        try {
            redisTemplate.delete(key);
            log.debug("删除缓存: key={}", key);
        } catch (Exception e) {
            log.error("删除缓存失败: key={}", key, e);
        }
    }

    /**
     * 批量删除缓存
     *
     * @param keys 缓存键集合
     */
    public void delete(Collection<String> keys) {
        if (CollUtil.isEmpty(keys)) {
            return;
        }
        
        try {
            redisTemplate.delete(keys);
            log.debug("批量删除缓存: keys={}", keys);
        } catch (Exception e) {
            log.error("批量删除缓存失败: keys={}", keys, e);
        }
    }

    /**
     * 删除匹配模式的所有缓存
     *
     * @param pattern 匹配模式
     */
    public void deletePattern(String pattern) {
        if (StrUtil.isBlank(pattern)) {
            return;
        }
        
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (CollUtil.isNotEmpty(keys)) {
                redisTemplate.delete(keys);
                log.debug("删除匹配模式的缓存: pattern={}, count={}", pattern, keys.size());
            }
        } catch (Exception e) {
            log.error("删除匹配模式的缓存失败: pattern={}", pattern, e);
        }
    }

    /**
     * 检查缓存是否存在
     *
     * @param key 缓存键
     * @return 是否存在
     */
    public boolean exists(String key) {
        if (StrUtil.isBlank(key)) {
            return false;
        }
        
        try {
            Boolean result = redisTemplate.hasKey(key);
            return result != null && result;
        } catch (Exception e) {
            log.error("检查缓存是否存在失败: key={}", key, e);
            return false;
        }
    }

    /**
     * 设置缓存过期时间
     *
     * @param key        缓存键
     * @param expireTime 过期时间（秒）
     * @return 是否成功
     */
    public boolean expire(String key, long expireTime) {
        if (StrUtil.isBlank(key)) {
            return false;
        }
        
        try {
            Boolean result = redisTemplate.expire(key, expireTime, TimeUnit.SECONDS);
            return result != null && result;
        } catch (Exception e) {
            log.error("设置缓存过期时间失败: key={}", key, e);
            return false;
        }
    }

    /**
     * 获取缓存剩余过期时间（秒）
     *
     * @param key 缓存键
     * @return 剩余时间（秒），-1表示永久有效，-2表示不存在
     */
    public long getExpire(String key) {
        if (StrUtil.isBlank(key)) {
            return -2;
        }
        
        try {
            Long result = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            return result != null ? result : -2;
        } catch (Exception e) {
            log.error("获取缓存过期时间失败: key={}", key, e);
            return -2;
        }
    }

    /**
     * 缓存List
     *
     * @param key  缓存键
     * @param list 列表数据
     */
    public <T> void setList(String key, List<T> list) {
        setList(key, list, DEFAULT_EXPIRE_TIME);
    }

    /**
     * 缓存List，并设置过期时间
     *
     * @param key        缓存键
     * @param list       列表数据
     * @param expireTime 过期时间（秒）
     */
    public <T> void setList(String key, List<T> list, long expireTime) {
        if (StrUtil.isBlank(key) || CollUtil.isEmpty(list)) {
            return;
        }
        
        try {
            redisTemplate.opsForList().rightPushAll(key, list.toArray());
            expire(key, expireTime);
            log.debug("缓存List成功: key={}, size={}", key, list.size());
        } catch (Exception e) {
            log.error("缓存List失败: key={}", key, e);
        }
    }

    /**
     * 获取缓存List
     *
     * @param key 缓存键
     * @return 列表数据
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> getList(String key) {
        if (StrUtil.isBlank(key)) {
            return null;
        }
        
        try {
            Long size = redisTemplate.opsForList().size(key);
            if (size == null || size == 0) {
                return null;
            }
            
            List<Object> list = redisTemplate.opsForList().range(key, 0, size - 1);
            if (CollUtil.isEmpty(list)) {
                return null;
            }
            
            return list.stream()
                .map(obj -> (T) obj)
                .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取缓存List失败: key={}", key, e);
            return null;
        }
    }
}
