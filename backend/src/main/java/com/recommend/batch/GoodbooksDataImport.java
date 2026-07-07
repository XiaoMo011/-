package com.recommend.batch;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Goodbooks-10k 公开数据集导入工具
 *
 * 数据来源：https://www.kaggle.com/datasets/zygmunt/goodbooks-10k
 *
 * CSV → 数据库映射关系：
 *   books.csv      (10,000条)   → item 表
 *   ratings.csv    (~6,000,000) → rating 表 + 衍生 user_behavior
 *   book_tags.csv  (~1,000,000) → item.tags / item.category / user_profile
 *   tags.csv       (34,252)     → 标签名称字典
 *   to_read.csv    (~912,000)   → user_behavior(collect)
 *
 * 运行方式：
 *   1. IDE中直接运行 main 方法
 *   2. mvn compile exec:java -Dexec.mainClass="com.recommend.batch.GoodbooksDataImport"
 *
 * @author recommend-system
 */
public class GoodbooksDataImport {

    // ======================== 数据库配置 ========================
    static final String JDBC_URL = "jdbc:mysql://localhost:3306/recommend_db"
            + "?useUnicode=true&characterEncoding=utf-8&useSSL=false"
            + "&serverTimezone=Asia/Shanghai&rewriteBatchedStatements=true";
    static final String DB_USER = "root";
    static final String DB_PASS = "123456";

    // ======================== 数据目录配置 ========================
    static final String[] DATA_DIRS = { "../data/", "./data/", "data/" };

    // ======================== 导入规模控制 ========================
    static final int MAX_USERS = 2000;        // 取评分最多的前N个用户
    static final int BATCH_SIZE = 2000;        // JDBC批量插入大小
    static final boolean IMPORT_ALL_ITEMS = true;  // 导入全部10K图书

    // ======================== 标签→类别映射 ========================
    // 将Goodreads英文标签映射到中文类别
    static final Map<String, String> TAG_TO_CATEGORY = new LinkedHashMap<>();
    static {
        // 科幻类
        TAG_TO_CATEGORY.put("science-fiction", "科幻");
        TAG_TO_CATEGORY.put("fantasy", "科幻");
        TAG_TO_CATEGORY.put("sci-fi", "科幻");
        TAG_TO_CATEGORY.put("dystopia", "科幻");
        TAG_TO_CATEGORY.put("dystopian", "科幻");
        TAG_TO_CATEGORY.put("space-opera", "科幻");
        TAG_TO_CATEGORY.put("cyberpunk", "科幻");
        TAG_TO_CATEGORY.put("steampunk", "科幻");
        TAG_TO_CATEGORY.put("paranormal", "科幻");
        TAG_TO_CATEGORY.put("urban-fantasy", "科幻");
        TAG_TO_CATEGORY.put("magic", "科幻");
        TAG_TO_CATEGORY.put("aliens", "科幻");
        TAG_TO_CATEGORY.put("time-travel", "科幻");
        TAG_TO_CATEGORY.put("post-apocalyptic", "科幻");

        // 文学类
        TAG_TO_CATEGORY.put("fiction", "文学");
        TAG_TO_CATEGORY.put("classics", "文学");
        TAG_TO_CATEGORY.put("literature", "文学");
        TAG_TO_CATEGORY.put("contemporary", "文学");
        TAG_TO_CATEGORY.put("literary-fiction", "文学");
        TAG_TO_CATEGORY.put("novels", "文学");
        TAG_TO_CATEGORY.put("adult-fiction", "文学");
        TAG_TO_CATEGORY.put("short-stories", "文学");
        TAG_TO_CATEGORY.put("poetry", "文学");
        TAG_TO_CATEGORY.put("drama", "文学");
        TAG_TO_CATEGORY.put("romance", "文学");
        TAG_TO_CATEGORY.put("chick-lit", "文学");
        TAG_TO_CATEGORY.put("womens-fiction", "文学");
        TAG_TO_CATEGORY.put("historical-fiction", "文学");
        TAG_TO_CATEGORY.put("young-adult", "文学");
        TAG_TO_CATEGORY.put("ya", "文学");
        TAG_TO_CATEGORY.put("childrens", "文学");
        TAG_TO_CATEGORY.put("children", "文学");
        TAG_TO_CATEGORY.put("middle-grade", "文学");
        TAG_TO_CATEGORY.put("picture-books", "文学");
        TAG_TO_CATEGORY.put("fairy-tales", "文学");

        // 历史类
        TAG_TO_CATEGORY.put("history", "历史");
        TAG_TO_CATEGORY.put("biography", "历史");
        TAG_TO_CATEGORY.put("memoir", "历史");
        TAG_TO_CATEGORY.put("autobiography", "历史");
        TAG_TO_CATEGORY.put("non-fiction", "历史");
        TAG_TO_CATEGORY.put("historical", "历史");
        TAG_TO_CATEGORY.put("war", "历史");
        TAG_TO_CATEGORY.put("world-war-ii", "历史");
        TAG_TO_CATEGORY.put("politics", "历史");
        TAG_TO_CATEGORY.put("military", "历史");
        TAG_TO_CATEGORY.put("ancient", "历史");
        TAG_TO_CATEGORY.put("medieval", "历史");

        // 计算机类
        TAG_TO_CATEGORY.put("computer-science", "计算机");
        TAG_TO_CATEGORY.put("programming", "计算机");
        TAG_TO_CATEGORY.put("technology", "计算机");
        TAG_TO_CATEGORY.put("tech", "计算机");
        TAG_TO_CATEGORY.put("coding", "计算机");
        TAG_TO_CATEGORY.put("software", "计算机");
        TAG_TO_CATEGORY.put("computers", "计算机");
        TAG_TO_CATEGORY.put("artificial-intelligence", "计算机");
        TAG_TO_CATEGORY.put("data-science", "计算机");
        TAG_TO_CATEGORY.put("algorithms", "计算机");

        // 经济类
        TAG_TO_CATEGORY.put("economics", "经济");
        TAG_TO_CATEGORY.put("business", "经济");
        TAG_TO_CATEGORY.put("finance", "经济");
        TAG_TO_CATEGORY.put("investing", "经济");
        TAG_TO_CATEGORY.put("money", "经济");
        TAG_TO_CATEGORY.put("management", "经济");
        TAG_TO_CATEGORY.put("entrepreneurship", "经济");
        TAG_TO_CATEGORY.put("marketing", "经济");
        TAG_TO_CATEGORY.put("leadership", "经济");
        TAG_TO_CATEGORY.put("self-help", "经济");

        // 心理学类
        TAG_TO_CATEGORY.put("psychology", "心理学");
        TAG_TO_CATEGORY.put("philosophy", "心理学");
        TAG_TO_CATEGORY.put("mental-health", "心理学");
        TAG_TO_CATEGORY.put("neuroscience", "心理学");
        TAG_TO_CATEGORY.put("sociology", "心理学");
        TAG_TO_CATEGORY.put("mindfulness", "心理学");
        TAG_TO_CATEGORY.put("cognition", "心理学");
        TAG_TO_CATEGORY.put("behavioral", "心理学");

        // 悬疑惊悚
        TAG_TO_CATEGORY.put("mystery", "悬疑");
        TAG_TO_CATEGORY.put("thriller", "悬疑");
        TAG_TO_CATEGORY.put("crime", "悬疑");
        TAG_TO_CATEGORY.put("horror", "悬疑");
        TAG_TO_CATEGORY.put("suspense", "悬疑");
        TAG_TO_CATEGORY.put("detective", "悬疑");
        TAG_TO_CATEGORY.put("murder", "悬疑");
        TAG_TO_CATEGORY.put("noir", "悬疑");

        // 科普类
        TAG_TO_CATEGORY.put("science", "科普");
        TAG_TO_CATEGORY.put("popular-science", "科普");
        TAG_TO_CATEGORY.put("physics", "科普");
        TAG_TO_CATEGORY.put("biology", "科普");
        TAG_TO_CATEGORY.put("mathematics", "科普");
        TAG_TO_CATEGORY.put("chemistry", "科普");
        TAG_TO_CATEGORY.put("astronomy", "科普");
        TAG_TO_CATEGORY.put("environment", "科普");

        // 漫画图像
        TAG_TO_CATEGORY.put("comics", "漫画");
        TAG_TO_CATEGORY.put("graphic-novels", "漫画");
        TAG_TO_CATEGORY.put("manga", "漫画");
        TAG_TO_CATEGORY.put("comic", "漫画");
        TAG_TO_CATEGORY.put("art", "艺术");
        TAG_TO_CATEGORY.put("design", "艺术");
        TAG_TO_CATEGORY.put("photography", "艺术");
        TAG_TO_CATEGORY.put("music", "艺术");

        // 旅行
        TAG_TO_CATEGORY.put("travel", "旅行");
        TAG_TO_CATEGORY.put("adventure", "旅行");
        TAG_TO_CATEGORY.put("exploration", "旅行");
        TAG_TO_CATEGORY.put("survival", "旅行");
    }

    private static final String DEFAULT_CATEGORY = "其他";

    // ======================== 内存数据结构 ========================
    // 标签字典: tag_id → tag_name
    private static final Map<Integer, String> TAG_DICT = new HashMap<>();
    // 书籍标签: goodreads_book_id → List<tag_name> (按count降序)
    private static final Map<Integer, List<String>> BOOK_TAGS = new HashMap<>();
    // 书籍标签原始计数: goodreads_book_id → Map<tag_name, count>
    private static final Map<Integer, Map<String, Integer>> BOOK_TAG_COUNTS = new HashMap<>();
    // book_id → goodreads_book_id 映射（用于画像计算时查找标签）
    private static final Map<Integer, Integer> BOOK_ID_TO_GOODREADS_ID = new HashMap<>();

    // 统计计数器
    private static int userCount = 0;
    private static int itemCount = 0;
    private static int ratingCount = 0;
    private static int behaviorCount = 0;
    private static int profileCount = 0;

    public static void main(String[] args) throws Exception {
        long startTime = System.currentTimeMillis();

        log("============================================");
        log("  Goodbooks-10k 数据集导入工具");
        log("============================================");

        // 1. 定位数据目录
        String dataDir = findDataDir();
        log("数据目录: " + new File(dataDir).getAbsolutePath());

        // 2. 加载标签字典
        log("\n[1/7] 加载标签字典...");
        loadTags(dataDir + "tags.csv");
        log("  加载了 " + TAG_DICT.size() + " 个标签");

        // 3. 加载书籍标签关联
        log("\n[2/7] 加载书籍标签关联...");
        loadBookTags(dataDir + "book_tags.csv");
        log("  加载了 " + BOOK_TAGS.size() + " 本书的标签");

        // 4. 确定要导入的用户集合（取评分最多的前N个用户）
        log("\n[3/7] 统计用户评分数量，筛选Top" + MAX_USERS + "活跃用户...");
        Set<Long> selectedUsers = selectTopUsers(dataDir + "ratings.csv", MAX_USERS);
        log("  选定了 " + selectedUsers.size() + " 个用户");

        // 5. 连接数据库并初始化
        log("\n[4/7] 连接数据库...");
        try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS)) {
            conn.setAutoCommit(false);

            // 清空已有数据
            log("  清空现有数据...");
            clearTables(conn);

            // 6. 导入数据
            log("\n[5/7] 导入数据...");

            // 6a. 用户表
            log("  导入用户...");
            importUsers(conn, selectedUsers);

            // 6b. 物品表（图书）
            log("  导入物品（图书）...");
            importItems(conn, dataDir + "books.csv");

            // 6c. 评分表
            log("  导入评分...");
            importRatings(conn, dataDir + "ratings.csv", selectedUsers);

            // 6d. 用户行为日志
            log("  生成用户行为日志...");
            generateUserBehaviors(conn, dataDir + "ratings.csv",
                    dataDir + "to_read.csv", selectedUsers);

            // 6e. 用户画像
            log("  计算用户画像...");
            computeUserProfiles(conn, selectedUsers);

            conn.commit();
            log("  事务提交成功!");
        }

        // 7. 打印统计
        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
        log("\n[7/7] ============ 导入完成 ============");
        log("  用户数:     " + userCount);
        log("  物品数:     " + itemCount);
        log("  评分数:     " + ratingCount);
        log("  行为日志:   " + behaviorCount);
        log("  用户画像:   " + profileCount);
        log("  总耗时:     " + elapsed + " 秒");
        log("============================================");
    }

    // ==================== CSV解析 ====================

    /**
     * 解析CSV一行，正确处理引号内的逗号
     */
    private static String[] parseCSVLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        fields.add(sb.toString().trim());
        return fields.toArray(new String[0]);
    }

    /**
     * 从CSV字段中去除首尾引号
     */
    private static String stripQuotes(String s) {
        if (s == null || s.isEmpty()) return s;
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1);
        }
        return s;
    }

    // ==================== 目录查找 ====================

    private static String findDataDir() {
        for (String dir : DATA_DIRS) {
            File f = new File(dir);
            if (f.exists() && f.isDirectory()) {
                // 验证是否包含必要文件
                File books = new File(dir + "books.csv");
                if (books.exists()) {
                    return dir;
                }
            }
        }
        throw new RuntimeException("找不到数据目录！请检查 DATA_DIRS 配置。"
                + " 当前尝试的路径: " + Arrays.toString(DATA_DIRS));
    }

    // ==================== 步骤1: 加载标签字典 ====================

    private static void loadTags(String filePath) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), "UTF-8"))) {
            String line = br.readLine(); // 跳过表头
            while ((line = br.readLine()) != null) {
                String[] parts = parseCSVLine(line);
                if (parts.length >= 2) {
                    try {
                        int tagId = Integer.parseInt(parts[0]);
                        String tagName = parts[1].toLowerCase().replaceAll("[^a-z0-9-]", "");
                        TAG_DICT.put(tagId, tagName);
                    } catch (NumberFormatException ignored) { }
                }
            }
        }
    }

    // ==================== 步骤2: 加载书籍标签关联 ====================

    private static void loadBookTags(String filePath) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), "UTF-8"))) {
            String line = br.readLine(); // 跳过表头
            while ((line = br.readLine()) != null) {
                String[] parts = parseCSVLine(line);
                if (parts.length >= 3) {
                    try {
                        int goodreadsBookId = Integer.parseInt(parts[0]);
                        int tagId = Integer.parseInt(parts[1]);
                        int count = Integer.parseInt(parts[2]);

                        String tagName = TAG_DICT.get(tagId);
                        if (tagName != null && !tagName.isEmpty() && tagName.length() > 1) {
                            BOOK_TAGS.computeIfAbsent(goodreadsBookId, k -> new ArrayList<>())
                                    .add(tagName);
                            BOOK_TAG_COUNTS.computeIfAbsent(goodreadsBookId, k -> new HashMap<>())
                                    .put(tagName, count);
                        }
                    } catch (NumberFormatException ignored) { }
                }
            }
        }

        // 对每本书的标签按count降序排序
        for (Map.Entry<Integer, List<String>> entry : BOOK_TAGS.entrySet()) {
            int bookId = entry.getKey();
            Map<String, Integer> counts = BOOK_TAG_COUNTS.get(bookId);
            if (counts != null) {
                entry.getValue().sort((a, b) -> counts.getOrDefault(b, 0)
                        .compareTo(counts.getOrDefault(a, 0)));
            }
        }
    }

    // ==================== 步骤3: 筛选Top用户 ====================

    private static Set<Long> selectTopUsers(String ratingsPath, int maxUsers) throws IOException {
        Map<Long, Integer> userRatingCount = new HashMap<>();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(ratingsPath), "UTF-8"))) {
            br.readLine(); // 跳过表头
            String line;
            int lineCount = 0;
            while ((line = br.readLine()) != null) {
                String[] parts = parseCSVLine(line);
                if (parts.length >= 3) {
                    try {
                        long userId = Long.parseLong(parts[0]);
                        userRatingCount.merge(userId, 1, Integer::sum);
                        lineCount++;
                        if (lineCount % 1000000 == 0) {
                            log("    已扫描 " + (lineCount / 1000000) + "M 条评分...");
                        }
                    } catch (NumberFormatException ignored) { }
                }
            }
        }

        // 按评分数量降序排序，取前maxUsers
        return userRatingCount.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(maxUsers)
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    // ==================== 数据库操作 ====================

    private static void clearTables(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
            stmt.execute("TRUNCATE TABLE user_profile");
            stmt.execute("TRUNCATE TABLE user_behavior");
            stmt.execute("TRUNCATE TABLE rating");
            stmt.execute("TRUNCATE TABLE item");
            stmt.execute("TRUNCATE TABLE recommend_result");
            stmt.execute("TRUNCATE TABLE `user`");
            stmt.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    // ==================== 步骤4a: 导入用户 ====================

    private static void importUsers(Connection conn, Set<Long> userIds) throws SQLException {
        String sql = "INSERT INTO `user` (`id`, `username`, `password`, `email`, `create_time`) "
                + "VALUES (?, ?, ?, ?, ?)";
        // 统一密码: 123456 的 BCrypt 加密
        final String bcryptPassword = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int batch = 0;
            for (Long userId : userIds) {
                ps.setLong(1, userId);
                ps.setString(2, "reader_" + userId);
                ps.setString(3, bcryptPassword);
                ps.setString(4, "reader" + userId + "@bookmail.com");
                ps.setString(5, LocalDateTime.now()
                        .minusDays(ThreadLocalRandom.current().nextInt(1, 365))
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                ps.addBatch();

                if (++batch % BATCH_SIZE == 0) {
                    ps.executeBatch();
                    ps.clearBatch();
                    log("    已插入 " + batch + " 个用户...");
                }
            }
            ps.executeBatch(); // 剩余数据
            userCount = batch;
        }
    }

    // ==================== 步骤4b: 导入物品（图书） ====================

    private static void importItems(Connection conn, String booksPath) throws IOException, SQLException {
        String sql = "INSERT INTO `item` (`id`, `title`, `category`, `tags`, `price`, "
                + "`cover_url`, `description`, `author`, `publish_date`, "
                + "`avg_score`, `rating_count`, `create_time`) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        int skipped = 0;
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(booksPath), "UTF-8"));
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String line = br.readLine(); // 跳过表头
            String[] header = parseCSVLine(line);
            // 构建列名→索引映射
            Map<String, Integer> colIndex = new HashMap<>();
            for (int i = 0; i < header.length; i++) {
                colIndex.put(header[i], i);
            }

            int batch = 0;
            while ((line = br.readLine()) != null) {
                String[] parts = parseCSVLine(line);
                if (parts.length < header.length) continue;

                try {
                    int bookId = Integer.parseInt(parts[colIndex.get("book_id")]);
                    int goodreadsBookId = Integer.parseInt(parts[colIndex.get("goodreads_book_id")]);
                    String title = stripQuotes(parts[colIndex.get("title")]);
                    String authors = stripQuotes(parts[colIndex.get("authors")]);
                    String imageUrl = stripQuotes(parts[colIndex.get("image_url")]);
                    String pubYearStr = parts[colIndex.get("original_publication_year")];
                    String avgRatingStr = parts[colIndex.get("average_rating")];
                    String ratingsCountStr = parts[colIndex.get("ratings_count")];

                    // 保存book_id→goodreads_book_id映射（用于后续画像计算）
                    BOOK_ID_TO_GOODREADS_ID.put(bookId, goodreadsBookId);

                    // 确定类别和标签
                    String category = determineCategory(goodreadsBookId);
                    String tags = determineTags(goodreadsBookId);

                    // 生成价格 (基于类别和评分数的合理随机价格)
                    BigDecimal price = generatePrice(category, avgRatingStr, ratingsCountStr);

                    // 出版日期
                    LocalDate publishDate = parseYear(pubYearStr);

                    // 评分
                    double avgScore = 0.0;
                    int ratingCount = 0;
                    try { avgScore = Double.parseDouble(avgRatingStr); } catch (Exception ignored) { }
                    try { ratingCount = Integer.parseInt(ratingsCountStr); } catch (Exception ignored) { }

                    // 描述：从标题和作者拼接
                    String description = "《" + title + "》" + (authors.isEmpty() ? "" : " by " + authors);

                    ps.setInt(1, bookId);
                    ps.setString(2, truncate(title, 200));
                    ps.setString(3, category);
                    ps.setString(4, truncate(tags, 500));
                    ps.setBigDecimal(5, price);
                    ps.setString(6, imageUrl);
                    ps.setString(7, description);
                    ps.setString(8, truncate(authors, 100));
                    ps.setObject(9, publishDate);
                    ps.setDouble(10, avgScore);
                    ps.setInt(11, ratingCount);
                    ps.setString(12, LocalDateTime.now()
                            .minusDays(ThreadLocalRandom.current().nextInt(100, 2000))
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

                    ps.addBatch();

                    if (++batch % BATCH_SIZE == 0) {
                        ps.executeBatch();
                        ps.clearBatch();
                        log("    已导入 " + batch + " 本图书...");
                    }
                } catch (Exception e) {
                    skipped++;
                    if (skipped <= 5) {
                        System.err.println("  跳过图书解析错误: " + e.getMessage());
                    }
                }
            }
            ps.executeBatch();
            itemCount = batch;
            if (skipped > 0) {
                log("  跳过了 " + skipped + " 条无效图书记录");
            }
        }
    }

    /**
     * 根据图书的Goodreads标签确定中文类别
     */
    private static String determineCategory(int goodreadsBookId) {
        List<String> tags = BOOK_TAGS.get(goodreadsBookId);
        if (tags == null || tags.isEmpty()) {
            return DEFAULT_CATEGORY;
        }
        // 取该图书频次最高的标签，映射到类别
        for (String tag : tags) {
            String category = TAG_TO_CATEGORY.get(tag);
            if (category != null) {
                return category;
            }
        }
        return DEFAULT_CATEGORY;
    }

    /**
     * 取图书的前5个标签，用逗号连接
     */
    private static String determineTags(int goodreadsBookId) {
        List<String> tags = BOOK_TAGS.get(goodreadsBookId);
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        return tags.stream()
                .limit(5)
                .collect(Collectors.joining(","));
    }

    /**
     * 根据类别和热度生成合理价格
     */
    private static BigDecimal generatePrice(String category, String avgRatingStr, String ratingsCountStr) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        double basePrice;

        switch (category) {
            case "计算机": basePrice = 69 + rnd.nextDouble() * 100; break;   // 69-169
            case "经济":   basePrice = 39 + rnd.nextDouble() * 60;  break;   // 39-99
            case "心理学": basePrice = 35 + rnd.nextDouble() * 55;  break;   // 35-90
            case "科幻":   basePrice = 35 + rnd.nextDouble() * 45;  break;   // 35-80
            case "历史":   basePrice = 39 + rnd.nextDouble() * 70;  break;   // 39-109
            case "科普":   basePrice = 39 + rnd.nextDouble() * 60;  break;   // 39-99
            case "艺术":   basePrice = 49 + rnd.nextDouble() * 80;  break;   // 49-129
            case "文学":   basePrice = 28 + rnd.nextDouble() * 40;  break;   // 28-68
            case "悬疑":   basePrice = 32 + rnd.nextDouble() * 35;  break;   // 32-67
            default:       basePrice = 29 + rnd.nextDouble() * 70;  break;   // 29-99
        }

        // 热门书稍微贵一点
        try {
            int rc = Integer.parseInt(ratingsCountStr);
            if (rc > 100000) basePrice *= 1.15;
        } catch (Exception ignored) { }

        return BigDecimal.valueOf(basePrice).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 将出版年份字符串转换为日期（取该年1月1日）
     */
    private static LocalDate parseYear(String yearStr) {
        if (yearStr == null || yearStr.isEmpty() || "null".equalsIgnoreCase(yearStr)) {
            return null;
        }
        try {
            double d = Double.parseDouble(yearStr);
            int year = (int) d;
            if (year < 1000 || year > 2026) return null;
            return LocalDate.of(year, 1, 1);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 截断字符串到指定长度
     */
    private static String truncate(String s, int maxLen) {
        if (s == null) return null;
        if (s.length() <= maxLen) return s;
        return s.substring(0, maxLen - 3) + "...";
    }

    // ==================== 步骤4c: 导入评分 ====================

    private static void importRatings(Connection conn, String ratingsPath, Set<Long> selectedUsers)
            throws IOException, SQLException {
        String sql = "INSERT INTO `rating` (`user_id`, `item_id`, `score`, `create_time`) "
                + "VALUES (?, ?, ?, ?)";

        int skipped = 0;
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(ratingsPath), "UTF-8"));
             PreparedStatement ps = conn.prepareStatement(sql)) {

            br.readLine(); // 跳过表头
            String line;
            int batch = 0;
            while ((line = br.readLine()) != null) {
                String[] parts = parseCSVLine(line);
                if (parts.length < 3) continue;

                try {
                    long userId = Long.parseLong(parts[0]);
                    if (!selectedUsers.contains(userId)) continue;

                    int bookId = Integer.parseInt(parts[1]);
                    int score = Integer.parseInt(parts[2]);

                    // 生成一个随机的评分时间（过去1年内）
                    String createTime = LocalDateTime.now()
                            .minusDays(ThreadLocalRandom.current().nextInt(0, 365))
                            .minusHours(ThreadLocalRandom.current().nextInt(0, 23))
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                    ps.setLong(1, userId);
                    ps.setLong(2, bookId);
                    ps.setInt(3, score);
                    ps.setString(4, createTime);
                    ps.addBatch();

                    if (++batch % BATCH_SIZE == 0) {
                        ps.executeBatch();
                        ps.clearBatch();
                        if (batch % 50000 == 0) {
                            log("    已导入 " + (batch / 1000) + "K 条评分...");
                        }
                    }
                } catch (Exception e) {
                    skipped++;
                    if (skipped <= 5) {
                        System.err.println("  跳过评分解析错误: " + e.getMessage());
                    }
                }
            }
            ps.executeBatch();
            ratingCount = batch;
            if (skipped > 0) {
                log("  跳过了 " + skipped + " 条无效评分");
            }
        }
    }

    // ==================== 步骤4d: 生成用户行为日志 ====================

    private static void generateUserBehaviors(Connection conn,
            String ratingsPath, String toReadPath, Set<Long> selectedUsers)
            throws IOException, SQLException {
        String sql = "INSERT INTO `user_behavior` (`user_id`, `item_id`, `behavior_type`, `create_time`) "
                + "VALUES (?, ?, ?, ?)";

        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        int batch = 0;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            // ---- 从评分生成: buy + view + click 行为 ----
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(new FileInputStream(ratingsPath), "UTF-8"))) {
                br.readLine(); // 跳过表头
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = parseCSVLine(line);
                    if (parts.length < 3) continue;
                    try {
                        long userId = Long.parseLong(parts[0]);
                        if (!selectedUsers.contains(userId)) continue;

                        int bookId = Integer.parseInt(parts[1]);
                        String baseTime = LocalDateTime.now()
                                .minusDays(rnd.nextInt(0, 365))
                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                        // 评过分 → 一定有"购买"行为
                        addBehaviorBatch(ps, userId, bookId, "buy", baseTime);

                        // 80%概率有"浏览"行为（比购买早一点）
                        if (rnd.nextDouble() < 0.8) {
                            String viewTime = LocalDateTime.now()
                                    .minusDays(rnd.nextInt(0, 370))
                                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                            addBehaviorBatch(ps, userId, bookId, "view", viewTime);
                        }

                        // 50%概率有"点击"行为
                        if (rnd.nextDouble() < 0.5) {
                            String clickTime = LocalDateTime.now()
                                    .minusDays(rnd.nextInt(0, 370))
                                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                            addBehaviorBatch(ps, userId, bookId, "click", clickTime);
                        }

                        // 20%概率有"分享"行为
                        if (rnd.nextDouble() < 0.2) {
                            String shareTime = LocalDateTime.now()
                                    .minusDays(rnd.nextInt(0, 180))
                                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                            addBehaviorBatch(ps, userId, bookId, "share", shareTime);
                        }

                        batch = executeBatchIfNeeded(ps, batch);
                    } catch (Exception ignored) { }
                }
            }

            // ---- 从to_read生成: collect 行为 ----
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(new FileInputStream(toReadPath), "UTF-8"))) {
                br.readLine();
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = parseCSVLine(line);
                    if (parts.length < 2) continue;
                    try {
                        long userId = Long.parseLong(parts[0]);
                        if (!selectedUsers.contains(userId)) continue;

                        int bookId = Integer.parseInt(parts[1]);
                        String collectTime = LocalDateTime.now()
                                .minusDays(rnd.nextInt(0, 400))
                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                        addBehaviorBatch(ps, userId, bookId, "collect", collectTime);

                        batch = executeBatchIfNeeded(ps, batch);
                    } catch (Exception ignored) { }
                }
            }

            // 执行剩余批次
            if (batch % BATCH_SIZE != 0) {
                ps.executeBatch();
            }
            behaviorCount = batch;
        }
    }

    private static void addBehaviorBatch(PreparedStatement ps, long userId, int bookId,
            String behaviorType, String createTime) throws SQLException {
        ps.setLong(1, userId);
        ps.setLong(2, bookId);
        ps.setString(3, behaviorType);
        ps.setString(4, createTime);
        ps.addBatch();
    }

    private static int executeBatchIfNeeded(PreparedStatement ps, int batch) throws SQLException {
        batch++;
        if (batch % BATCH_SIZE == 0) {
            ps.executeBatch();
            ps.clearBatch();
            if (batch % 50000 == 0) {
                log("    已生成 " + (batch / 1000) + "K 条行为记录...");
            }
        }
        return batch;
    }

    // ==================== 步骤4e: 计算用户画像 ====================

    /**
     * 用户画像计算逻辑：
     * 1. 遍历每个用户的评分记录
     * 2. 找到每本评过分的书的所有标签
     * 3. 对该用户，聚合每个标签的加权得分（评分×该标签在书中的频次占比）
     * 4. 归一化到0-1之间
     * 5. 取Top 10标签作为用户画像
     */
    private static void computeUserProfiles(Connection conn, Set<Long> selectedUsers) {
        // 用户→标签→加权分数
        Map<Long, Map<String, Double>> userTagScores = new HashMap<>();

        // 查询所有评分记录
        String ratingSql = "SELECT r.user_id, r.item_id, r.score "
                + "FROM rating r WHERE r.user_id IN ("
                + selectedUsers.stream().map(String::valueOf)
                        .collect(Collectors.joining(","))
                + ")";

        // 遍历评分
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(ratingSql)) {

            int processed = 0;
            while (rs.next()) {
                long userId = rs.getLong("user_id");
                long itemId = rs.getLong("item_id");
                int score = rs.getInt("score");

                // 通过book_id→goodreads_book_id映射查找标签
                Integer goodreadsBookId = BOOK_ID_TO_GOODREADS_ID.get((int) itemId);
                if (goodreadsBookId == null) continue;
                List<String> tags = BOOK_TAGS.get(goodreadsBookId);
                if (tags == null || tags.isEmpty()) continue;

                Map<String, Integer> tagCounts = BOOK_TAG_COUNTS.get(goodreadsBookId);
                int totalTagCount = tagCounts != null
                        ? tagCounts.values().stream().mapToInt(Integer::intValue).sum()
                        : tags.size();

                double normalizedScore = score / 5.0; // 归一化到0-1

                Map<String, Double> userScores = userTagScores
                        .computeIfAbsent(userId, k -> new HashMap<>());

                // 取前10个标签（按频次排序）
                int limit = Math.min(tags.size(), 10);
                for (int i = 0; i < limit; i++) {
                    String tag = tags.get(i);
                    // 跳过无效标签
                    if (tag.length() <= 1) continue;

                    int tagCount = tagCounts != null ? tagCounts.getOrDefault(tag, 1) : 1;
                    double tagWeight = (double) tagCount / totalTagCount;
                    double contribution = normalizedScore * tagWeight;

                    userScores.merge(tag, contribution, Double::sum);
                }

                processed++;
                if (processed % 50000 == 0) {
                    log("    已处理 " + (processed / 1000) + "K 条评分用于画像计算...");
                }
            }
        } catch (SQLException e) {
            System.err.println("计算画像失败: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        // 归一化并写入数据库
        String insertSql = "INSERT INTO `user_profile` (`user_id`, `tag`, `weight`) VALUES (?, ?, ?)";
        int batch = 0;

        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            for (Map.Entry<Long, Map<String, Double>> entry : userTagScores.entrySet()) {
                long userId = entry.getKey();
                Map<String, Double> tagScores = entry.getValue();

                if (tagScores.isEmpty()) continue;

                // 找最大值用于归一化
                double maxScore = tagScores.values().stream()
                        .mapToDouble(Double::doubleValue).max().orElse(1.0);

                // 按分数降序排序，取前15个标签
                List<Map.Entry<String, Double>> sortedTags = tagScores.entrySet().stream()
                        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                        .limit(15)
                        .collect(Collectors.toList());

                for (Map.Entry<String, Double> tagEntry : sortedTags) {
                    double normalizedWeight = Math.min(1.0,
                            Math.round(tagEntry.getValue() / maxScore * 100.0) / 100.0);

                    if (normalizedWeight < 0.05) continue; // 权重太低则跳过

                    ps.setLong(1, userId);
                    ps.setString(2, truncate(tagEntry.getKey(), 50));
                    ps.setDouble(3, normalizedWeight);
                    ps.addBatch();

                    batch++;
                    if (batch % BATCH_SIZE == 0) {
                        ps.executeBatch();
                        ps.clearBatch();
                    }
                }
            }
            ps.executeBatch();
            profileCount = batch;
        } catch (SQLException e) {
            System.err.println("写入画像失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== 日志工具 ====================

    private static void log(String msg) {
        System.out.println(msg);
    }
}
