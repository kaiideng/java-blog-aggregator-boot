package cz.jiripinkas.jba.service;

import cz.jiripinkas.jba.entity.Item;
import cz.jiripinkas.jba.entity.User;
import cz.jiripinkas.jba.entity.UserInteractionAnalysis;
import cz.jiripinkas.jba.repository.UserInteractionAnalysisRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserInteractionAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(UserInteractionAnalysisService.class);

    @Autowired
    private UserInteractionAnalysisRepository userInteractionAnalysisRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 互动类型常量
    public static final Integer INTERACTION_TYPE_LIKE = 1;
    public static final Integer INTERACTION_TYPE_DISLIKE = 2;
    public static final Integer INTERACTION_TYPE_COMMENT = 3;
    public static final Integer INTERACTION_TYPE_SHARE = 4;
    public static final Integer INTERACTION_TYPE_COLLECT = 5;
    public static final Integer INTERACTION_TYPE_VIEW = 6;

    /**
     * 记录用户互动行为
     */
    @Transactional
    public void recordUserInteraction(User user, Item item, Integer interactionType) {
        try {
            log.info("记录用户互动行为: 用户ID={}, 文章ID={}, 互动类型={}", user.getId(), item.getId(), interactionType);
            
            // 创建互动记录
            UserInteractionAnalysis interaction = new UserInteractionAnalysis();
            interaction.setUser(user);
            interaction.setItem(item);
            interaction.setInteractionType(interactionType);
            interaction.setInteractionDate(new Date());
            
            // 保存到数据库
            userInteractionAnalysisRepository.save(interaction);
            
            // 更新Redis缓存中的热门内容
            updateHotContentCache(item.getId(), interactionType);
            
            log.info("成功记录用户互动行为");
        } catch (Exception e) {
            log.error("记录用户互动行为失败", e);
        }
    }

    /**
     * 更新Redis缓存中的热门内容
     */
    private void updateHotContentCache(Integer itemId, Integer interactionType) {
        try {
            // 根据互动类型设置不同的权重
            int weight = getInteractionWeight(interactionType);
            
            // 使用Redis的ZINCRBY命令更新热门内容排行榜
            String hotContentKey = "hot_content_ranking";
            redisTemplate.opsForZSet().incrementScore(hotContentKey, itemId.toString(), weight);
            
            // 只保留前100名热门内容
            redisTemplate.opsForZSet().removeRange(hotContentKey, 0, -101);
            
            log.info("成功更新热门内容缓存: 文章ID={}, 权重={}", itemId, weight);
        } catch (Exception e) {
            log.error("更新热门内容缓存失败", e);
        }
    }

    /**
     * 获取互动类型的权重
     */
    private int getInteractionWeight(Integer interactionType) {
        switch (interactionType) {
            case INTERACTION_TYPE_LIKE:
                return 1;
            case INTERACTION_TYPE_DISLIKE:
                return -1;
            case INTERACTION_TYPE_COMMENT:
                return 5;
            case INTERACTION_TYPE_SHARE:
                return 10;
            case INTERACTION_TYPE_COLLECT:
                return 8;
            case INTERACTION_TYPE_VIEW:
                return 1;
            default:
                return 0;
        }
    }

    /**
     * 获取热门内容排行榜
     */
    public List<Integer> getHotContentRanking(int limit) {
        try {
            String hotContentKey = "hot_content_ranking";
            
            // 获取热门内容排行榜，按分数降序排列
            Set<String> hotItemIds = redisTemplate.opsForZSet().reverseRange(hotContentKey, 0, limit - 1);
            
            // 转换为Integer列表
            return hotItemIds.stream()
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取热门内容排行榜失败", e);
            return java.util.Collections.emptyList();
        }
    }

    /**
     * 获取用户互动统计
     */
    public Map<Integer, Long> getUserInteractionStats(Integer userId) {
        try {
            List<UserInteractionAnalysis> interactions = userInteractionAnalysisRepository.findByUserId(userId);
            
            // 按互动类型分组统计
            return interactions.stream()
                    .collect(Collectors.groupingBy(UserInteractionAnalysis::getInteractionType, Collectors.counting()));
        } catch (Exception e) {
            log.error("获取用户互动统计失败", e);
            return java.util.Collections.emptyMap();
        }
    }

    /**
     * 获取文章互动统计
     */
    public Map<Integer, Long> getItemInteractionStats(Integer itemId) {
        try {
            List<UserInteractionAnalysis> interactions = userInteractionAnalysisRepository.findByItemId(itemId);
            
            // 按互动类型分组统计
            return interactions.stream()
                    .collect(Collectors.groupingBy(UserInteractionAnalysis::getInteractionType, Collectors.counting()));
        } catch (Exception e) {
            log.error("获取文章互动统计失败", e);
            return java.util.Collections.emptyMap();
        }
    }

    /**
     * 获取用户互动趋势
     */
    public List<Map<String, Object>> getUserInteractionTrend(Integer userId, Integer days) {
        try {
            // 获取指定天数内的互动记录
            Date startDate = new Date(System.currentTimeMillis() - days * 24 * 60 * 60 * 1000);
            List<UserInteractionAnalysis> interactions = userInteractionAnalysisRepository.findByUserId(userId);
            
            // 过滤指定天数内的互动记录
            interactions = interactions.stream()
                    .filter(interaction -> interaction.getInteractionDate().after(startDate))
                    .collect(Collectors.toList());
            
            // 按日期分组统计
            Map<String, List<UserInteractionAnalysis>> interactionsByDate = interactions.stream()
                    .collect(Collectors.groupingBy(this::formatDate));
            
            // 转换为趋势数据格式
            return interactionsByDate.entrySet().stream()
                    .map(entry -> {
                        Map<String, Object> trendData = new java.util.HashMap<>();
                        trendData.put("date", entry.getKey());
                        
                        // 按互动类型分组统计
                        Map<Integer, Long> interactionStats = entry.getValue().stream()
                                .collect(Collectors.groupingBy(UserInteractionAnalysis::getInteractionType, Collectors.counting()));
                        
                        trendData.put("interactions", interactionStats);
                        return trendData;
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取用户互动趋势失败", e);
            return java.util.Collections.emptyList();
        }
    }

    /**
     * 格式化日期为YYYY-MM-DD格式
     */
    private String formatDate(UserInteractionAnalysis interaction) {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(interaction.getInteractionDate());
    }
}