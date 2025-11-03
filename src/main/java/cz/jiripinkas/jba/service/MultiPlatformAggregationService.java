package cz.jiripinkas.jba.service;

import cz.jiripinkas.jba.entity.Item;
import cz.jiripinkas.jba.entity.MultiPlatformSource;
import cz.jiripinkas.jba.repository.ItemRepository;
import cz.jiripinkas.jba.repository.MultiPlatformSourceRepository;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.util.EntityUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MultiPlatformAggregationService {

    private static final Logger log = LoggerFactory.getLogger(MultiPlatformAggregationService.class);

    @Autowired
    private MultiPlatformSourceRepository multiPlatformSourceRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private CloseableHttpClient httpClient;

    @Autowired
    private AiAnalysisService aiAnalysisService;

    /**
     * 定时抓取多平台内容
     */
    @Scheduled(fixedDelay = 30 * 60 * 1000) // 每30分钟执行一次
    @Transactional
    public void aggregateMultiPlatformContent() {
        log.info("开始多平台内容聚合");
        
        // 获取所有启用的聚合平台
        List<MultiPlatformSource> enabledSources = multiPlatformSourceRepository.findAll();
        enabledSources = enabledSources.stream()
                .filter(MultiPlatformSource::getEnabled)
                .collect(java.util.stream.Collectors.toList());
        
        // 获取已存在的文章链接，避免重复抓取
        List<String> allLinks = itemRepository.findAllLinks();
        Map<String, Object> allLinksMap = new HashMap<>();
        for (String link : allLinks) {
            allLinksMap.put(link, null);
        }
        
        // 为每个平台抓取内容
        for (MultiPlatformSource source : enabledSources) {
            try {
                log.info("开始抓取平台: {}", source.getPlatformName());
                List<Item> items = fetchContentFromPlatform(source, allLinksMap);
                
                // 保存抓取到的内容
                itemRepository.saveAll(items);
                
                // 使用AI分析内容并生成语义标签
                for (Item item : items) {
                    aiAnalysisService.analyzeContentAndGenerateTags(item);
                }
                
                log.info("成功抓取平台: {}，共{}篇文章", source.getPlatformName(), items.size());
            } catch (Exception e) {
                log.error("抓取平台: {} 失败", source.getPlatformName(), e);
            }
        }
        
        log.info("多平台内容聚合完成");
    }

    /**
     * 从特定平台抓取内容
     */
    private List<Item> fetchContentFromPlatform(MultiPlatformSource source, Map<String, Object> allLinksMap) throws Exception {
        String platformName = source.getPlatformName();
        String apiEndpoint = source.getApiEndpoint();
        
        // 根据平台类型选择不同的抓取策略
        switch (platformName) {
            case "掘金":
                return fetchJuejinContent(apiEndpoint, allLinksMap);
            case "InfoQ":
                return fetchInfoQContent(apiEndpoint, allLinksMap);
            case "Stack Overflow":
                return fetchStackOverflowContent(apiEndpoint, allLinksMap);
            default:
                log.error("不支持的平台类型: {}", platformName);
                return java.util.Collections.emptyList();
        }
    }

    /**
     * 抓取掘金内容
     */
    private List<Item> fetchJuejinContent(String apiEndpoint, Map<String, Object> allLinksMap) throws Exception {
        // 使用HttpClient抓取页面内容
        HttpGet get = new HttpGet(apiEndpoint);
        CloseableHttpResponse response = null;
        String pageContent;
        
        try {
            response = httpClient.execute(get);
            HttpEntity entity = response.getEntity();
            pageContent = EntityUtils.toString(entity, "UTF-8");
        } finally {
            if (response != null) {
                response.close();
            }
        }
        
        // 使用Jsoup解析HTML内容
        Document document = Jsoup.parse(pageContent);
        Elements articleElements = document.select(".entry-list .entry-item");
        
        return articleElements.stream()
                .map(element -> parseJuejinArticle(element, allLinksMap))
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 解析掘金文章
     */
    private Item parseJuejinArticle(Element articleElement, Map<String, Object> allLinksMap) {
        try {
            Element titleElement = articleElement.selectFirst(".title a");
            String title = titleElement.text();
            String link = titleElement.attr("href");
            
            // 避免重复抓取
            if (allLinksMap.containsKey(link)) {
                return null;
            }
            
            Element contentElement = articleElement.selectFirst(".description");
            String description = contentElement.text();
            
            Element authorElement = articleElement.selectFirst(".username");
            String author = authorElement.text();
            
            Element dateElement = articleElement.selectFirst(".time");
            String dateStr = dateElement.attr("data-time");
            Date publishedDate = new Date(Long.parseLong(dateStr) * 1000);
            
            // 创建Item对象
            Item item = new Item();
            item.setTitle(title);
            item.setLink(link);
            item.setDescription(description);
            item.setPublishedDate(publishedDate);
            item.setSavedDate(new Date());
            
            // 设置来源平台信息
            item.setBlog(null); // 多平台聚合的文章没有对应的Blog
            
            return item;
        } catch (Exception e) {
            log.error("解析掘金文章失败", e);
            return null;
        }
    }

    /**
     * 抓取InfoQ内容
     */
    private List<Item> fetchInfoQContent(String apiEndpoint, Map<String, Object> allLinksMap) throws Exception {
        // 使用HttpClient抓取页面内容
        HttpGet get = new HttpGet(apiEndpoint);
        CloseableHttpResponse response = null;
        String pageContent;
        
        try {
            response = httpClient.execute(get);
            HttpEntity entity = response.getEntity();
            pageContent = EntityUtils.toString(entity, "UTF-8");
        } finally {
            if (response != null) {
                response.close();
            }
        }
        
        // 使用Jsoup解析HTML内容
        Document document = Jsoup.parse(pageContent);
        Elements articleElements = document.select(".news_list .news_item");
        
        return articleElements.stream()
                .map(element -> parseInfoQArticle(element, allLinksMap))
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 解析InfoQ文章
     */
    private Item parseInfoQArticle(Element articleElement, Map<String, Object> allLinksMap) {
        try {
            Element titleElement = articleElement.selectFirst(".news_title a");
            String title = titleElement.text();
            String link = titleElement.attr("href");
            
            // 避免重复抓取
            if (allLinksMap.containsKey(link)) {
                return null;
            }
            
            Element contentElement = articleElement.selectFirst(".news_description");
            String description = contentElement.text();
            
            Element authorElement = articleElement.selectFirst(".author_name");
            String author = authorElement != null ? authorElement.text() : "未知作者";
            
            Element dateElement = articleElement.selectFirst(".publish_date");
            String dateStr = dateElement.text();
            Date publishedDate = parseInfoQDate(dateStr);
            
            // 创建Item对象
            Item item = new Item();
            item.setTitle(title);
            item.setLink(link);
            item.setDescription(description);
            item.setPublishedDate(publishedDate);
            item.setSavedDate(new Date());
            
            // 设置来源平台信息
            item.setBlog(null); // 多平台聚合的文章没有对应的Blog
            
            return item;
        } catch (Exception e) {
            log.error("解析InfoQ文章失败", e);
            return null;
        }
    }

    /**
     * 解析InfoQ日期格式
     */
    private Date parseInfoQDate(String dateStr) throws Exception {
        // InfoQ日期格式示例: "2023年05月15日"
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy年MM月dd日");
        return sdf.parse(dateStr);
    }

    /**
     * 抓取Stack Overflow内容
     */
    private List<Item> fetchStackOverflowContent(String apiEndpoint, Map<String, Object> allLinksMap) throws Exception {
        // 使用HttpClient抓取页面内容
        HttpGet get = new HttpGet(apiEndpoint);
        CloseableHttpResponse response = null;
        String pageContent;
        
        try {
            response = httpClient.execute(get);
            HttpEntity entity = response.getEntity();
            pageContent = EntityUtils.toString(entity, "UTF-8");
        } finally {
            if (response != null) {
                response.close();
            }
        }
        
        // 使用Jsoup解析HTML内容
        Document document = Jsoup.parse(pageContent);
        Elements questionElements = document.select(".question-summary");
        
        return questionElements.stream()
                .map(element -> parseStackOverflowQuestion(element, allLinksMap))
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 解析Stack Overflow问题
     */
    private Item parseStackOverflowQuestion(Element questionElement, Map<String, Object> allLinksMap) {
        try {
            Element titleElement = questionElement.selectFirst(".question-hyperlink");
            String title = titleElement.text();
            String link = titleElement.attr("href");
            
            // 避免重复抓取
            if (allLinksMap.containsKey(link)) {
                return null;
            }
            
            // 完整链接
            link = "https://stackoverflow.com" + link;
            
            Element contentElement = questionElement.selectFirst(".excerpt");
            String description = contentElement.text();
            
            Element tagsElement = questionElement.selectFirst(".tags");
            String tags = tagsElement.text();
            
            // 组合描述和标签
            description = description + "\n标签: " + tags;
            
            Element dateElement = questionElement.selectFirst(".relativetime");
            String dateStr = dateElement.attr("title");
            Date publishedDate = parseStackOverflowDate(dateStr);
            
            // 创建Item对象
            Item item = new Item();
            item.setTitle(title);
            item.setLink(link);
            item.setDescription(description);
            item.setPublishedDate(publishedDate);
            item.setSavedDate(new Date());
            
            // 设置来源平台信息
            item.setBlog(null); // 多平台聚合的文章没有对应的Blog
            
            return item;
        } catch (Exception e) {
            log.error("解析Stack Overflow问题失败", e);
            return null;
        }
    }

    /**
     * 解析Stack Overflow日期格式
     */
    private Date parseStackOverflowDate(String dateStr) throws Exception {
        // Stack Overflow日期格式示例: "2023-05-15 14:30:00Z"
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss'Z'");
        sdf.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        return sdf.parse(dateStr);
    }
}