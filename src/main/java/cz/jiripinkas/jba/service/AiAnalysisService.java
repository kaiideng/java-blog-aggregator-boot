package cz.jiripinkas.jba.service;

import cz.jiripinkas.jba.entity.ContentSemanticTag;
import cz.jiripinkas.jba.entity.Item;
import cz.jiripinkas.jba.repository.ContentSemanticTagRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AiAnalysisService.class);

    @Autowired
    private ContentSemanticTagRepository contentSemanticTagRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${openai.api.key}")
    private String openAiApiKey;

    @Value("${openai.api.url}")
    private String openAiApiUrl;

    /**
     * 分析内容并生成语义标签
     */
    @Transactional
    public void analyzeContentAndGenerateTags(Item item) {
        try {
            log.info("开始分析文章: {}", item.getTitle());
            
            // 生成语义标签
            List<String> tags = generateSemanticTags(item.getTitle(), item.getDescription());
            
            // 保存语义标签并建立关联
            saveTagsAndAssociateWithItem(tags, item);
            
            log.info("成功分析文章: {}，生成标签: {}", item.getTitle(), tags);
        } catch (Exception e) {
            log.error("分析文章: {} 失败", item.getTitle(), e);
        }
    }

    /**
     * 使用GPT-3.5 API生成语义标签
     */
    private List<String> generateSemanticTags(String title, String content) throws Exception {
        // 构建请求参数
        String prompt = String.format("请为以下技术文章生成5个以内的语义标签，标签之间用逗号分隔:\n\n标题: %s\n\n内容: %s", title, content);
        
        // 构建API请求
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(openAiApiUrl)
                .queryParam("model", "gpt-3.5-turbo-instruct")
                .queryParam("prompt", prompt)
                .queryParam("max_tokens", 50)
                .queryParam("temperature", 0.5);
        
        // 设置请求头
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.set("Authorization", "Bearer " + openAiApiKey);
        headers.set("Content-Type", "application/json");
        
        // 发送请求
        org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(null, headers);
        org.springframework.http.ResponseEntity<String> response = restTemplate.exchange(
                uriBuilder.toUriString(),
                org.springframework.http.HttpMethod.GET,
                entity,
                String.class
        );
        
        // 解析响应
        String responseBody = response.getBody();
        String tagsStr = parseTagsFromResponse(responseBody);
        
        // 分割标签并去除空格
        return java.util.Arrays.stream(tagsStr.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * 从API响应中解析标签
     */
    private String parseTagsFromResponse(String responseBody) {
        // 解析JSON响应
        try {
            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode rootNode = objectMapper.readTree(responseBody);
            return rootNode.path("choices").get(0).path("text").asText().trim();
        } catch (Exception e) {
            log.error("解析API响应失败", e);
            return "";
        }
    }

    /**
     * 保存标签并建立与文章的关联
     */
    private void saveTagsAndAssociateWithItem(List<String> tags, Item item) {
        List<ContentSemanticTag> semanticTags = new ArrayList<>();
        
        for (String tagName : tags) {
            // 查找或创建标签
            ContentSemanticTag tag = contentSemanticTagRepository.findByTagName(tagName);
            if (tag == null) {
                tag = new ContentSemanticTag();
                tag.setTagName(tagName);
                tag.setTagFrequency(1);
            } else {
                tag.setTagFrequency(tag.getTagFrequency() + 1);
            }
            
            semanticTags.add(tag);
        }
        
        // 保存标签
        contentSemanticTagRepository.saveAll(semanticTags);
        
        // 建立文章与标签的关联
        item.setSemanticTags(semanticTags);
    }
}