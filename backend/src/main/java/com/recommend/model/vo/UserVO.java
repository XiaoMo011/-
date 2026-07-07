package com.recommend.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 用户视图对象（含画像信息）
 */
@Data
public class UserVO {
    private Long id;
    private String username;
    private String email;
    private String avatarUrl;

    /** 用户画像标签列表 */
    private List<TagVO> profileTags;

    /** 单个标签 */
    @Data
    public static class TagVO {
        private String tag;
        private Double weight;
    }
}
