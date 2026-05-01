package cn.gitee.zhousproudphoenix.techblog.common.constant;

/**
 * 文章相关常量
 */
public final class ArticleConstant {
    private ArticleConstant() {}
    public static Integer ARTICLE_STATUS_UNPUBLISHED = 0;   // 文章未发布
    public static Integer ARTICLE_STATUS_PUBLISHED = 1;     // 文章发布
    public static Integer ARTICLE_SUMMARY_LENGTH = 150;     // 文章摘要截取长度
    public static Integer ARTICLE_LINK = 0;                 // 文章点赞
    public static Integer ARTICLE_COLLECT = 1;              // 文章收藏
}
