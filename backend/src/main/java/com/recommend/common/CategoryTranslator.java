package com.recommend.common;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 类别/标签中英文翻译工具
 */
public class CategoryTranslator {

    private static final Map<String, String> CN_MAP = new LinkedHashMap<>();
    static {
        // Goodreads 常用书架名
        CN_MAP.put("to-read", "想读");
        CN_MAP.put("currently-reading", "在读");
        CN_MAP.put("favorites", "最爱");
        CN_MAP.put("fantasy", "奇幻");
        CN_MAP.put("fiction", "小说");
        CN_MAP.put("classics", "经典");
        CN_MAP.put("mystery", "悬疑");
        CN_MAP.put("young-adult", "青春文学");
        CN_MAP.put("romance", "爱情");
        CN_MAP.put("historical-fiction", "历史小说");
        CN_MAP.put("science-fiction", "科幻");
        CN_MAP.put("non-fiction", "非虚构");
        CN_MAP.put("contemporary", "当代文学");
        CN_MAP.put("adult", "成人文学");
        CN_MAP.put("thriller", "惊悚");
        CN_MAP.put("horror", "恐怖");
        CN_MAP.put("graphic-novels", "图像小说");
        CN_MAP.put("children", "儿童读物");
        CN_MAP.put("comics", "漫画");
        CN_MAP.put("biography", "传记");
        CN_MAP.put("history", "历史");
        CN_MAP.put("science", "科学");
        CN_MAP.put("philosophy", "哲学");
        CN_MAP.put("poetry", "诗歌");
        CN_MAP.put("religion", "宗教");
        CN_MAP.put("self-help", "自助");
        CN_MAP.put("travel", "旅行");
        CN_MAP.put("cooking", "烹饪");
        CN_MAP.put("art", "艺术");
        CN_MAP.put("music", "音乐");
        CN_MAP.put("sports", "体育");
        CN_MAP.put("vampires", "吸血鬼");
        CN_MAP.put("paranormal", "超自然");
        CN_MAP.put("dystopian", "反乌托邦");
        CN_MAP.put("paranormal-romance", "超自然爱情");
        CN_MAP.put("paranormal", "超自然");
        CN_MAP.put("default", "综合");
        CN_MAP.put("adult-fiction", "成人小说");
        CN_MAP.put("new-adult", "新成人");
        CN_MAP.put("chick-lit", "女性小说");
        CN_MAP.put("crime", "犯罪");
        CN_MAP.put("business", "商业");
        CN_MAP.put("psychology", "心理学");
        CN_MAP.put("economics", "经济");
        CN_MAP.put("other", "其他");
        // 中文类别直接保留
        CN_MAP.put("计算机", "计算机");
        CN_MAP.put("文学", "文学");
        CN_MAP.put("经济", "经济");
    }

    /** 翻译类别名 */
    public static String toCN(String name) {
        if (name == null || name.isEmpty()) return "其他";
        String cn = CN_MAP.get(name);
        if (cn != null) return cn;
        cn = CN_MAP.get(name.toLowerCase());
        if (cn != null) return cn;
        return name; // 无法翻译则保留原文
    }

    /** 阅读状态标签 */
    private static final java.util.Set<String> STATUS_SET = new java.util.HashSet<>(
        java.util.Arrays.asList("to-read", "currently-reading", "favorites"));

    /** 翻译标签列表中每个标签，过滤阅读状态标签 */
    public static String tagsCN(String tags) {
        if (tags == null || tags.isEmpty()) return "";
        String[] parts = tags.split(",");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            String t = part.trim();
            if (t.isEmpty() || STATUS_SET.contains(t)) continue;
            if (sb.length() > 0) sb.append(",");
            sb.append(toCN(t));
        }
        return sb.toString();
    }

    /** 判断是否为阅读状态标签 */
    public static boolean isStatusCategory(String name) {
        if (name == null) return false;
        return name.equals("想读") || name.equals("在读") || name.equals("最爱") ||
               name.equals("to-read") || name.equals("currently-reading") || name.equals("favorites");
    }

    /** 语言代码 → 中文 */
    public static String langCN(String code) {
        if (code == null) return "";
        switch (code.toLowerCase()) {
            case "eng": case "en-us": case "en-gb": case "en": return "英语";
            case "fre": case "fr": return "法语";
            case "spa": case "es": return "西班牙语";
            case "deu": case "de": return "德语";
            case "ita": case "it": return "意大利语";
            case "jpn": case "ja": return "日语";
            case "chi": case "zh": case "zho": return "中文";
            case "rus": case "ru": return "俄语";
            case "por": case "pt": return "葡萄牙语";
            case "ara": case "ar": return "阿拉伯语";
            case "nld": case "nl": return "荷兰语";
            case "mul": return "多语言";
            default: return code.toUpperCase();
        }
    }
}
