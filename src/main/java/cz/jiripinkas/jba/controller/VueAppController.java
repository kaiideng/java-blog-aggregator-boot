package cz.jiripinkas.jba.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/vue")
public class VueAppController {

    @GetMapping("")
    public String vueApp(Model model) {
        // Add any necessary model attributes here
        return "vue-app";
    }

    @GetMapping("/api/articles")
    @ResponseBody
    public List<Map<String, Object>> getArticles() {
        // Mock data - replace with actual database query
        return IntStream.range(1, 11)
                .mapToObj(i -> {
                    Map<String, Object> article = new HashMap<>();
                    article.put("id", i);
                    article.put("title", "Java Article " + i);
                    article.put("content", "This is the content of Java Article " + i + ". It contains valuable information about Java programming.");
                    article.put("author", "Author " + (i % 3 + 1));
                    article.put("publishDate", "2023-0" + (i % 9 + 1) + "-" + (i % 28 + 1));
                    article.put("tags", List.of("Java", "Programming", "Article"));
                    return article;
                })
                .collect(Collectors.toList());
    }

    @GetMapping("/api/code-snippets")
    @ResponseBody
    public List<Map<String, Object>> getCodeSnippets() {
        // Mock data - replace with actual database query
        List<Map<String, Object>> codeSnippets = List.of(
                Map.of(
                        "id", 1,
                        "title", "Hello World in Java",
                        "code", "public class HelloWorld {\n    public static void main(String[] args) {\n        System.out.println(\"Hello, World!\");\n    }\n}",
                        "language", "java",
                        "description", "A simple Hello World program in Java.",
                        "runnable", true
                ),
                Map.of(
                        "id", 2,
                        "title", "Spring Boot REST Controller",
                        "code", "@RestController\n@RequestMapping(\"/api\")\npublic class GreetingController {\n    @GetMapping(\"/greeting\")\n    public String greeting(@RequestParam(name = \"name\", defaultValue = \"World\") String name) {\n        return String.format(\"Hello, %s!\", name);\n    }\n}",
                        "language", "java",
                        "description", "A simple REST controller in Spring Boot.",
                        "runnable", false
                ),
                Map.of(
                        "id", 3,
                        "title", "Java Stream API Example",
                        "code", "import java.util.Arrays;\nimport java.util.List;\nimport java.util.stream.Collectors;\n\npublic class StreamExample {\n    public static void main(String[] args) {\n        List<String> names = Arrays.asList(\"John\", \"Jane\", \"Bob\", \"Alice\");\n        List<String> upperCaseNames = names.stream()\n                .map(String::toUpperCase)\n                .collect(Collectors.toList());\n        System.out.println(upperCaseNames);\n    }\n}",
                        "language", "java",
                        "description", "An example of using Java Stream API to transform a list of names.",
                        "runnable", true
                )
        );
        return codeSnippets;
    }

    @GetMapping("/api/knowledge-cards")
    @ResponseBody
    public List<Map<String, Object>> getKnowledgeCards() {
        // Mock data - replace with actual database query
        List<Map<String, Object>> knowledgeCards = List.of(
                Map.of(
                        "id", 1,
                        "title", "Dependency Injection",
                        "content", "Dependency Injection (DI) is a design pattern that allows objects to receive dependencies from external sources rather than creating them themselves. This promotes loose coupling and easier testing.",
                        "category", "Spring"
                ),
                Map.of(
                        "id", 2,
                        "title", "Java Stream API",
                        "content", "The Java Stream API is a powerful tool for processing sequences of elements in a functional style. It provides a declarative way to filter, map, and reduce data.",
                        "category", "Java"
                ),
                Map.of(
                        "id", 3,
                        "title", "RESTful Web Services",
                        "content", "RESTful Web Services are web services that follow the Representational State Transfer (REST) architectural style. They use HTTP methods to perform operations on resources.",
                        "category", "Web Services"
                ),
                Map.of(
                        "id", 4,
                        "title", "Spring Boot Auto-Configuration",
                        "content", "Spring Boot Auto-Configuration automatically configures your Spring application based on the dependencies you have added. It reduces the amount of boilerplate code you need to write.",
                        "category", "Spring Boot"
                ),
                Map.of(
                        "id", 5,
                        "title", "Java Lambda Expressions",
                        "content", "Lambda expressions are a feature of Java 8 that allow you to write anonymous functions. They are commonly used with functional interfaces and the Stream API.",
                        "category", "Java"
                )
        );
        return knowledgeCards;
    }

    @GetMapping("/api/user-preferences")
    @ResponseBody
    public Map<String, Object> getUserPreferences() {
        // Mock data - replace with actual user preferences from database
        return Map.of(
                "theme", "light",
                "fontSize", "medium",
                "favoriteCategories", List.of("Java", "Spring", "Web Services"),
                "readingSpeed", 250
        );
    }

    @GetMapping("/api/reading-history")
    @ResponseBody
    public List<Map<String, Object>> getReadingHistory() {
        // Mock data - replace with actual reading history from database
        return IntStream.range(1, 11)
                .mapToObj(i -> {
                    Map<String, Object> historyItem = new HashMap<>();
                    historyItem.put("id", i);
                    historyItem.put("articleId", i % 10 + 1);
                    historyItem.put("articleTitle", "Java Article " + (i % 10 + 1));
                    historyItem.put("date", "2023-0" + (i % 9 + 1) + "-" + (i % 28 + 1));
                    historyItem.put("duration", 30 + (i % 30));
                    historyItem.put("progress", 80 + (i % 20));
                    return historyItem;
                })
                .collect(Collectors.toList());
    }
}